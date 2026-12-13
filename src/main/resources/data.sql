INSERT INTO patients (id, id_card_no, first_name, last_name, phone_number, birthday)
VALUES ('5c3170c2-08e3-4108-9eda-ef18c75c9d3b', 'ABC123456', 'Anna', 'Nowak', '600100200', '1990-05-12'),
       ('e774c912-a4e4-4c95-8ce2-7fcefd74bbd2', 'CBA654321', 'Rychu', 'Peja', '211521152',
        '1976-09-17') ON CONFLICT DO NOTHING;

INSERT INTO doctors (id, name, specialization, surname, fallback_doctor_id)
VALUES ('3c854c85-12c7-4d11-bb1d-d17186393d3a', 'Jan', 'Leczenie', 'Chrzan', NULL),
       ('001e155b-0eae-49e9-9e82-ec58423626df', 'Jan', 'Rapowanie', 'Peja', '3c854c85-12c7-4d11-bb1d-d17186393d3a'),
       ('87654321-12c7-4d11-bb1d-000000000000', 'Janek', 'Leczenie', 'Chrzanek', NULL) ON CONFLICT DO NOTHING;

INSERT INTO hospitals (id, name, city, zip_code, street, building_number)
VALUES ('5dbaa99a-9960-47a9-9b97-25462bf7ec0d', 'Underground', 'Poznan', '12-345', 'Poznanska',NULL),
       ('12345678-9960-47a9-9b97-25462bf7ec0d', 'Szpital w Poznaniu', 'Poznan', '12-345', 'Poznanska','1') ON CONFLICT DO NOTHING;

INSERT INTO hospital_doctor (hospital_id, doctor_id)
VALUES ('5dbaa99a-9960-47a9-9b97-25462bf7ec0d', '001e155b-0eae-49e9-9e82-ec58423626df'),
       ('5dbaa99a-9960-47a9-9b97-25462bf7ec0d', '3c854c85-12c7-4d11-bb1d-d17186393d3a') ON CONFLICT DO NOTHING;

-- INSERT INTO appointments (id, doctor_id, patient_id, start_time, end_time)
-- VALUES ('12345678-0eae-49e9-9e82-ec58423626df', '001e155b-0eae-49e9-9e82-ec58423626df', 'e774c912-a4e4-4c95-8ce2-7fcefd74bbd2', '2030-01-09T09:00:00', '2030-01-09 12:00:00')
