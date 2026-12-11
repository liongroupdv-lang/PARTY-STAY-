# PARTY STAY — Agora RTC Voice-Only Token Server

Secure backend service that verifies Firebase Auth users, checks room membership/role/block status in Firestore, enforces the 1,000 concurrent user ceiling, and signs short-lived Agora RTC tokens (`RtcTokenBuilder.buildTokenWithUid`).

## Security Guarantee
- `AGORA_APP_CERTIFICATE` MUST live **only** on this server (environment variables / Google Cloud Secret Manager).
- Never add `AGORA_APP_CERTIFICATE` to Android `.env`, `.env.example`, or `BuildConfig`.

## Setup & Local Run
```bash
cd backend/agora-token-server
npm install
cp .env.example .env
# Fill AGORA_APP_ID and AGORA_APP_CERTIFICATE in backend/agora-token-server/.env
npm run build
npm start
```

## Endpoints
- `GET /api/agora/health` — Returns health status and active/max concurrent user counts (`1000`).
- `POST /api/agora/token` — Requires `Authorization: Bearer <firebase_id_token>` and `{ "channelName": "<roomId>" }`.
- `POST /api/agora/renew` — Issues refreshed token when client receives `onTokenPrivilegeWillExpire`.
- `POST /api/agora/disconnect` — Releases concurrent user slot immediately on clean room exit.

## Agora Console Settings for 1,000+ Concurrent Users
- In Agora Console -> Project Management -> Pricing/Concurrency: ensure your App ID concurrency tier supports **1,000+ concurrent users** across active channels.
- Configure your Android Secrets Panel with:
  - `AGORA_APP_ID`: Same App ID used on this backend.
  - `AGORA_TOKEN_SERVER_URL`: Deployed HTTPS URL (e.g. `https://your-service.run.app`).
