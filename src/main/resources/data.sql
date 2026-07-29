-- Campus Connect Hub Sample Data
-- Password for all users is "Password@123" (BCrypt: $2a$10$n4qGfK5q4Y.Fw3QO91a0XOm8r1f/FskFfM7kS1vK8P1XWv0lG1d/a)
-- Or specifically:
-- Admin: admin@campusconnect.edu / Admin@123 (BCrypt: $2a$10$sO8C56rG.GszkQ9r3/zNreO6x5J3mDq3mIecnF6F8Gj83xQ9pT/5a)
-- Student Raghavi: raghavi@campusconnect.edu / Student@123 (BCrypt: $2a$10$7RszQ7pB7sJ72L7x34L7xe3K7eR3Q8L/Kq5qR5xQp9J7bTszQ7paS)

-- 1. Insert Users
INSERT INTO users (id, name, email, password, role, department, enabled, created_at) VALUES
(1, 'Administrator', 'admin@campusconnect.edu', '$2a$10$sO8C56rG.GszkQ9r3/zNreO6x5J3mDq3mIecnF6F8Gj83xQ9pT/5a', 'ROLE_ADMIN', 'Computer Science & Engineering', true, NOW()),
(2, 'Raghavi', 'raghavi@campusconnect.edu', '$2a$10$7RszQ7pB7sJ72L7x34L7xe3K7eR3Q8L/Kq5qR5xQp9J7bTszQ7paS', 'ROLE_STUDENT', 'Information Technology', true, NOW()),
(3, 'Siddharth Roy', 'siddharth@campusconnect.edu', '$2a$10$7RszQ7pB7sJ72L7x34L7xe3K7eR3Q8L/Kq5qR5xQp9J7bTszQ7paS', 'ROLE_STUDENT', 'Electronics & Communication', true, NOW()),
(4, 'Aanya Sharma', 'aanya@campusconnect.edu', '$2a$10$7RszQ7pB7sJ72L7x34L7xe3K7eR3Q8L/Kq5qR5xQp9J7bTszQ7paS', 'ROLE_STUDENT', 'Computer Science & Engineering', true, NOW());

-- 2. Insert Clubs
INSERT INTO clubs (id, club_name, description, created_by, created_at) VALUES
(1, 'Coding Club', 'A vibrant community for coders to learn, build projects, and prepare for competitive coding challenges.', 1, NOW()),
(2, 'Robotics Club', 'Exploring automation, IoT, and embedded systems. We design, build, and program robots for national competitions.', 1, NOW()),
(3, 'Photography Club', 'Capture moments, tell stories. Join us for weekly photo walks, editing workshops, and exhibitions.', 1, NOW());

-- 3. Insert Club Members
INSERT INTO club_members (id, user_id, club_id, joined_at) VALUES
(1, 2, 1, NOW()), -- Raghavi joined Coding Club
(2, 2, 2, NOW()), -- Raghavi joined Robotics Club
(3, 3, 1, NOW()), -- Siddharth joined Coding Club
(4, 3, 3, NOW()), -- Siddharth joined Photography Club
(5, 4, 2, NOW()); -- Aanya joined Robotics Club

-- 4. Insert Events
INSERT INTO events (id, title, description, date, venue, created_by, created_at) VALUES
(1, 'Tech Fest 2027', 'Our annual national level technical symposium. Events include coding, web designing, paper presentation, and gaming.', '2027-08-15 09:30:00', 'Auditorium', 1, NOW()),
(2, 'AI Workshop', 'Hands-on training session on AI & Machine Learning. Topics: Deep Learning, Neural Networks, and building simple models.', '2027-08-20 10:00:00', 'Seminar Hall', 1, NOW()),
(3, 'Hackathon 2027', 'A 24-hour non-stop coding sprint to build innovative solutions for real-world college and community challenges.', '2027-08-25 09:00:00', 'Lab Block', 1, NOW());

-- 5. Insert Event Registrations
INSERT INTO event_registrations (id, user_id, event_id, registered_at) VALUES
(1, 2, 1, NOW()), -- Raghavi registered for Tech Fest 2027
(2, 2, 2, NOW()), -- Raghavi registered for AI Workshop
(3, 3, 1, NOW()), -- Siddharth registered for Tech Fest
(4, 4, 3, NOW()); -- Aanya registered for Hackathon

-- 6. Insert Announcements
INSERT INTO announcements (id, title, message, category, created_by, created_at) VALUES
(1, 'Semester Exam Schedule Released', 'The end semester examination schedules for all departments have been posted. Exams commence on November 15th.', 'Academic', 1, NOW() - INTERVAL 5 DAY),
(2, 'Hackathon Registration Open', 'Registrations for Hackathon 2027 are officially open. Register in teams of 2 to 4 before August 22nd.', 'Event', 1, NOW() - INTERVAL 3 DAY),
(3, 'Independence Day Celebration', 'Join us for flag hoisting and cultural programs on August 15th at 8:00 AM in the campus ground.', 'Event', 1, NOW() - INTERVAL 2 DAY),
(4, 'Library Timings Updated', 'The central library will remain open until 10:00 PM on weekdays starting from next Monday.', 'Circular', 1, NOW() - INTERVAL 1 DAY);

-- 7. Insert Opportunities
INSERT INTO opportunities (id, title, description, deadline, category, created_by, created_at) VALUES
(1, 'Internship - Web Development', 'We are looking for a Web Development intern proficient in HTML, CSS, JavaScript, and Java Spring Boot. Duration: 6 months.', '2027-08-30', 'Internship', 1, NOW()),
(2, 'Hackathon - Smart India Hack', 'Apply for the institutional screening round of Smart India Hackathon. Cash prizes and direct entry.', '2027-08-25', 'Hackathon', 1, NOW()),
(3, 'Placement Drive - TechForce', 'On-campus recruitment drive for final year B.Tech students. Role: Associate Software Engineer. CTC: 8 LPA.', '2027-09-05', 'Placement', 1, NOW()),
(4, 'Design Competition', 'Showcase your UI/UX design skills. Theme: Redesigning Campus Management Portal. Exciting prizes.', '2027-08-28', 'Competition', 1, NOW());
