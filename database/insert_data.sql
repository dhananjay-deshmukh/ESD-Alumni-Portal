-- =============================================================================
-- insert_data.sql
-- Realistic Indian seed data for development and viva demonstration.
--
-- IMPORTANT — before running, replace the two placeholder strings:
--   ALUMNI_GMAIL  → your own Google account e-mail (used to log in as alumni)
--   ADMIN_GMAIL   → the Google account e-mail for the admin user
--
-- Rows are inserted parent-first (students → alumni → organisations → …).
-- Child rows reference parents via subqueries on unique columns instead of
-- hard-coded ids so the script is order-independent and re-runnable.
-- =============================================================================

-- =============================================================================
-- 1. students  (8 rows; 5 will become alumni, 3 will not)
-- =============================================================================

INSERT INTO students (roll_number, first_name, last_name, email, graduation_year) VALUES
-- Roll numbers follow two programme formats: MT (M.Tech.) and IMT (Integrated M.Tech.)
('MT2019001', 'Rahul',    'Sharma',         'rahul.sharma@iiitb.ac.in',    2023),
('MT2019002', 'Ananya',   'Rao',            'ananya.rao@iiitb.ac.in',      2023),
('IMT2018005','Vikram',   'Nair',           'vikram.nair@iiitb.ac.in',     2022),
('MT2020003', 'Priya',    'Krishnamurthy',  'priya.k@iiitb.ac.in',         2024),
('IMT2019007','Arjun',    'Mehta',          'arjun.mehta@iiitb.ac.in',     2023),
-- The three students below have NOT registered on the alumni portal yet.
-- Useful for demonstrating "student not found in alumni table" error cases later.
('MT2021001', 'Deepa',    'Pillai',         'deepa.pillai@iiitb.ac.in',    2024),
('IMT2020002','Sameer',   'Khan',           'sameer.khan@iiitb.ac.in',     2024),
('MT2020005', 'Nandini',  'Iyer',           'nandini.iyer@iiitb.ac.in',    2024);

-- =============================================================================
-- 2. alumni  (5 rows — one for each of the first five students above)
--    The first row uses ALUMNI_GMAIL so you can log in immediately after setup.
-- =============================================================================

-- Alumni #1 — replace ALUMNI_GMAIL with your real Google account e-mail
INSERT INTO alumni (student_id, email, contact_number, secondary_email, secondary_contact_number)
VALUES (
    (SELECT id FROM students WHERE roll_number = 'MT2019001'),
    'dhananjaywa2002@gmail.com',
    '+91-9876543210',
    NULL,
    NULL
);

-- Alumni #2
INSERT INTO alumni (student_id, email, contact_number, secondary_email, secondary_contact_number)
VALUES (
    (SELECT id FROM students WHERE roll_number = 'MT2019002'),
    'ananya.rao@example.com',
    '+91-9845612345',
    'ananya.r@gmail.com',
    NULL
);

-- Alumni #3
INSERT INTO alumni (student_id, email, contact_number, secondary_email, secondary_contact_number)
VALUES (
    (SELECT id FROM students WHERE roll_number = 'IMT2018005'),
    'vikram.nair@example.com',
    '+91-9900112233',
    'v.nair@outlook.com',
    '+91-8800112233'
);

-- Alumni #4
INSERT INTO alumni (student_id, email, contact_number, secondary_email, secondary_contact_number)
VALUES (
    (SELECT id FROM students WHERE roll_number = 'MT2020003'),
    'priya.k@example.com',
    '+91-9712345678',
    NULL,
    NULL
);

-- Alumni #5
INSERT INTO alumni (student_id, email, contact_number, secondary_email, secondary_contact_number)
VALUES (
    (SELECT id FROM students WHERE roll_number = 'IMT2019007'),
    'arjun.mehta@example.com',
    '+91-9638527410',
    'arjun.m@gmail.com',
    NULL
);

-- =============================================================================
-- 3. organisations  (10 rows — the master list managed by admin)
-- =============================================================================

