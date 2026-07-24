#!/usr/bin/env bash
# End-to-end walkthrough of the Hospital Management System API.
#
# Inserts 7 sample records into every independent resource (Department, Doctor,
# Medicine, Patient), links them into Insurance + Prescription records, then
# exercises the read/update/delete operations against that data - in the order
# the foreign keys actually require:
#
#   Department --> Doctor --> Prescription <-- Patient <-- Insurance
#                              ^
#                           Medicine
#
# Requires: the app running on localhost:8080, curl, jq.
# Usage:    ./scripts/api-flow-demo.sh

set -uo pipefail

BASE="http://localhost:8080/api"

# ---- helper: call an endpoint, pretty-print the response, expose $BODY/$STATUS ----
req() {
  local method="$1" path="$2" data="${3:-}"
  local raw
  if [ -n "$data" ]; then
    raw=$(curl -s -w '\n%{http_code}' -X "$method" "$BASE$path" -H 'Content-Type: application/json' -d "$data")
  else
    raw=$(curl -s -w '\n%{http_code}' -X "$method" "$BASE$path")
  fi
  STATUS=$(echo "$raw" | tail -n1)
  BODY=$(echo "$raw" | sed '$d')
  echo "-> $method $path  [HTTP $STATUS]"
  echo "$BODY" | jq . 2>/dev/null || echo "$BODY"
  echo
}

section() {
  echo "=================================================================="
  echo "$1"
  echo "=================================================================="
}

# ============================================================
# STEP 1 - Departments (7) - no dependencies, must exist first
# ============================================================
section "STEP 1: Create 7 Departments"

req POST /departments '{"name":"Oncology","location":"Block E, 1st Floor"}'
DEPT1=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Gastroenterology","location":"Block F, 2nd Floor"}'
DEPT2=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Urology","location":"Block C, 3rd Floor"}'
DEPT3=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Psychiatry","location":"Wellness Wing, Ground Floor"}'
DEPT4=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Nephrology","location":"Block G, 1st Floor"}'
DEPT5=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Pulmonology","location":"Respiratory Care Wing, 2nd Floor"}'
DEPT6=$(echo "$BODY" | jq -r '.id')

req POST /departments '{"name":"Endocrinology","location":"Block H, 2nd Floor"}'
DEPT7=$(echo "$BODY" | jq -r '.id')

echo "Department ids: $DEPT1 $DEPT2 $DEPT3 $DEPT4 $DEPT5 $DEPT6 $DEPT7"

# ============================================================
# STEP 2 - Doctors (7) - each needs a departmentId from Step 1
# ============================================================
section "STEP 2: Create 7 Doctors (one per department)"

req POST /doctors "{\"name\":\"Dr. Neha Bhatt\",\"specialization\":\"Oncology\",\"email\":\"neha.bhatt@hospital.com\",\"phone\":\"9988001122\",\"departmentId\":$DEPT1}"
DOC1=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Rohan Malhotra\",\"specialization\":\"Gastroenterology\",\"email\":\"rohan.malhotra@hospital.com\",\"phone\":\"9988001123\",\"departmentId\":$DEPT2}"
DOC2=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Divya Menon\",\"specialization\":\"Urology\",\"email\":\"divya.menon@hospital.com\",\"phone\":\"9988001124\",\"departmentId\":$DEPT3}"
DOC3=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Karan Chopra\",\"specialization\":\"Psychiatry\",\"email\":\"karan.chopra@hospital.com\",\"phone\":\"9988001125\",\"departmentId\":$DEPT4}"
DOC4=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Anjali Desai\",\"specialization\":\"Nephrology\",\"email\":\"anjali.desai@hospital.com\",\"phone\":\"9988001126\",\"departmentId\":$DEPT5}"
DOC5=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Suresh Iyer\",\"specialization\":\"Pulmonology\",\"email\":\"suresh.iyer@hospital.com\",\"phone\":\"9988001127\",\"departmentId\":$DEPT6}"
DOC6=$(echo "$BODY" | jq -r '.id')

req POST /doctors "{\"name\":\"Dr. Pooja Reddy\",\"specialization\":\"Endocrinology\",\"email\":\"pooja.reddy@hospital.com\",\"phone\":\"9988001128\",\"departmentId\":$DEPT7}"
DOC7=$(echo "$BODY" | jq -r '.id')

echo "Doctor ids: $DOC1 $DOC2 $DOC3 $DOC4 $DOC5 $DOC6 $DOC7"

# Try creating doctor #1 again with the same email -> proves the uniqueness fix works (expect 409)
section "STEP 2b: Re-POST doctor #1's email to confirm uniqueness is enforced (expect HTTP 409)"
req POST /doctors '{"name":"Dr. Duplicate Test","specialization":"Oncology","email":"neha.bhatt@hospital.com","phone":"0000000000"}'

