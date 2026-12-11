# perfume-shop

Spring Boot backend for the perfume shop.

## Setup (required before running)

1. **Environment variables**
   Copy `.env.example` to `.env` and fill in your own values
   (database, JWT secret, Gmail app password, admin account).
   `.env` is git-ignored on purpose.

2. **Firebase service account**
   Download your Firebase service account JSON and place it at:
   ```
   secrets/firebase-service-account.json
   ```
   Keep it **outside** `src/main/resources` so it never gets packaged into the
   built JAR. The path is configured in `.env`:
   ```
   FIREBASE_CREDENTIALS_PATH=file:./secrets/firebase-service-account.json
   ```
   This file is git-ignored on purpose. The app still boots without it,
   but push notifications stay disabled and you'll see an error in the logs.
   On Render, upload it as a Secret File and use
   `FIREBASE_CREDENTIALS_PATH=file:/etc/secrets/firebase-service-account.json`.

3. **Branding (vendor-only)**
   Copy `config/branding.example.yml` to `config/branding.yml` and edit it.
   This file is git-ignored and must never be exposed to shop admins. On
   Render, upload it as a Secret File and the app reads it from
   `/etc/secrets/branding.yml` automatically.

## Branding endpoint

The frontend and any public client read branding from:

```
GET /api/public/branding
```

It is public, read-only and localized via `Accept-Language`. There is no admin
endpoint or UI for branding: only the vendor can change `branding.yml`.

## Run

```
mvn spring-boot:run
```