INSERT INTO organisations (name, address) VALUES
('Infosys Bengaluru',   'Electronics City Phase 1, Bengaluru, Karnataka 560100'),
('Google Hyderabad',    'Salarpuria Magnitude, Madhapur, Hyderabad, Telangana 500081'),
('Flipkart',            'Embassy Tech Village, Outer Ring Road, Bengaluru, Karnataka 560103'),
('Microsoft IDC',       'Signature Building, Hitech City, Hyderabad, Telangana 500081'),
('Zoho Chennai',        'Estancia IT Park, GST Road, Vallancherry, Chennai, Tamil Nadu 600032'),
('Razorpay',            'SJR Cyber, 22 Laskar Hosur Road, Bengaluru, Karnataka 560030'),
('Swiggy',              'Mahadeva Kodigehalli, Bengaluru, Karnataka 560092'),
('TCS Pune',            'Hinjewadi IT Park, Pune, Maharashtra 411057'),
('Atlassian Bengaluru', 'Prestige Atlanta, 80 Feet Road, Bengaluru, Karnataka 560025'),
('Juspay',              'AMR Tech Park, Sarjapur Road, Bengaluru, Karnataka 560034');

-- =============================================================================
-- 4. alumni_education  (2 rows per alumnus for first three; 1 each for the rest)
--    Degrees represent typical pre-IIITB undergraduate + the IIITB programme.
-- =============================================================================

-- Rahul Sharma (MT2019001) — 2 education records
INSERT INTO alumni_education (alumni_id, degree, college_name, address, joining_year, passing_year) VALUES
(
    (SELECT id FROM alumni WHERE email = 'dhananjaywa2002@gmail.com'),
    'B.E. Computer Science and Engineering',
    'BMS College of Engineering',
    'Bull Temple Road, Basavanagudi, Bengaluru, Karnataka 560019',
    2015, 2019
),
(
    (SELECT id FROM alumni WHERE email = 'dhananjaywa2002@gmail.com'),
    'M.Tech. Computer Science and Engineering',
    'IIIT Bangalore',
    '26/C, Electronics City, Hosur Road, Bengaluru, Karnataka 560100',
    2019, 2023
);

-- Ananya Rao (MT2019002) — 2 education records
INSERT INTO alumni_education (alumni_id, degree, college_name, address, joining_year, passing_year) VALUES
(
    (SELECT id FROM alumni WHERE email = 'ananya.rao@example.com'),
    'B.Tech. Information Technology',
    'PES University',
    '100 Feet Ring Road, Banashankari Stage III, Bengaluru, Karnataka 560085',
    2015, 2019
),
(
    (SELECT id FROM alumni WHERE email = 'ananya.rao@example.com'),
    'M.Tech. Data Science and Machine Learning',
    'IIIT Bangalore',
    '26/C, Electronics City, Hosur Road, Bengaluru, Karnataka 560100',
    2019, 2023
);

-- Vikram Nair (IMT2018005) — 2 education records
INSERT INTO alumni_education (alumni_id, degree, college_name, address, joining_year, passing_year) VALUES
(
    (SELECT id FROM alumni WHERE email = 'vikram.nair@example.com'),
    'B.E. Electronics and Communication',
    'NIT Calicut',
    'NIT Campus, Kozhikode, Kerala 673601',
    2014, 2018
),
(
    (SELECT id FROM alumni WHERE email = 'vikram.nair@example.com'),
    'Integrated M.Tech. Software Engineering',
    'IIIT Bangalore',
    '26/C, Electronics City, Hosur Road, Bengaluru, Karnataka 560100',
    2018, 2022
);

-- Priya Krishnamurthy (MT2020003) — 2 education records
INSERT INTO alumni_education (alumni_id, degree, college_name, address, joining_year, passing_year) VALUES
(
    (SELECT id FROM alumni WHERE email = 'priya.k@example.com'),
    'B.Tech. Computer Science and Engineering',
    'VIT Vellore',
    'VIT University Campus, Vellore, Tamil Nadu 632014',
    2016, 2020
),
(
    (SELECT id FROM alumni WHERE email = 'priya.k@example.com'),
    'M.Tech. Software Engineering',
    'IIIT Bangalore',
    '26/C, Electronics City, Hosur Road, Bengaluru, Karnataka 560100',
    2020, 2024
);

