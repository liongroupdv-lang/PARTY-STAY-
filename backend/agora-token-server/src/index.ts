import cors from "cors";
import express, { NextFunction, Request, Response } from "express";
import { RtcRole, RtcTokenBuilder } from "agora-token";
import { initializeApp, getApps } from "firebase-admin/app";
import { getAuth } from "firebase-admin/auth";
import { getFirestore } from "firebase-admin/firestore";
import { onRequest } from "firebase-functions/v2/https";

export type PartyVoiceRole = "HOST" | "CO_HOST" | "SPEAKER" | "AUDIENCE";

export interface TokenServerConfig {
  appId: string;
  appCertificate: string;
  tokenTtlSeconds: number;
  maxConcurrentUsers: number;
  activeSessionTtlMs: number;
  firestoreDatabaseId: string;
}

export function loadConfigFromEnv(env: NodeJS.ProcessEnv = process.env): TokenServerConfig {
  return {
    appId: (env.AGORA_APP_ID ?? "").trim(),
    appCertificate: (env.AGORA_APP_CERTIFICATE ?? "").trim(),
    tokenTtlSeconds: Math.max(60, Number(env.TOKEN_TTL_SECONDS ?? 3600) || 3600),
    maxConcurrentUsers: Math.max(10, Number(env.MAX_CONCURRENT_USERS ?? 1000) || 1000),
    activeSessionTtlMs: Math.max(30_000, Number(env.ACTIVE_SESSION_TTL_MS ?? 180_000) || 180_000),
    firestoreDatabaseId: (
      env.FIRESTORE_DATABASE_ID ??
      "ai-studio-android-partysta-91f489b1-2024-40bb-ba4d-86a99ae58303"
    ).trim()
  };
}

/**
 * Deterministic positive non-zero 31-bit Agora numeric UID derived from Firebase userId.
 * Must stay identical to AgoraTokenClient.computeAgoraUid(userId) on Android.
 */
export function computeAgoraUid(firebaseUid: string): number {
  let hash = 2166136261 >>> 0;
  for (let i = 0; i < firebaseUid.length; i++) {
    hash ^= firebaseUid.charCodeAt(i);
    hash = Math.imul(hash, 16777619) >>> 0;
  }
  const masked = hash & 0x7fffffff;
  return masked === 0 ? 1 : masked;
}

const CHANNEL_REGEX = /^[a-zA-Z0-9_-]{3,128}$/;

export function isValidChannelName(channelName: string): boolean {
  return CHANNEL_REGEX.test(channelName);
}

export interface RoomRoleInput {
  uid: string;
  ownerId: string;
  coHostIds: string[];
  adminIds: string[];
  seatedUids: string[];
  requestedRole?: string;
}

export function resolvePartyVoiceRole(input: RoomRoleInput): {
  partyRole: PartyVoiceRole;
  rtcRole: number;
} {
  const { uid, ownerId, coHostIds, adminIds, seatedUids } = input;
  const isSeated = seatedUids.includes(uid);
  const partyRole: PartyVoiceRole =
    uid === ownerId
      ? "HOST"
      : coHostIds.includes(uid) || adminIds.includes(uid)
        ? "CO_HOST"
        : isSeated
          ? "SPEAKER"
          : "AUDIENCE";

  const rtcRole =
    partyRole === "HOST" || partyRole === "CO_HOST" || partyRole === "SPEAKER"
      ? RtcRole.PUBLISHER
      : RtcRole.SUBSCRIBER;

  return { partyRole, rtcRole };
}

export class ConcurrentSessionTracker {
  private readonly sessions = new Map<string, { channelName: string; lastSeenMs: number }>();

  constructor(private readonly maxConcurrentUsers: number, private readonly ttlMs: number) {}

  private pruneExpired(nowMs: number): void {
    for (const [key, entry] of this.sessions.entries()) {
      if (nowMs - entry.lastSeenMs > this.ttlMs) {
        this.sessions.delete(key);
      }
    }
  }

