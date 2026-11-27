# CareCircle REST API Specification

**Base URL:** `https://carecircle-production.up.railway.app/api`  
**Authentication:** Bearer JWT in `Authorization` header

---

## 1. Authentication (`/api/auth`)

### POST `/api/auth/register`
Creates a new account.
- **Body:**
  ```json
  {
    "full_name": "Rahul Sharma",
    "email": "rahul.sharma@example.com",
    "phone_number": "+919800000003",
    "password": "Password@123",
    "role": "family_member",
    "preferred_language": "en"
  }
  ```
- **Response (201):**
  ```json
  {
    "success": true,
    "message": "Account registered successfully",
    "data": {
      "user": { "id": "uuid", "full_name": "Rahul Sharma", "role": "family_member" },
      "tokens": { "accessToken": "jwt", "refreshToken": "jwt" }
    }
  }
  ```

### POST `/api/auth/login`
- **Body:** `{ "login_id": "rahul.sharma@example.com", "password": "Password@123" }`
- **Response (200):** User profile, active family circle, and tokens.

---

## 2. Family Circles (`/api/families`)

### POST `/api/families`
- **Body:** `{ "name": "Sharma Parivar", "relationship": "Grandson" }`
- **Response (201):** `{ "id": "fc-uuid", "name": "Sharma Parivar", "invite_code": "CAREWXYZ" }`

### POST `/api/families/join`
- **Body:** `{ "invite_code": "CAREWXYZ", "relationship": "Grandmother", "role": "elderly" }`

### GET `/api/families/:id/dashboard?elderlyId=:id`
Returns today's medicines, active SOS alerts, recent check-in, and vitals.

---

## 3. Medicine Management (`/api/medicines`)

### GET `/api/medicines?family_id=:id&elderly_id=:id`
Returns all medicines, active schedules, and stock levels.

### POST `/api/medicines/confirm-taken`
Elderly or family member confirms dose.
- **Body:** `{ "log_id": "mlog-uuid", "notes": "Taken on time" }`
- **Behavior:** Deducts stock, writes audit record, and sends FCM notification to all authorized family members.

### POST `/api/medicines/snooze`
- **Body:** `{ "log_id": "mlog-uuid", "snooze_minutes": 15 }`

### POST `/api/medicines/skip`
- **Body:** `{ "log_id": "mlog-uuid", "reason": "Feeling nauseous" }`

---

## 4. Emergency SOS (`/api/emergency`)

### POST `/api/emergency/sos`
- **Body:**
  ```json
  {
    "family_id": "fc-sharma-001",
    "elderly_id": "u-senior-001",
    "latitude": 17.4156,
    "longitude": 78.4357,
    "location_address": "Banjara Hills, Hyderabad",
    "trigger_type": "sos_button"
  }
  ```
- **Behavior:**
  1. Inserts active emergency record.
  2. Blasts high-priority push notification to all family circle members with sound & vibration.
  3. Includes Google Maps live link.

---

## 5. Daily Care & Check-ins (`/api/daily-care`)

### POST `/api/daily-care/checkin`
- **Body:** `{ "family_id": "fc-sharma-001", "status": "good", "notes": "Slept well" }`

---

## 6. Health Records (`/api/health-records`)

### POST `/api/health-records`
- **Body:**
  ```json
  {
    "family_id": "fc-sharma-001",
    "elderly_id": "u-senior-001",
    "metric_type": "blood_pressure_systolic",
    "metric_value": 128,
    "secondary_value": 82,
    "unit": "mmHg",
    "source": "manual"
  }
  ```

---

## 7. Caregiver Marketplace (`/api/marketplace`)

- `GET /api/marketplace/categories` – List service categories (Home Nursing, Physiotherapy, etc.)
- `GET /api/marketplace/caregivers` – Search verified providers
- `POST /api/marketplace/bookings` – Place booking request
- `PUT /api/marketplace/bookings/:id/status` – Update booking status
