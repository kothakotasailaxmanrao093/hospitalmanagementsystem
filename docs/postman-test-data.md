# Postman Test Data — Hospital Management System

Base URL for every request below: `http://localhost:8080`

Insert in this order (each resource depends on the id returned by the one before it):

```
Department  --->  Doctor  --->  Prescription  <---  Patient  <---  Insurance
                                     ^
                                  Medicine
```

Whenever a body below needs an id from an earlier step (`departmentId`, `doctorId`, `patientId`,
`medicineIds`), copy the actual `id` Postman got back in that earlier response — don't reuse the
example numbers as-is, since your database will assign its own ids.

---

## 1. Departments

**`POST /api/departments`** — create all 7 first, note down each returned `id`.

```json
{ "name": "Oncology", "location": "Block E, 1st Floor" }
```
```json
{ "name": "Gastroenterology", "location": "Block F, 2nd Floor" }
```
```json
{ "name": "Urology", "location": "Block C, 3rd Floor" }
```
```json
{ "name": "Psychiatry", "location": "Wellness Wing, Ground Floor" }
```
```json
{ "name": "Nephrology", "location": "Block G, 1st Floor" }
```
```json
{ "name": "Pulmonology", "location": "Respiratory Care Wing, 2nd Floor" }
```
```json
{ "name": "Endocrinology", "location": "Block H, 2nd Floor" }
```

**Related operations**

| Method | URL | Body |
|---|---|---|
| GET | `/api/departments/{id}` | — |
| GET | `/api/departments` | — |
| PUT | `/api/departments/{id}` | `{ "name": "Oncology", "location": "Block E, 2nd Floor (renovated)" }` |
| DELETE | `/api/departments/{id}` | — |

Duplicate-name check: POST the same `name` twice → second call should return **409 Conflict**.

---

## 2. Doctors

**`POST /api/doctors`** — one per department above. Replace `departmentId` with the real id from Step 1.

```json
{ "name": "Dr. Neha Bhatt", "specialization": "Oncology", "email": "neha.bhatt@hospital.com", "phone": "9988001122", "departmentId": 1 }
```
```json
{ "name": "Dr. Rohan Malhotra", "specialization": "Gastroenterology", "email": "rohan.malhotra@hospital.com", "phone": "9988001123", "departmentId": 2 }
```
```json
{ "name": "Dr. Divya Menon", "specialization": "Urology", "email": "divya.menon@hospital.com", "phone": "9988001124", "departmentId": 3 }
```
```json
{ "name": "Dr. Karan Chopra", "specialization": "Psychiatry", "email": "karan.chopra@hospital.com", "phone": "9988001125", "departmentId": 4 }
```
```json
{ "name": "Dr. Anjali Desai", "specialization": "Nephrology", "email": "anjali.desai@hospital.com", "phone": "9988001126", "departmentId": 5 }
```
```json
{ "name": "Dr. Suresh Iyer", "specialization": "Pulmonology", "email": "suresh.iyer@hospital.com", "phone": "9988001127", "departmentId": 6 }
```
```json
{ "name": "Dr. Pooja Reddy", "specialization": "Endocrinology", "email": "pooja.reddy@hospital.com", "phone": "9988001128", "departmentId": 7 }
```

**Related operations**

| Method | URL | Body |
|---|---|---|
| GET | `/api/doctors/{id}` | — |
| GET | `/api/doctors?page=0&size=5&sort=name,asc` | — |
| GET | `/api/doctors/by-specialization/Nephrology` | — |
| GET | `/api/doctors/search?specialization=Urology&departmentId={id}` | — |
| PUT | `/api/doctors/{id}` | `{ "name": "Dr. Neha Bhatt", "specialization": "Oncology", "email": "neha.bhatt@hospital.com", "phone": "9988001199", "departmentId": 1 }` |
| PATCH | `/api/doctors/{id}/phone?expectedVersion={version}&phone=9988001100` | — (get `{version}` from a prior GET on that doctor) |
| DELETE | `/api/doctors/{id}` | — |

Uniqueness check: POST a doctor reusing an `email` or `phone` already used above → **409 Conflict**.
Optimistic-lock check: PATCH the same doctor twice with the same `expectedVersion` → the second call returns **409 Conflict**.

---

## 3. Medicines

**`POST /api/medicines`** — no dependencies. (Omeprazole and Azithromycin are seeded with low stock on purpose, to test `low-stock` below.)

```json
{ "name": "Paracetamol", "manufacturer": "Sun Pharma", "price": 12.5, "stockQuantity": 500 }
```
```json
{ "name": "Amoxicillin", "manufacturer": "GSK", "price": 35.0, "stockQuantity": 150 }
```
```json
{ "name": "Metformin", "manufacturer": "Dr. Reddys", "price": 22.75, "stockQuantity": 300 }
```
```json
{ "name": "Omeprazole", "manufacturer": "Cipla", "price": 28.0, "stockQuantity": 8 }
```
```json
{ "name": "Ibuprofen", "manufacturer": "Abbott", "price": 18.5, "stockQuantity": 250 }
```
```json
{ "name": "Cetirizine", "manufacturer": "Cipla", "price": 9.99, "stockQuantity": 400 }
```
```json
{ "name": "Azithromycin", "manufacturer": "Pfizer", "price": 55.0, "stockQuantity": 5 }
```

**Related operations**

| Method | URL | Body |
|---|---|---|
| GET | `/api/medicines/{id}` | — |
| GET | `/api/medicines?page=0&size=10` | — |
| GET | `/api/medicines/low-stock?threshold=10` | — |
| PUT | `/api/medicines/{id}` | `{ "name": "Omeprazole", "manufacturer": "Cipla", "price": 29.5, "stockQuantity": 60 }` |
| DELETE | `/api/medicines/{id}` | — |

