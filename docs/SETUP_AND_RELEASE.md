# Naman Music — Setup, Security & Release Guide

## 1. Provisioned Firebase Backend
- **Project ID:** `gen-lang-client-0707168950`
- **Firestore Database ID:** `ai-studio-android-namanmus-902c5147-09e6-4945-92aa-9945d6680a3b`
- **Auth Provider Configured:** Google Sign-In (via Jetpack Credential Manager)
- **Rules Deployed:** `firestore.rules` (default-deny, RBAC, PII isolation, schema & size bounds)

## 2. Optional Firebase Console Setup (Manual)
These services are not auto-provisioned by AI Studio and can be enabled in the [Firebase Console](https://console.firebase.google.com/project/gen-lang-client-0707168950):
1. **Firebase Cloud Storage (MP3 & Cover Uploads):** Enable Storage and deploy `storage.rules` (`firebase deploy --only storage`). Upload MP3s/WAVs (≤50MB) and covers (≤5MB) via `admin-web/`, or paste HTTPS download URLs inside the Android Admin Console.
2. **Firebase Cloud Messaging (Push Notifications):** Enable FCM in Project Settings to deliver background push alerts alongside the in-app `/notifications` feed.
3. **Email/Password Authentication:** Enable Email/Password in Authentication → Sign-in method if desired in addition to Google Sign-In.
4. **Additional Admin Accounts:** Add a document at `/admins/{targetUserUid}` with `{ "email": "admin@domain.com", "grantedAt": <serverTimestamp> }` from the Firebase Console or Admin SDK. Never assign admin roles from client registration flows.
5. **Composite Indexes:** Deploy `firestore.indexes.json` (`firebase deploy --only firestore:indexes`).

## 3. Admin Web Dashboard
- Located in `/admin-web/` (`index.html`, `styles.css`, `app.js`).
- Register a Web App in Firebase Console → Project Settings and paste its `apiKey` and `appId` into `admin-web/app.js`.
- Host via Firebase Hosting or any static HTTPS host. All security is enforced by `firestore.rules` and `storage.rules`.

## 4. Demo Audio & Metadata Transparency
- **Built-in Original Audio:** `Sacred Tanpura Shanti Drone` (`app/src/main/res/raw/sacred_tanpura_demo.wav`) is a 100% original synthesized harmonic drone bundled so Media3 ExoPlayer streaming, seek, shuffle, repeat, sleep timer, notifications, and background playback work immediately.
- **Lyrics Previews:** Sample devotional entries (Sanskrit, Kannada, Hindi, Telugu, Tamil) have no commercial audio attached and are clearly labeled *Preview Metadata • Audio Pending*. Admins can attach licensed MP3 URLs at any time.

## 5. Testing Checklist
- Run Firestore security rules tests:
  ```bash
  FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
  ```
- Verify Android compilation:
  ```bash
  ./gradlew :app:compileDebugKotlin
  ```
- Manual QA: Sign in with Google, seed 21 categories from Home (Admin) or Admin Console, play the built-in Tanpura drone, test background playback + notification controls + sleep timer + synchronized lyrics, favorite songs, create/edit/delete playlists, update profile mobile number, test unauthorized account denial.

## 6. Reusing for Native iOS
Share the same Firebase project (`gen-lang-client-0707168950`), named Firestore database ID (`ai-studio-android-namanmus-902c5147-09e6-4945-92aa-9945d6680a3b`), and `firebase-blueprint.json` collections (`/users`, `/categories`, `/songs`, `/collections`, `/notifications`, `/admins`).
