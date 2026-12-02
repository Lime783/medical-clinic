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

-- INSERT INTO hospital_doctor (hospital_id, doctor_id)
-- VALUES ('f242e18d-5f78-4fbb-8c50-11ef4f057ead', '0f0f0ad9-7b71-473d-b426-f8e83d09727d'),
--         ('f242e18d-5f78-4fbb-8c50-11ef4f057ead', '19496bf7-b953-47e7-9a91-40ee2274b212')
--     ON CONFLICT DO NOTHING;
