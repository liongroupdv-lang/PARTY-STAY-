import test from "node:test";
import assert from "node:assert/strict";
import { RtcRole } from "agora-token";
import {
  computeAgoraUid,
  ConcurrentSessionTracker,
  isValidChannelName,
  resolvePartyVoiceRole
} from "./index";

test("computeAgoraUid produces stable positive 31-bit integer", () => {
  const uid1 = computeAgoraUid("demo_host_tanim");
  const uid2 = computeAgoraUid("demo_host_tanim");
  const uid3 = computeAgoraUid("demo_user_riya");
  assert.equal(uid1, uid2);
  assert.ok(uid1 > 0 && uid1 <= 0x7fffffff);
  assert.notEqual(uid1, uid3);
});

test("isValidChannelName enforces safe room channel names", () => {
  assert.equal(isValidChannelName("room_ab12cd34"), true);
  assert.equal(isValidChannelName("a"), false);
  assert.equal(isValidChannelName("room with spaces"), false);
  assert.equal(isValidChannelName("../bad"), false);
});

test("resolvePartyVoiceRole distinguishes Host, Co-Host, Speaker, and Audience", () => {
  const host = resolvePartyVoiceRole({
    uid: "u_host",
    ownerId: "u_host",
    coHostIds: [],
    adminIds: [],
    seatedUids: []
  });
  assert.equal(host.partyRole, "HOST");
  assert.equal(host.rtcRole, RtcRole.PUBLISHER);

  const coHost = resolvePartyVoiceRole({
    uid: "u_co",
    ownerId: "u_host",
    coHostIds: ["u_co"],
    adminIds: [],
    seatedUids: []
  });
  assert.equal(coHost.partyRole, "CO_HOST");
  assert.equal(coHost.rtcRole, RtcRole.PUBLISHER);

  const speaker = resolvePartyVoiceRole({
    uid: "u_spk",
    ownerId: "u_host",
    coHostIds: [],
    adminIds: [],
    seatedUids: ["u_spk"]
  });
  assert.equal(speaker.partyRole, "SPEAKER");
  assert.equal(speaker.rtcRole, RtcRole.PUBLISHER);

  const audience = resolvePartyVoiceRole({
    uid: "u_aud",
    ownerId: "u_host",
    coHostIds: [],
    adminIds: [],
    seatedUids: []
  });
  assert.equal(audience.partyRole, "AUDIENCE");
  assert.equal(audience.rtcRole, RtcRole.SUBSCRIBER);
});

test("ConcurrentSessionTracker enforces 1,000 concurrent user capacity and expires stale users", () => {
  const tracker = new ConcurrentSessionTracker(1000, 60_000);
  const start = 1_000_000;
  for (let i = 0; i < 1000; i++) {
    const res = tracker.touchOrAdmit(`user_${i}`, "room_1", start);
    assert.equal(res.allowed, true);
  }
  const rejected = tracker.touchOrAdmit("user_1001", "room_1", start + 1000);
  assert.equal(rejected.allowed, false);
  assert.equal(rejected.activeConcurrentUsers, 1000);

  // Existing user renewing token succeeds even at 1,000 cap
  const renew = tracker.touchOrAdmit("user_10", "room_1", start + 2000);
  assert.equal(renew.allowed, true);

  // After TTL expires, slots open cleanly
  const afterExpiry = tracker.touchOrAdmit("user_1001", "room_2", start + 65_000);
  assert.equal(afterExpiry.allowed, true);
});