# ============================================================
# STEP 3 - Medicines (7) - no dependencies
# ============================================================
section "STEP 3: Create 7 Medicines"

req POST /medicines '{"name":"Paracetamol","manufacturer":"Sun Pharma","price":12.5,"stockQuantity":500}'
MED1=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Amoxicillin","manufacturer":"GSK","price":35.0,"stockQuantity":150}'
MED2=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Metformin","manufacturer":"Dr. Reddys","price":22.75,"stockQuantity":300}'
MED3=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Omeprazole","manufacturer":"Cipla","price":28.0,"stockQuantity":8}'
MED4=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Ibuprofen","manufacturer":"Abbott","price":18.5,"stockQuantity":250}'
MED5=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Cetirizine","manufacturer":"Cipla","price":9.99,"stockQuantity":400}'
MED6=$(echo "$BODY" | jq -r '.id')

req POST /medicines '{"name":"Azithromycin","manufacturer":"Pfizer","price":55.0,"stockQuantity":5}'
MED7=$(echo "$BODY" | jq -r '.id')

echo "Medicine ids: $MED1 $MED2 $MED3 $MED4 $MED5 $MED6 $MED7 (Omeprazole and Azithromycin seeded deliberately low on stock)"

# ============================================================
# STEP 4 - Patients (7) - no dependencies
# ============================================================
section "STEP 4: Create 7 Patients"

req POST /patients '{"name":"Ananya Iyer","dateOfBirth":"1992-03-15","gender":"Female","phone":"9012345671","address":"45 Park Street, Kolkata"}'
PAT1=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Vikas Chandra","dateOfBirth":"1985-07-22","gender":"Male","phone":"9012345672","address":"12 Residency Road, Bangalore"}'
PAT2=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Fatima Sheikh","dateOfBirth":"1998-11-02","gender":"Female","phone":"9012345673","address":"8 Marine Drive, Mumbai"}'
PAT3=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Arjun Mehta","dateOfBirth":"1975-01-30","gender":"Male","phone":"9012345674","address":"22 Civil Lines, Delhi"}'
PAT4=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Lakshmi Narayan","dateOfBirth":"2000-06-18","gender":"Female","phone":"9012345675","address":"5 Anna Nagar, Chennai"}'
PAT5=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Imran Qureshi","dateOfBirth":"1989-09-09","gender":"Male","phone":"9012345676","address":"17 Banjara Hills, Hyderabad"}'
PAT6=$(echo "$BODY" | jq -r '.id')

req POST /patients '{"name":"Sara Thomas","dateOfBirth":"1993-12-25","gender":"Female","phone":"9012345677","address":"3 MG Road, Kochi"}'
PAT7=$(echo "$BODY" | jq -r '.id')

echo "Patient ids: $PAT1 $PAT2 $PAT3 $PAT4 $PAT5 $PAT6 $PAT7"

# ============================================================
# STEP 5 - Insurance - attaches to an existing patient id (Step 4), One-to-One
# ============================================================
section "STEP 5: Attach Insurance to 3 of the 7 patients"

req POST "/patients/$PAT1/insurance" '{"provider":"Star Health","policyNumber":"STAR-2026-10001","coverageAmount":500000,"expiryDate":"2028-03-31"}'
req POST "/patients/$PAT3/insurance" '{"provider":"HDFC Ergo","policyNumber":"HDFC-2026-20045","coverageAmount":300000,"expiryDate":"2027-11-30"}'
req POST "/patients/$PAT5/insurance" '{"provider":"ICICI Lombard","policyNumber":"ICICI-2026-30099","coverageAmount":750000,"expiryDate":"2029-01-15"}'

# ============================================================
# STEP 6 - Prescriptions (7) - needs a doctorId, patientId and medicineId(s) that already exist
# ============================================================
section "STEP 6: Create 7 Prescriptions (linking Doctor + Patient + Medicines)"

req POST /prescriptions "{\"doctorId\":$DOC1,\"patientId\":$PAT1,\"diagnosis\":\"Post-chemo fatigue and pain management\",\"notes\":\"Review in 2 weeks\",\"medicineIds\":[$MED1,$MED5]}"
RX1=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC2,\"patientId\":$PAT2,\"diagnosis\":\"Acid reflux\",\"notes\":\"Avoid spicy food\",\"medicineIds\":[$MED4]}"
RX2=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC3,\"patientId\":$PAT3,\"diagnosis\":\"Urinary tract infection\",\"notes\":\"Complete the full course\",\"medicineIds\":[$MED2]}"
RX3=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC4,\"patientId\":$PAT4,\"diagnosis\":\"Generalized anxiety disorder\",\"notes\":\"Weekly follow-up\",\"medicineIds\":[$MED6]}"
RX4=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC5,\"patientId\":$PAT5,\"diagnosis\":\"Diabetic nephropathy\",\"notes\":\"Monitor kidney function monthly\",\"medicineIds\":[$MED3]}"
RX5=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC6,\"patientId\":$PAT6,\"diagnosis\":\"Community-acquired pneumonia\",\"notes\":\"Complete 5-day course\",\"medicineIds\":[$MED7]}"
RX6=$(echo "$BODY" | jq -r '.id')

