# CareCircle Local Setup Guide

Follow these steps to run the complete CareCircle system locally.

---

## 1. Prerequisites
- Node.js v18+ and npm
- MySQL Server (v8.0+)
- Android Studio (Koala / Ladybug or newer) with JDK 17
- Git

---

## 2. Database Setup

1. Start your local MySQL service.
2. Create and seed the database using the migration tool:
   ```bash
   cd backend
   npm install
   npm run migrate -- --seed
   ```
   Or manually run the SQL scripts:
   ```bash
   mysql -u root -p < ../database/schema.sql
   mysql -u root -p < ../database/seed.sql
   ```

---

## 3. Running the Node.js Backend

1. Configure environment variables in `backend/.env`:
   ```env
   PORT=8080
   DB_HOST=localhost
   DB_USER=root
   DB_PASSWORD=your_password
   DB_NAME=carecircle
   JWT_SECRET=your_jwt_secret
   ```
2. Start the server:
   ```bash
   npm start
   ```
   The backend API will be available at `http://localhost:8080/api`.

---

## 4. Running the Admin Dashboard

1. Navigate to the dashboard directory:
   ```bash
   cd admin-dashboard
   npm install
   npm run dev
   ```
2. Open your browser at `http://localhost:3000`.
   - Log in with default admin credentials: `admin@carecircle.app` / `Password@123`

---

## 5. Running the Android Application

1. Open `android-app` in Android Studio.
2. Allow Gradle sync to complete.
3. If testing against local backend on Android Emulator:
   - In `ApiClient.kt`, set baseUrl to `http://10.0.2.2:8080/`
4. Select an emulator or physical device and click **Run (Shift + F10)**.

### Pre-configured Test Accounts (Password for all: `Password@123`):
- **Grandmother (Senior Mode):** `lakshmi.sharma@example.com` or `+919800000002`
- **Grandson (Family Member):** `rahul.sharma@example.com` or `+919800000003`
- **Caregiver Nurse:** `anitha.reddy@example.com` or `+919800000004`
- **System Admin:** `admin@carecircle.app` or `+919800000001`