  touchOrAdmit(uid: string, channelName: string, nowMs: number = Date.now()): {
    allowed: boolean;
    activeConcurrentUsers: number;
    maxConcurrentUsers: number;
  } {
    this.pruneExpired(nowMs);
    const existing = this.sessions.get(uid);
    if (!existing && this.sessions.size >= this.maxConcurrentUsers) {
      return {
        allowed: false,
        activeConcurrentUsers: this.sessions.size,
        maxConcurrentUsers: this.maxConcurrentUsers
      };
    }
    this.sessions.set(uid, { channelName, lastSeenMs: nowMs });
    return {
      allowed: true,
      activeConcurrentUsers: this.sessions.size,
      maxConcurrentUsers: this.maxConcurrentUsers
    };
  }

  remove(uid: string): number {
    this.sessions.delete(uid);
    return this.sessions.size;
  }

  count(nowMs: number = Date.now()): number {
    this.pruneExpired(nowMs);
    return this.sessions.size;
  }
}

export interface AuthorizationChecker {
  verifyBearerToken(authHeader: string | undefined): Promise<{ uid: string }>;
  resolveRoomAccess(channelName: string, uid: string, requestedRole?: string): Promise<{
    blocked: boolean;
    roomActive: boolean;
    partyRole: PartyVoiceRole;
    rtcRole: number;
  }>;
}

class FirebaseAuthorizationChecker implements AuthorizationChecker {
  private readonly db;
  private readonly auth;

  constructor(firestoreDatabaseId: string) {
    if (getApps().length === 0) {
      initializeApp();
    }
    this.auth = getAuth();
    this.db = getFirestore(firestoreDatabaseId);
  }

  async verifyBearerToken(authHeader: string | undefined): Promise<{ uid: string }> {
    if (!authHeader || !authHeader.startsWith("Bearer ")) {
      throw new Error("UNAUTHORIZED: Missing Bearer token");
    }
    const idToken = authHeader.slice("Bearer ".length).trim();
    if (!idToken) {
      throw new Error("UNAUTHORIZED: Empty Bearer token");
    }
    const decoded = await this.auth.verifyIdToken(idToken);
    return { uid: decoded.uid };
  }

  async resolveRoomAccess(channelName: string, uid: string, requestedRole?: string): Promise<{
    blocked: boolean;
    roomActive: boolean;
    partyRole: PartyVoiceRole;
    rtcRole: number;
  }> {
    const roomRef = this.db.collection("rooms").doc(channelName);
    const [roomSnap, partSnap, seatsSnap] = await Promise.all([
      roomRef.get(),
      roomRef.collection("participants").doc(uid).get(),
      roomRef.collection("seats").where("occupantUid", "==", uid).get()
    ]);

    if (!roomSnap.exists) {
      return { blocked: false, roomActive: false, partyRole: "AUDIENCE", rtcRole: RtcRole.SUBSCRIBER };
    }

    const roomData = roomSnap.data() ?? {};
    const roomActive = roomData.active !== false;
    const blocked = partSnap.exists && partSnap.data()?.blocked === true;
    const ownerId = String(roomData.ownerId ?? "");
    const coHostIds = Array.isArray(roomData.coHostIds) ? roomData.coHostIds.map(String) : [];
    const adminIds = Array.isArray(roomData.adminIds) ? roomData.adminIds.map(String) : [];
    const seatedUids = seatsSnap.empty ? [] : [uid];

    const resolved = resolvePartyVoiceRole({
      uid,
      ownerId,
      coHostIds,
      adminIds,
      seatedUids,
      requestedRole
    });

    return {
      blocked,
      roomActive,
      partyRole: resolved.partyRole,
      rtcRole: resolved.rtcRole
    };
  }
}

