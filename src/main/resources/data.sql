INSERT INTO patients (id, id_card_no, first_name, last_name, phone_number, birthday)
VALUES (gen_random_uuid(),  'ABC123456', 'Anna', 'Nowak', '600100200', '1990-05-12'),
       (gen_random_uuid(),  'CBA654321', 'Rychu', 'Peja', '211521152',
        '1976-09-17') ON CONFLICT DO NOTHING;

INSERT INTO doctors (id, name, specialization, surname)
VALUES (gen_random_uuid(), 'Jan', 'Rapowanie', 'Peja'),
       (gen_random_uuid(), 'Jan', 'Leczenie', 'Chrzan')
       ON CONFLICT DO NOTHING;

INSERT INTO hospitals (id, name, city, zip_code, street, building_number)
VALUES (gen_random_uuid(), 'Underground', 'Poznan', '12-345', 'Poznanska', NULL)
    ON CONFLICT DO NOTHING;

INSERT INTO hospital_doctor (hospital_id, doctor_id)
VALUES ('f6c0b9ed-9ab3-4d83-958b-69c37b6aa0de', '378f800a-64b5-4c6a-ac79-bae0c722383f'),
        ('f6c0b9ed-9ab3-4d83-958b-69c37b6aa0de', '450863cc-5547-4097-80be-fa8773305e6b')
    ON CONFLICT DO NOTHING;
