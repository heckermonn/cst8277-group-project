USE `acmehealth`;

INSERT INTO `patient`(`first_name`, `last_name`, `email`, `phone`, `insurance_plan`, `created`, `updated`) VALUES ('John', 'Smith', 'jsmith@algonquincollege.com', '6131112222', 'Medicare', now(), now());
INSERT INTO `patient`(`first_name`, `last_name`, `email`, `phone`, `insurance_plan`, `created`, `updated`) VALUES ('Mary', 'Brown', 'mbrown@algonquincollege.com', '6138889999', 'Self-Pay', now(), now());

INSERT INTO `insurance_plan`(`name`) VALUES ('PPO');
INSERT INTO `insurance_plan`(`name`) VALUES ('HMO');
INSERT INTO `insurance_plan`(`name`) VALUES ('EPO');
INSERT INTO `insurance_plan`(`name`) VALUES ('POS');
INSERT INTO `insurance_plan`(`name`) VALUES ('Medicare');
INSERT INTO `insurance_plan`(`name`) VALUES ('Medicaid');
INSERT INTO `insurance_plan`(`name`) VALUES ('Self-Pay');

INSERT INTO `doctor`(`first_name`, `last_name`, `credential`, `created`, `updated`) VALUES ('Charles', 'Xavier', 'Neurology', now(), now());
INSERT INTO `doctor`(`first_name`, `last_name`, `credential`, `created`, `updated`) VALUES ('Stephen', 'Strange', 'Family Medicine', now(), now());
INSERT INTO `doctor`(`first_name`, `last_name`, `credential`, `created`, `updated`) VALUES ('Meredith', 'Grey', 'Plastic Surgery', now(), now());

INSERT INTO `credential`(`name`) VALUES ('Anatomical Pathology');
INSERT INTO `credential`(`name`) VALUES ('Anesthesiology');
INSERT INTO `credential`(`name`) VALUES ('Cardiology');
INSERT INTO `credential`(`name`) VALUES ('Cardiovascular/Thoracic Surgery');
INSERT INTO `credential`(`name`) VALUES ('Clinical Immunology/Allergy');
INSERT INTO `credential`(`name`) VALUES ('Critical Care Medicine');
INSERT INTO `credential`(`name`) VALUES ('Dermatology');
INSERT INTO `credential`(`name`) VALUES ('Diagnostic Radiology');
INSERT INTO `credential`(`name`) VALUES ('Emergency Medicine');
INSERT INTO `credential`(`name`) VALUES ('Endocrinology and Metabolism');
INSERT INTO `credential`(`name`) VALUES ('Family Medicine');
INSERT INTO `credential`(`name`) VALUES ('Gastroenterology');
INSERT INTO `credential`(`name`) VALUES ('General Internal Medicine');
INSERT INTO `credential`(`name`) VALUES ('General Surgery');
INSERT INTO `credential`(`name`) VALUES ('General/Clinical Pathology');
INSERT INTO `credential`(`name`) VALUES ('Geriatric Medicine');
INSERT INTO `credential`(`name`) VALUES ('Hematology');
INSERT INTO `credential`(`name`) VALUES ('Medical Biochemistry');
INSERT INTO `credential`(`name`) VALUES ('Medical Genetics');
INSERT INTO `credential`(`name`) VALUES ('Medical Microbiology and Infectious Diseases');
INSERT INTO `credential`(`name`) VALUES ('Medical Oncology');
INSERT INTO `credential`(`name`) VALUES ('Nephrology');
INSERT INTO `credential`(`name`) VALUES ('Neurology');
INSERT INTO `credential`(`name`) VALUES ('Neurosurgery');
INSERT INTO `credential`(`name`) VALUES ('Nuclear Medicine');
INSERT INTO `credential`(`name`) VALUES ('Obstetrics/Gynecology');
INSERT INTO `credential`(`name`) VALUES ('Occupational Medicine');
INSERT INTO `credential`(`name`) VALUES ('Ophthalmology');
INSERT INTO `credential`(`name`) VALUES ('Orthopedic Surgery');
INSERT INTO `credential`(`name`) VALUES ('Otolaryngology');
INSERT INTO `credential`(`name`) VALUES ('Pediatrics');
INSERT INTO `credential`(`name`) VALUES ('Physical Medicine and Rehabilitation (PM & R)');
INSERT INTO `credential`(`name`) VALUES ('Plastic Surgery');
INSERT INTO `credential`(`name`) VALUES ('Psychiatry');
INSERT INTO `credential`(`name`) VALUES ('Public Health and Preventive Medicine (PhPm)');
INSERT INTO `credential`(`name`) VALUES ('Radiation Oncology');
INSERT INTO `credential`(`name`) VALUES ('Respirology');
INSERT INTO `credential`(`name`) VALUES ('Rheumatology');
INSERT INTO `credential`(`name`) VALUES ('Rheumatology');

