-- ===========================================================
-- Stored Procedures for the Smart Clinic Management System
-- ===========================================================
-- Run these once in your `cms` database. After they exist,
-- you can `CALL` them as shown in docs/sql_submissions.md.

USE cms;

-- ----------- 1. GetDailyAppointmentReportByDoctor -----------
DROP PROCEDURE IF EXISTS GetDailyAppointmentReportByDoctor;

DELIMITER $$

CREATE PROCEDURE GetDailyAppointmentReportByDoctor(IN report_date DATE)
BEGIN
    SELECT
        d.name        AS doctor_name,
        d.specialty   AS specialty,
        p.name        AS patient_name,
        p.phone       AS patient_phone,
        a.appointment_time,
        a.status
    FROM appointment a
    JOIN doctor  d ON a.doctor_id  = d.id
    JOIN patient p ON a.patient_id = p.id
    WHERE DATE(a.appointment_time) = report_date
    ORDER BY a.appointment_time;
END$$

DELIMITER ;

-- ----------- 2. GetDoctorWithMostPatientsByMonth ------------
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByMonth;

DELIMITER $$

CREATE PROCEDURE GetDoctorWithMostPatientsByMonth(IN input_month INT, IN input_year INT)
BEGIN
    SELECT
        d.id    AS doctor_id,
        d.name  AS doctor_name,
        COUNT(DISTINCT a.patient_id) AS patients_seen
    FROM appointment a
    JOIN doctor d ON a.doctor_id = d.id
    WHERE MONTH(a.appointment_time) = input_month
      AND YEAR(a.appointment_time)  = input_year
    GROUP BY d.id, d.name
    ORDER BY patients_seen DESC
    LIMIT 1;
END$$

DELIMITER ;

-- ----------- 3. GetDoctorWithMostPatientsByYear -------------
DROP PROCEDURE IF EXISTS GetDoctorWithMostPatientsByYear;

DELIMITER $$

CREATE PROCEDURE GetDoctorWithMostPatientsByYear(IN input_year INT)
BEGIN
    SELECT
        d.id    AS doctor_id,
        d.name  AS doctor_name,
        COUNT(DISTINCT a.patient_id) AS patients_seen
    FROM appointment a
    JOIN doctor d ON a.doctor_id = d.id
    WHERE YEAR(a.appointment_time) = input_year
    GROUP BY d.id, d.name
    ORDER BY patients_seen DESC
    LIMIT 1;
END$$

DELIMITER ;