export function createAgoraTokenApp(
  config: TokenServerConfig = loadConfigFromEnv(),
  authChecker?: AuthorizationChecker
) {
  const app = express();
  app.use(cors({ origin: false }));
  app.use(express.json({ limit: "16kb" }));

  const checker = authChecker ?? new FirebaseAuthorizationChecker(config.firestoreDatabaseId);
  const tracker = new ConcurrentSessionTracker(config.maxConcurrentUsers, config.activeSessionTtlMs);

  const requireAuth = async (req: Request, res: Response, next: NextFunction) => {
    try {
      const verified = await checker.verifyBearerToken(req.header("Authorization"));
      (req as Request & { authUid?: string }).authUid = verified.uid;
      next();
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Unauthorized";
      res.status(401).json({ error: msg });
    }
  };

  app.get("/api/agora/health", (_req: Request, res: Response) => {
    res.json({
      status: "ok",
      voiceOnly: true,
      configured: config.appId.length > 0 && config.appCertificate.length > 0,
      activeConcurrentUsers: tracker.count(),
      maxConcurrentUsers: config.maxConcurrentUsers
    });
  });

  const handleIssueToken = async (req: Request, res: Response) => {
    try {
      if (!config.appId || !config.appCertificate) {
        res.status(503).json({
          error: "Agora server credentials are not configured (AGORA_APP_ID / AGORA_APP_CERTIFICATE)."
        });
        return;
      }
      const uid = (req as Request & { authUid?: string }).authUid;
      if (!uid) {
        res.status(401).json({ error: "Unauthenticated request" });
        return;
      }

      const channelName = String(req.body?.channelName ?? "").trim();
      const requestedRole = req.body?.role ? String(req.body.role) : undefined;
      if (!isValidChannelName(channelName)) {
        res.status(400).json({ error: "Invalid room channelName format." });
        return;
      }

      const access = await checker.resolveRoomAccess(channelName, uid, requestedRole);
      if (!access.roomActive) {
        res.status(404).json({ error: "Voice room is closed or does not exist." });
        return;
      }
      if (access.blocked) {
        res.status(403).json({ error: "You have been blocked from this voice room." });
        return;
      }

      const capacity = tracker.touchOrAdmit(uid, channelName);
      if (!capacity.allowed) {
        res.status(429).json({
          error: `Voice server reached concurrent capacity (${capacity.maxConcurrentUsers} users). Please try again shortly.`,
          activeConcurrentUsers: capacity.activeConcurrentUsers,
          maxConcurrentUsers: capacity.maxConcurrentUsers
        });
        return;
      }

      const numericUid = computeAgoraUid(uid);
      const nowSec = Math.floor(Date.now() / 1000);
      const expiresAtSec = nowSec + config.tokenTtlSeconds;

      const rtcToken = RtcTokenBuilder.buildTokenWithUid(
        config.appId,
        config.appCertificate,
        channelName,
        numericUid,
        access.rtcRole,
        expiresAtSec,
        expiresAtSec
      );

      res.json({
        token: rtcToken,
        channelName,
        uid: numericUid,
        firebaseUid: uid,
        partyRole: access.partyRole,
        rtcRole: access.rtcRole === RtcRole.PUBLISHER ? "PUBLISHER" : "SUBSCRIBER",
        expiresAtEpochSec: expiresAtSec,
        ttlSeconds: config.tokenTtlSeconds,
        activeConcurrentUsers: capacity.activeConcurrentUsers,
        maxConcurrentUsers: capacity.maxConcurrentUsers
      });
    } catch (err) {
      const msg = err instanceof Error ? err.message : "Token generation failed";
      res.status(500).json({ error: msg });
    }
  };

  app.post("/api/agora/token", requireAuth, handleIssueToken);
  app.post("/api/agora/renew", requireAuth, handleIssueToken);

  app.post("/api/agora/disconnect", requireAuth, (req: Request, res: Response) => {
    const uid = (req as Request & { authUid?: string }).authUid;
    const remaining = uid ? tracker.remove(uid) : tracker.count();
    res.json({ ok: true, activeConcurrentUsers: remaining });
  });

  return app;
}

// Cloud Functions v2 HTTPS entrypoint for Firebase Hosting / Cloud Functions deployment
export const agoraTokenApi = onRequest({ cors: false }, createAgoraTokenApp());

// Standalone HTTP server startup when executed directly
if (require.main === module) {
  const cfg = loadConfigFromEnv();
  const port = Number(process.env.PORT ?? 8080) || 8080;
  const app = createAgoraTokenApp(cfg);
  app.listen(port, () => {
    console.log(
      `[PARTY STAY Agora Token Server] Listening on port ${port} (maxConcurrentUsers=${cfg.maxConcurrentUsers})`
    );
  });
}