-- Arjun Mehta (IMT2019007) — 1 education record
INSERT INTO alumni_education (alumni_id, degree, college_name, address, joining_year, passing_year) VALUES
(
    (SELECT id FROM alumni WHERE email = 'arjun.mehta@example.com'),
    'B.E. Computer Science and Engineering',
    'BITS Pilani',
    'Vidya Vihar, Pilani, Rajasthan 333031',
    2015, 2019
);

-- =============================================================================
-- 5. alumni_organisation  (mix of past and current stints; at least one NULL leaving_date)
-- =============================================================================

-- Rahul Sharma — was at Infosys, now at Razorpay (leaving_date NULL = currently working)
INSERT INTO alumni_organisation (alumni_id, organisation_id, position, joining_date, leaving_date) VALUES
(
    (SELECT id FROM alumni WHERE email = 'dhananjaywa2002@gmail.com'),
    (SELECT id FROM organisations WHERE name = 'Infosys Bengaluru'),
    'Systems Engineer',
    '2023-07-15',
    '2024-06-30'
),
(
    (SELECT id FROM alumni WHERE email = 'dhananjaywa2002@gmail.com'),
    (SELECT id FROM organisations WHERE name = 'Razorpay'),
    'Software Engineer II',
    '2024-07-08',
    NULL   -- currently working here
);

-- Ananya Rao — directly at Flipkart, still there
INSERT INTO alumni_organisation (alumni_id, organisation_id, position, joining_date, leaving_date) VALUES
(
    (SELECT id FROM alumni WHERE email = 'ananya.rao@example.com'),
    (SELECT id FROM organisations WHERE name = 'Flipkart'),
    'Data Analyst',
    '2023-08-01',
    NULL   -- currently working here
);

-- Vikram Nair — TCS then moved to Microsoft
INSERT INTO alumni_organisation (alumni_id, organisation_id, position, joining_date, leaving_date) VALUES
(
    (SELECT id FROM alumni WHERE email = 'vikram.nair@example.com'),
    (SELECT id FROM organisations WHERE name = 'TCS Pune'),
    'Systems Engineer',
    '2022-07-01',
    '2023-05-31'
),
(
    (SELECT id FROM alumni WHERE email = 'vikram.nair@example.com'),
    (SELECT id FROM organisations WHERE name = 'Microsoft IDC'),
    'Software Development Engineer',
    '2023-06-19',
    NULL   -- currently working here
);

-- Priya Krishnamurthy — just joined Google
INSERT INTO alumni_organisation (alumni_id, organisation_id, position, joining_date, leaving_date) VALUES
(
    (SELECT id FROM alumni WHERE email = 'priya.k@example.com'),
    (SELECT id FROM organisations WHERE name = 'Google Hyderabad'),
    'Software Engineer',
    '2024-07-22',
    NULL   -- currently working here
);

-- Arjun Mehta — Zoho → Swiggy → Atlassian (3 stints, latest is current)
INSERT INTO alumni_organisation (alumni_id, organisation_id, position, joining_date, leaving_date) VALUES
(
    (SELECT id FROM alumni WHERE email = 'arjun.mehta@example.com'),
    (SELECT id FROM organisations WHERE name = 'Zoho Chennai'),
    'Software Developer',
    '2019-07-01',
    '2021-06-30'
),
(
    (SELECT id FROM alumni WHERE email = 'arjun.mehta@example.com'),
    (SELECT id FROM organisations WHERE name = 'Swiggy'),
    'Senior Software Engineer',
    '2021-07-19',
    '2023-07-31'
),
(
    (SELECT id FROM alumni WHERE email = 'arjun.mehta@example.com'),
    (SELECT id FROM organisations WHERE name = 'Atlassian Bengaluru'),
    'Software Engineer II',
    '2023-08-21',
    NULL   -- currently working here
);

-- =============================================================================
-- 6. admin_users  (replace ADMIN_GMAIL with your admin Google account e-mail)
-- =============================================================================

INSERT INTO admin_users (email, name) VALUES
('dhananjay.cse2002@gmail.com', 'Outreach Admin');