---

## 4. Patients

**`POST /api/patients`** — no dependencies.

```json
{ "name": "Ananya Iyer", "dateOfBirth": "1992-03-15", "gender": "Female", "phone": "9012345671", "address": "45 Park Street, Kolkata" }
```
```json
{ "name": "Vikas Chandra", "dateOfBirth": "1985-07-22", "gender": "Male", "phone": "9012345672", "address": "12 Residency Road, Bangalore" }
```
```json
{ "name": "Fatima Sheikh", "dateOfBirth": "1998-11-02", "gender": "Female", "phone": "9012345673", "address": "8 Marine Drive, Mumbai" }
```
```json
{ "name": "Arjun Mehta", "dateOfBirth": "1975-01-30", "gender": "Male", "phone": "9012345674", "address": "22 Civil Lines, Delhi" }
```
```json
{ "name": "Lakshmi Narayan", "dateOfBirth": "2000-06-18", "gender": "Female", "phone": "9012345675", "address": "5 Anna Nagar, Chennai" }
```
```json
{ "name": "Imran Qureshi", "dateOfBirth": "1989-09-09", "gender": "Male", "phone": "9012345676", "address": "17 Banjara Hills, Hyderabad" }
```
```json
{ "name": "Sara Thomas", "dateOfBirth": "1993-12-25", "gender": "Female", "phone": "9012345677", "address": "3 MG Road, Kochi" }
```

**`POST /api/patients/{id}/insurance`** — attach to patients #1, #3 and #5 (One-to-One, replaces any existing insurance on that patient):

```json
{ "provider": "Star Health", "policyNumber": "STAR-2026-10001", "coverageAmount": 500000, "expiryDate": "2028-03-31" }
```
```json
{ "provider": "HDFC Ergo", "policyNumber": "HDFC-2026-20045", "coverageAmount": 300000, "expiryDate": "2027-11-30" }
```
```json
{ "provider": "ICICI Lombard", "policyNumber": "ICICI-2026-30099", "coverageAmount": 750000, "expiryDate": "2029-01-15" }
```

**Related operations**

| Method | URL | Body |
|---|---|---|
| GET | `/api/patients/{id}` | — |
| GET | `/api/patients?page=0&size=10&sort=name,asc&name=Iyer` | — |
| PUT | `/api/patients/{id}` | `{ "name": "Ananya Iyer", "dateOfBirth": "1992-03-15", "gender": "Female", "phone": "9012345671", "address": "45 Park Street, Salt Lake, Kolkata" }` |
| DELETE | `/api/patients/{id}` | — |

Uniqueness check: POST a patient reusing a `phone` already used above → **409 Conflict**.

---

## 5. Prescriptions

**`POST /api/prescriptions`** — replace `doctorId`, `patientId`, `medicineIds` with the real ids you got back above.

```json
{ "doctorId": 1, "patientId": 1, "diagnosis": "Post-chemo fatigue and pain management", "notes": "Review in 2 weeks", "medicineIds": [1, 5] }
```
```json
{ "doctorId": 2, "patientId": 2, "diagnosis": "Acid reflux", "notes": "Avoid spicy food", "medicineIds": [4] }
```
```json
{ "doctorId": 3, "patientId": 3, "diagnosis": "Urinary tract infection", "notes": "Complete the full course", "medicineIds": [2] }
```
```json
{ "doctorId": 4, "patientId": 4, "diagnosis": "Generalized anxiety disorder", "notes": "Weekly follow-up", "medicineIds": [6] }
```
```json
{ "doctorId": 5, "patientId": 5, "diagnosis": "Diabetic nephropathy", "notes": "Monitor kidney function monthly", "medicineIds": [3] }
```
```json
{ "doctorId": 6, "patientId": 6, "diagnosis": "Community-acquired pneumonia", "notes": "Complete 5-day course", "medicineIds": [7] }
```
```json
{ "doctorId": 7, "patientId": 7, "diagnosis": "Type 2 diabetes mellitus", "notes": "Recheck HbA1c in 3 months", "medicineIds": [3, 1] }
```

**Related operations**

| Method | URL | Body |
|---|---|---|
| GET | `/api/prescriptions/{id}` | — |
| GET | `/api/prescriptions/{id}/with-medicines` | — |
| GET | `/api/prescriptions/by-doctor/{doctorId}` | — |
| GET | `/api/prescriptions/by-patient/{patientId}?start=2026-01-01&end=2026-12-31` | — |
| GET | `/api/prescriptions/summaries?page=0&size=10` | — |
| GET | `/api/prescriptions/report/by-doctor?page=0&size=10` | — |
| DELETE | `/api/prescriptions/{id}` | — |

Rollback check: POST a prescription with a `medicineIds` value that doesn't exist (e.g. `[999999]`) → **404**, and no prescription row gets created.

---

## 6. Hibernate demo endpoints (no body, no DTOs — plain strings)

| Method | URL |
|---|---|
| GET | `/api/demo/n-plus-one` |
| GET | `/api/demo/fetch-join/{departmentId}` |
| GET | `/api/demo/lazy/{doctorId}` |
| GET | `/api/demo/eager/{doctorId}` |
| POST | `/api/demo/batch-insert?count=10000` |

---

## Error responses to expect

| Status | When |
|---|---|
| 400 | A required/invalid field fails validation (e.g. blank `name`) |
| 404 | The `{id}` in the URL, or a `medicineIds`/`doctorId`/`patientId` in the body, doesn't exist |
| 409 | Duplicate `email` / `phone` / department `name` / insurance `policyNumber`, or a stale `version` on the doctor PATCH endpoint |
