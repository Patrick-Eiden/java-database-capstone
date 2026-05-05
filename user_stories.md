# Smart Clinic Management System — User Stories

## Admin User Stories

**1. Login**
_As an admin, I want to log in with my username and password so that I can securely access the admin portal._
- Acceptance: Valid credentials redirect to admin dashboard; invalid credentials show an error.

**2. Add Doctors**
_As an admin, I want to add new doctors to the system so that patients can book appointments with them._
- Acceptance: Admin form accepts name, specialty, email, password, phone, available times. Newly added doctor appears in the doctor list immediately.

**3. Delete Doctors**
_As an admin, I want to remove doctors from the system so that the doctor list stays accurate._
- Acceptance: Deletion requires confirmation and cascades to remove that doctor's appointments.

**4. View System Reports**
_As an admin, I want to run stored procedures (e.g. daily appointment report) so that I can review clinic activity._
- Acceptance: Reports return correctly formatted data via stored procedures.

**5. Manage User Access**
_As an admin, I want to enforce role-based access so that doctors and patients only see data relevant to them._
- Acceptance: JWT tokens are validated per role on every protected endpoint.

---

## Patient User Stories

**1. Sign Up / Log In**
_As a patient, I want to register and log in so that I can book appointments._
- Acceptance: New patients can register with email/phone uniqueness check; login returns a JWT.

**2. Search Doctors**
_As a patient, I want to search doctors by name, specialty, and time-of-day so that I find the right doctor quickly._
- Acceptance: Filters update the doctor list in real time without reloading the page.

**3. Book Appointments**
_As a patient, I want to book an available time slot with a doctor so that I can schedule a consultation._
- Acceptance: Only future, currently-free slots can be booked; double-booking is prevented.

**4. View Upcoming Appointments**
_As a patient, I want to see my upcoming appointments so that I can prepare for consultations._
- Acceptance: Dashboard shows a sorted list of future appointments.

**5. Cancel Appointments**
_As a patient, I want to cancel an appointment so that I can free up the slot if my plans change._
- Acceptance: Cancellation removes the appointment and frees the slot.

---

## Doctor User Stories

**1. Log In**
_As a doctor, I want to log in securely so that I can manage my appointments and patients._
- Acceptance: Credentials are validated and a JWT is returned.

**2. View Daily Schedule**
_As a doctor, I want to view my schedule for a chosen day so that I know which patients to expect._
- Acceptance: Schedule view filters by date.

**3. Search Patients by Name**
_As a doctor, I want to search my patient list by name so that I can quickly find a patient's record._
- Acceptance: Patient table filters dynamically as I type.

**4. View Patient Records**
_As a doctor, I want to see a patient's appointment history so that I have context for the consultation._
- Acceptance: Clicking a patient shows past and upcoming appointments.

**5. Write Prescriptions**
_As a doctor, I want to write a prescription for an appointment so that the patient has the treatment plan recorded._
- Acceptance: Prescription is saved to MongoDB and linked to the appointment ID.
