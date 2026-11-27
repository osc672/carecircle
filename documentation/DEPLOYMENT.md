# CareCircle Production Deployment Guide

## 1. Deploying MySQL and Node.js on Railway

### Step 1: Provision MySQL Database
1. Go to [railway.app](https://railway.app/) and create a new project.
2. Click **+ New** > **Database** > **Add MySQL**.
3. Railway automatically generates `DATABASE_URL` (e.g. `mysql://root:pass@containers-us-west-1.railway.app:3306/railway`).

### Step 2: Deploy Backend Service
1. Click **+ New** > **GitHub Repo** > Select `carecircle`.
2. Set Root Directory to `/backend`.
3. In Service Settings > **Variables**, add:
   ```env
   NODE_ENV=production
   PORT=8080
   DATABASE_URL=${{MySQL.DATABASE_URL}}
   JWT_SECRET=generate_a_secure_64_character_hex_key
   JWT_REFRESH_SECRET=generate_another_secure_64_character_hex_key
   FIREBASE_PROJECT_ID=carecircle-app
   FIREBASE_CLIENT_EMAIL=firebase-adminsdk-xxx@carecircle-app.iam.gserviceaccount.com
   FIREBASE_PRIVATE_KEY="-----BEGIN PRIVATE KEY-----\n...\n-----END PRIVATE KEY-----\n"
   ```
4. Deploy the service. Railway provides an HTTPS domain (e.g. `https://carecircle-production.up.railway.app`).

### Step 3: Run Database Migrations
Run the migration script once against the deployed Railway MySQL database:
```bash
cd backend
DATABASE_URL="your_railway_database_url" npm run migrate -- --seed
```

---

## 2. Firebase Cloud Messaging (FCM) Setup

1. Open [Firebase Console](https://console.firebase.google.com/) and create `CareCircle`.
2. Add an Android app with package name `com.carecircle.app`.
3. Download `google-services.json` and place it in `android-app/app/google-services.json`.
4. Go to **Project Settings** > **Service accounts** > **Generate new private key**.
5. Copy the credentials into the Railway environment variables (`FIREBASE_PROJECT_ID`, `FIREBASE_CLIENT_EMAIL`, `FIREBASE_PRIVATE_KEY`).

---

## 3. Building Android Production APK / AAB

1. Open `android-app` in Android Studio or run terminal:
   ```bash
   cd android-app
   ./gradlew assembleRelease
   ```
   Or for Google Play Store Bundle:
   ```bash
   ./gradlew bundleRelease
   ```
2. The output APK will be located at:
   `android-app/app/build/outputs/apk/release/app-release.apk`
