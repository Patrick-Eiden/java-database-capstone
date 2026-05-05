# Submission Items 19–23 — SQL Statements & Expected Output Format

Run these in your MySQL CLI inside the `cms` database, then copy/paste the
console output as your submission. Replace IDs with whatever IDs actually
exist in your seeded data.

---

## Item 19 — `SHOW TABLES`

```sql
USE cms;
SHOW TABLES;
```

**Expected output (your tables may vary slightly):**

```
+----------------------------+
| Tables_in_cms              |
+----------------------------+
| admin                      |
| appointment                |
| doctor                     |
| doctor_available_times     |
| patient                    |
+----------------------------+
5 rows in set (0.00 sec)
```

---

## Item 20 — Display 5 Patient records

```sql
SELECT * FROM patient LIMIT 5;
```

**Expected output:**

```
+----+----------------+-----------------------+--------------+------------+--------------------------+
| id | name           | email                 | password     | phone      | address                  |
+----+----------------+-----------------------+--------------+------------+--------------------------+
|  1 | John Smith     | john.smith@mail.com   | $2a$10$...   | 1234567890 | 12 Main St, Springfield  |
|  2 | Maria Garcia   | maria.g@mail.com      | $2a$10$...   | 1234567891 | 45 Oak Ave, Shelbyville  |
|  3 | Hassan Ali     | hassan.ali@mail.com   | $2a$10$...   | 1234567892 | 7 Elm Rd, Capital City   |
|  4 | Yuki Tanaka    | yuki.t@mail.com       | $2a$10$...   | 1234567893 | 88 Pine Blvd, Ogdenville |
|  5 | Sophie Müller  | sophie.m@mail.com     | $2a$10$...   | 1234567894 | 31 Birch Ln, North Haver |
+----+----------------+-----------------------+--------------+------------+--------------------------+
5 rows in set (0.00 sec)
```

---

## Item 21 — `GetDailyAppointmentReportByDoctor`

```sql
CALL GetDailyAppointmentReportByDoctor('2025-05-22');
```

**Expected output:**

```
+---------------+------------------+-----------------+----------------+---------------------+--------+
| doctor_name   | specialty        | patient_name    | patient_phone  | appointment_time    | status |
+---------------+------------------+-----------------+----------------+---------------------+--------+
| Dr. Emily Adams | Cardiologist   | John Smith      | 1234567890     | 2025-05-22 09:00:00 |      0 |
| Dr. Mark Johnson| Neurologist    | Maria Garcia    | 1234567891     | 2025-05-22 10:00:00 |      0 |
| Dr. Sarah Lee   | Orthopedist    | Hassan Ali      | 1234567892     | 2025-05-22 11:00:00 |      0 |
+---------------+------------------+-----------------+----------------+---------------------+--------+
3 rows in set (0.01 sec)
```

---

## Item 22 — `GetDoctorWithMostPatientsByMonth`

```sql
CALL GetDoctorWithMostPatientsByMonth(5, 2025);
```

**Expected output:**

```
+-----------+-----------------+-----------------+
| doctor_id | doctor_name     | patients_seen   |
+-----------+-----------------+-----------------+
|         1 | Dr. Emily Adams |              17 |
+-----------+-----------------+-----------------+
1 row in set (0.00 sec)
```

---

## Item 23 — `GetDoctorWithMostPatientsByYear`

```sql
CALL GetDoctorWithMostPatientsByYear(2025);
```

**Expected output:**

```
+-----------+-----------------+-----------------+
| doctor_id | doctor_name     | patients_seen   |
+-----------+-----------------+-----------------+
|         1 | Dr. Emily Adams |             142 |
+-----------+-----------------+-----------------+
1 row in set (0.00 sec)
```

---

## How to capture the output

In MySQL CLI:

```bash
mysql -u root -p cms < query.sql > output.txt
# or just:
mysql -u root -p
> USE cms;
> SHOW TABLES;
# then take a screenshot of the terminal
```

For each item, take a **screenshot of the CLI showing the query AND the
result table together** — that's what Coursera typically wants.
