# Smart Clinic Management System — Schema Design

This document describes the database design for the Smart Clinic Management System. The system uses a polyglot persistence approach: **MySQL** for structured relational data and **MongoDB** for flexible, document-oriented data such as prescriptions.

---

## 1. MySQL Database Design (Relational)

The relational database stores entities with strong relationships and well-defined schemas: admins, doctors, patients, and appointments.

### Table: `admin`

| Column     | Type         | Constraints                  | Description                  |
|------------|--------------|------------------------------|------------------------------|
| id         | BIGINT       | PRIMARY KEY, AUTO_INCREMENT  | Unique admin identifier      |
| username   | VARCHAR(100) | NOT NULL, UNIQUE             | Admin login name             |
| password   | VARCHAR(255) | NOT NULL                     | Hashed password              |

```sql
CREATE TABLE admin (
    id        BIGINT       AUTO_INCREMENT PRIMARY KEY,
    username  VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL
);
```

### Table: `doctor`

| Column         | Type         | Constraints                  | Description                       |
|----------------|--------------|------------------------------|-----------------------------------|
| id             | BIGINT       | PRIMARY KEY, AUTO_INCREMENT  | Unique doctor identifier          |
| name           | VARCHAR(100) | NOT NULL                     | Doctor's full name                |
| specialty      | VARCHAR(50)  | NOT NULL                     | Medical specialty                 |
| email          | VARCHAR(100) | NOT NULL, UNIQUE             | Email address                     |
| password       | VARCHAR(255) | NOT NULL                     | Hashed password                   |
| phone          | VARCHAR(15)  | NOT NULL                     | Phone number                      |

```sql
CREATE TABLE doctor (
    id        BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(100) NOT NULL,
    specialty VARCHAR(50)  NOT NULL,
    email     VARCHAR(100) NOT NULL UNIQUE,
    password  VARCHAR(255) NOT NULL,
    phone     VARCHAR(15)  NOT NULL
);
```

### Table: `doctor_available_times`

Element collection of available time slots for each doctor.

```sql
CREATE TABLE doctor_available_times (
    doctor_id       BIGINT      NOT NULL,
    available_times VARCHAR(50) NOT NULL,
    FOREIGN KEY (doctor_id) REFERENCES doctor(id) ON DELETE CASCADE
);
```

### Table: `patient`

| Column   | Type         | Constraints                  | Description              |
|----------|--------------|------------------------------|--------------------------|
| id       | BIGINT       | PRIMARY KEY, AUTO_INCREMENT  | Unique patient ID        |
| name     | VARCHAR(100) | NOT NULL                     | Patient's full name      |
| email    | VARCHAR(100) | NOT NULL, UNIQUE             | Email address            |
| password | VARCHAR(255) | NOT NULL                     | Hashed password          |
| phone    | VARCHAR(15)  | NOT NULL                     | Phone number             |
| address  | VARCHAR(255) | NOT NULL                     | Home address             |

```sql
CREATE TABLE patient (
    id       BIGINT       AUTO_INCREMENT PRIMARY KEY,
    name     VARCHAR(100) NOT NULL,
    email    VARCHAR(100) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    phone    VARCHAR(15)  NOT NULL,
    address  VARCHAR(255) NOT NULL
);
```

### Table: `appointment`

| Column           | Type      | Constraints                          | Description                        |
|------------------|-----------|--------------------------------------|------------------------------------|
| id               | BIGINT    | PRIMARY KEY, AUTO_INCREMENT          | Unique appointment ID              |
| doctor_id        | BIGINT    | NOT NULL, FK → doctor(id)            | Reference to the doctor            |
| patient_id       | BIGINT    | NOT NULL, FK → patient(id)           | Reference to the patient           |
| appointment_time | DATETIME  | NOT NULL                             | Date and time of the appointment   |
| status           | INT       | NOT NULL DEFAULT 0                   | 0 = Scheduled, 1 = Completed       |

```sql
CREATE TABLE appointment (
    id               BIGINT   AUTO_INCREMENT PRIMARY KEY,
    doctor_id        BIGINT   NOT NULL,
    patient_id       BIGINT   NOT NULL,
    appointment_time DATETIME NOT NULL,
    status           INT      NOT NULL DEFAULT 0,
    FOREIGN KEY (doctor_id)  REFERENCES doctor(id),
    FOREIGN KEY (patient_id) REFERENCES patient(id)
);
```

### Relationships

- `appointment.doctor_id`  → `doctor.id`  (Many-to-One)
- `appointment.patient_id` → `patient.id` (Many-to-One)
- `doctor_available_times.doctor_id` → `doctor.id` (One-to-Many element collection)

---

## 2. MongoDB Database Design (Document-Based)

MongoDB is used for prescriptions because they have flexible structures, may contain nested data, and benefit from schema-less storage.

### Collection: `prescriptions`

Each document represents a prescription issued by a doctor for a patient during an appointment.

```json
{
  "_id": "ObjectId('64f8a1b2c3d4e5f6a7b8c9d0')",
  "patientName": "John Smith",
  "appointmentId": 132,
  "medication": "Vitamin C tablets",
  "dosage": "500mg",
  "doctorNotes": "Take twice a day after meals."
}
```

### Field Constraints

| Field         | Type   | Required | Notes                                   |
|---------------|--------|----------|-----------------------------------------|
| _id           | ObjectId | Yes    | Auto-generated MongoDB ID               |
| patientName   | String | Yes      | 3–100 characters                        |
| appointmentId | Long   | Yes      | References appointment.id in MySQL      |
| medication    | String | Yes      | 3–100 characters                        |
| dosage        | String | Yes      | Required dosage instructions            |
| doctorNotes   | String | No       | Optional, max 200 characters            |

---

## 3. Design Rationale

| Concern                  | Decision                                                                 |
|--------------------------|--------------------------------------------------------------------------|
| Strong relationships     | MySQL — patients, doctors, appointments need referential integrity       |
| Flexible / nested data   | MongoDB — prescriptions vary in shape (notes, multi-medication entries)  |
| Cross-database link      | `appointmentId` field in prescription document references MySQL primary key |
| Authentication           | Passwords stored hashed (BCrypt) in both `admin`, `doctor`, `patient`    |
| Scalability of reporting | Stored procedures in MySQL handle aggregation queries efficiently        |
