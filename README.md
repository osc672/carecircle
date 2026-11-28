# CareCircle
> **Tagline:** Care Today. Together Always.

**CareCircle** is a production-grade, family-connected elderly care and health management application built to help families look after aging parents and grandparents across geographical distances.

---

## 🌟 Highlights & Key Features

- **👵 Senior Citizen Mode (Accessibility-First):** High-contrast UI, large touch targets, simplified actions, and one-tap medicine confirmation (*"Taken"* updates the family in real time).
- **🌐 Telugu (తెలుగు) & English Bilingual Support:** Complete dual-language localization across the mobile application.
- **👨‍👩‍👦 Connected Family Circle:** Grandchildren, children, and elderly family members linked with granular permissions and multi-profile switcher.
- **💊 Intelligent Medicine Management:** Scheduled reminders, stock consumption tracker, automatic low-stock notifications, and adherence analytics.
- **🚨 5-Second Emergency SOS:** 1-tap emergency alert with cancellation safety countdown, live GPS coordinate capture, Google Maps links, and 108 ambulance dialer fallback.
- **🩺 Health Vitals Monitoring:** Track Blood Pressure, Blood Glucose, Heart Rate, SpO2, and Sleep with Health Connect integration.
- **🛡️ Responsive Admin Web Portal:** Caregiver verification and approval hub, live user directory, and FCM notification delivery audit trails.

---

## 🏗️ Project Architecture

```
CareCircle/
├── android-app/             # Android Studio Kotlin + Jetpack Compose app
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/com/carecircle/app/
│   │   │   └── res/ (values-te/ for Telugu, values/ for English)
│   │   └── build.gradle.kts
│   └── gradle/libs.versions.toml
│
├── backend/                 # Node.js + Express + MySQL REST API backend
│   ├── src/
│   │   ├── config/          # MySQL pool & Firebase Admin configuration
│   │   ├── controllers/     # Modular business logic
│   │   ├── middleware/      # JWT auth, RBAC, error handling, rate limiting
│   │   ├── routes/          # RESTful routes
│   │   ├── services/        # FCM push notification dispatcher
│   │   ├── jobs/            # Background cron schedulers (node-cron)
│   │   └── server.js        # Express + Socket.IO real-time server
│   ├── migrations/          # Automated database migration scripts
│   └── package.json
│
├── admin-dashboard/         # React 18 + Vite responsive admin web dashboard
│   ├── src/
│   │   ├── App.jsx          # KPI cards, caregiver approvals, live mobile simulator
│   │   └── services/api.js
│   └── package.json
│
├── database/                # Relational MySQL database
│   ├── schema.sql           # 20+ Normalized tables with UTC timestamps
│   └── seed.sql             # Multi-role test accounts & family circle
│
├── documentation/           # System documentation
│   ├── API.md               # Complete REST API reference
│   ├── SETUP.md             # Developer local setup guide
│   └── DEPLOYMENT.md        # Railway & Firebase deployment instructions
│
└── .env.example             # Production environment template
```

---

## 🚀 Quick Start Guide

### 1. Database Setup
```bash
# In MySQL (XAMPP or Railway):
mysql -u root -p < database/schema.sql
mysql -u root -p < database/seed.sql
```

### 2. Backend Setup
```bash
cd backend
npm install
npm start
```
*Backend runs at `http://localhost:8080/api`.*

### 3. Admin Web Dashboard
```bash
cd admin-dashboard
npm install
npm run dev
```
*Open `http://localhost:3000` in browser.*

---

## 👥 User Roles & Access

CareCircle supports 4 role-based user experiences:
- **👵 Senior Citizen:** Accessibility-first UI, large touch targets, 1-tap medicine confirmations, and emergency SOS.
- **👨‍👩‍👦 Family Member:** Remote vitals monitoring, medicine adherence tracking, and real-time alerts.
- **🩺 Verified Caregiver:** Daily care logs, vitals recording, and patient visit scheduling.
- **🛡️ System Admin:** Healthcare provider credential verification and system governance.

> 🔒 **Security Notice:** In production, users create their personal accounts via the in-app **Register** screen. Never store real passwords or production credentials in public documentation or source repositories.

---

## 📄 License
This project is licensed under the ISC License.