req POST /prescriptions "{\"doctorId\":$DOC7,\"patientId\":$PAT7,\"diagnosis\":\"Type 2 diabetes mellitus\",\"notes\":\"Recheck HbA1c in 3 months\",\"medicineIds\":[$MED3,$MED1]}"
RX7=$(echo "$BODY" | jq -r '.id')

echo "Prescription ids: $RX1 $RX2 $RX3 $RX4 $RX5 $RX6 $RX7"

# Try prescribing an invalid medicine id -> proves the transactional rollback (Feature 19): expect 404, and none of RX1-7 above get corrupted
section "STEP 6b: Prescribe a non-existent medicine id to prove the transaction rolls back (expect HTTP 404)"
req POST /prescriptions "{\"doctorId\":$DOC1,\"patientId\":$PAT1,\"diagnosis\":\"Should never be saved\",\"medicineIds\":[999999]}"

# ============================================================
# STEP 7 - Read operations on the data created above
# ============================================================
section "STEP 7a: Departments - get one, list all"
req GET "/departments/$DEPT1"
req GET "/departments"

section "STEP 7b: Doctors - get one, paginated+sorted list, by-specialization, search"
req GET "/doctors/$DOC1"
req GET "/doctors?page=0&size=5&sort=name,asc"
req GET "/doctors/by-specialization/Nephrology"
req GET "/doctors/search?specialization=Urology"
req GET "/doctors/search?departmentId=$DEPT6"

section "STEP 7c: Medicines - get one, paginated list, low-stock"
req GET "/medicines/$MED4"
req GET "/medicines?page=0&size=10"
req GET "/medicines/low-stock?threshold=10"

section "STEP 7d: Patients - get one, paginated+filtered list"
req GET "/patients/$PAT1"
req GET "/patients?page=0&size=10&sort=name,asc&name=Iyer"

section "STEP 7e: Prescriptions - get one, fetch-joined, by-doctor, by-patient date range, summaries, report"
req GET "/prescriptions/$RX1"
req GET "/prescriptions/$RX1/with-medicines"
req GET "/prescriptions/by-doctor/$DOC1"
req GET "/prescriptions/by-patient/$PAT1?start=2026-01-01&end=2026-12-31"
req GET "/prescriptions/summaries?page=0&size=10"
req GET "/prescriptions/report/by-doctor?page=0&size=10"

# ============================================================
# STEP 8 - Update operations
# ============================================================
section "STEP 8a: Full update (dirty checking) - Department, Doctor, Medicine, Patient"
req PUT "/departments/$DEPT1" '{"name":"Oncology","location":"Block E, 2nd Floor (renovated)"}'
req PUT "/doctors/$DOC1" "{\"name\":\"Dr. Neha Bhatt\",\"specialization\":\"Oncology\",\"email\":\"neha.bhatt@hospital.com\",\"phone\":\"9988001199\",\"departmentId\":$DEPT1}"
req PUT "/medicines/$MED4" '{"name":"Omeprazole","manufacturer":"Cipla","price":29.5,"stockQuantity":60}'
req PUT "/patients/$PAT1" '{"name":"Ananya Iyer","dateOfBirth":"1992-03-15","gender":"Female","phone":"9012345671","address":"45 Park Street, Salt Lake, Kolkata"}'

section "STEP 8b: Optimistic locking demo (Feature 23) on Doctor #1"
req GET "/doctors/$DOC1"
CURRENT_VERSION=$(echo "$BODY" | jq -r '.version')
echo "Current version is $CURRENT_VERSION - updating phone with the correct version (expect HTTP 200)"
req PATCH "/doctors/$DOC1/phone?expectedVersion=$CURRENT_VERSION&phone=9988001100"
echo "Retrying with the SAME (now stale) version (expect HTTP 409 Conflict)"
req PATCH "/doctors/$DOC1/phone?expectedVersion=$CURRENT_VERSION&phone=9988001111"

# ============================================================
# STEP 9 - Delete operations (soft delete - row stays, deleted=true)
# ============================================================
section "STEP 9: Soft-delete one of each (Prescription, Patient, Doctor, Medicine, Department)"
req DELETE "/prescriptions/$RX7"
req DELETE "/patients/$PAT7"
req DELETE "/doctors/$DOC7"
req DELETE "/medicines/$MED7"
req DELETE "/departments/$DEPT7"

section "STEP 9b: Confirm the soft-deleted doctor now 404s on GET (expect HTTP 404)"
req GET "/doctors/$DOC7"

section "DONE - full flow complete: Department -> Doctor -> Medicine -> Patient -> Insurance -> Prescription -> read/update/delete"