INSERT INTO `medical_procedure`(`procedure_code`, `procedure_title`, `duration_minutes`, `telehealth`, `created`, `updated`) VALUES ('CPT9921', 'Established Patient Office Visit', 30, 0, now(), now());
INSERT INTO `medical_procedure`(`procedure_code`, `procedure_title`, `duration_minutes`, `telehealth`, `created`, `updated`) VALUES ('CPT9300', 'Electrocardiogram (ECG)', 60, 0, now(), now());
INSERT INTO `medical_procedure`(`procedure_code`, `procedure_title`, `duration_minutes`, `telehealth`, `created`, `updated`) VALUES ('CPT9000', 'Virtual Online Appointment', 15, 1, now(), now());

INSERT INTO `quarter`(`name`) VALUES ('Q1');
INSERT INTO `quarter`(`name`) VALUES ('Q2');
INSERT INTO `quarter`(`name`) VALUES ('Q3');
INSERT INTO `quarter`(`name`) VALUES ('Q4');

INSERT INTO `appointment_status`(`status`) VALUES ('SCH');
INSERT INTO `appointment_status`(`status`) VALUES ('CNF');
INSERT INTO `appointment_status`(`status`) VALUES ('CHK');
INSERT INTO `appointment_status`(`status`) VALUES ('CMP');
INSERT INTO `appointment_status`(`status`) VALUES ('CXL');
INSERT INTO `appointment_status`(`status`) VALUES ('NOS');
-- WHERE:  SCH = Scheduled, CNF = Confirmed, CHK = Checked-in, CMP = Completed, CXL = Cancelled, NOS = No-show.

INSERT INTO `support_group`(`name`, `description`, `chronic_care`, `created`, `updated`) VALUES ('Diabetes Management Circle', 'Weekly meetup for patients managing Type 1/Type 2 diabetes', true, now(), now());
INSERT INTO `support_group`(`name`, `description`, `chronic_care`, `created`, `updated`) VALUES ('New Parents Wellness Group', 'Peer support for postpartum recovery and newborn care', false, now(), now());

-- data for table `security_role`
INSERT INTO `security_role` (`role_id`, `name`)
  VALUES (1, 'ADMIN_ROLE'), (2, 'USER_ROLE');

-- data for table `security_user`
-- value for `password_hash` column computed by PBKDF2HashGenerator
--   user 'admin', password 'admin'
--   user 'cst8277', password '8277'
INSERT INTO `security_user` (`user_id`, `password_hash`, `username`, `patient_id`)
  VALUES (1, 'PBKDF2WithHmacSHA256:2048:hYKwYbuwalL2mbXT3Lx8QgJuTWT8GgZcGljMPEW+TZA=:6GmiBW47QsKVgqF7wzt/wjQAMDd0RVMok3M8WPu8Y1U=', 'admin', null),
         (2, 'PBKDF2WithHmacSHA256:2048:ZJC4ipE7LQOZzOQyd2ch7VOxHJWwrVfDFTbo9H+U5Fw=:j5Wulo/tVmolv8hqu0k5ejTOPEMbzviQXStg/0/c6Qo=', 'cst8277', 1);

--  data for table `user_has_role`
INSERT INTO `user_has_role` (`user_id`, `role_id`)
  VALUES (1, 1), (2, 2);
