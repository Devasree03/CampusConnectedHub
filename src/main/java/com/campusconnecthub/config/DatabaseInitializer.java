package com.campusconnecthub.config;

import com.campusconnecthub.entity.*;
import com.campusconnecthub.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;

@Component
public class DatabaseInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentProfileRepository studentProfileRepository;
    private final ClubRepository clubRepository;
    private final ClubMemberRepository clubMemberRepository;
    private final EventRepository eventRepository;
    private final EventRegistrationRepository eventRegistrationRepository;
    private final AnnouncementRepository announcementRepository;
    private final OpportunityRepository opportunityRepository;
    private final AttendanceRepository attendanceRepository;
    private final PasswordEncoder passwordEncoder;

    public DatabaseInitializer(UserRepository userRepository,
                               StudentProfileRepository studentProfileRepository,
                               ClubRepository clubRepository,
                               ClubMemberRepository clubMemberRepository,
                               EventRepository eventRepository,
                               EventRegistrationRepository eventRegistrationRepository,
                               AnnouncementRepository announcementRepository,
                               OpportunityRepository opportunityRepository,
                               AttendanceRepository attendanceRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentProfileRepository = studentProfileRepository;
        this.clubRepository = clubRepository;
        this.clubMemberRepository = clubMemberRepository;
        this.eventRepository = eventRepository;
        this.eventRegistrationRepository = eventRegistrationRepository;
        this.announcementRepository = announcementRepository;
        this.opportunityRepository = opportunityRepository;
        this.attendanceRepository = attendanceRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) throws Exception {
        if (userRepository.count() > 0) {
            return;
        }

        System.out.println("Seeding database with campus records...");

        // 1. Users
        User superAdmin = User.builder()
                .name("Super Administrator")
                .email("admin@campusconnect.edu")
                .password(passwordEncoder.encode("Admin@123"))
                .role("ROLE_SUPER_ADMIN")
                .department("All")
                .build();

        User cseAdmin = User.builder()
                .name("CSE Dept Admin")
                .email("dept.cse@campusconnect.edu")
                .password(passwordEncoder.encode("Admin@123"))
                .role("ROLE_DEPARTMENT_ADMIN")
                .department("CSE")
                .build();

        User itAdmin = User.builder()
                .name("IT Dept Admin")
                .email("dept.it@campusconnect.edu")
                .password(passwordEncoder.encode("Admin@123"))
                .role("ROLE_DEPARTMENT_ADMIN")
                .department("IT")
                .build();

        User raghavi = User.builder()
                .name("Raghavi")
                .email("raghavi@campusconnect.edu")
                .password(passwordEncoder.encode("Student@123"))
                .role("ROLE_STUDENT")
                .department("IT")
                .year("3rd Year")
                .build();

        User siddharth = User.builder()
                .name("Siddharth Roy")
                .email("siddharth@campusconnect.edu")
                .password(passwordEncoder.encode("Student@123"))
                .role("ROLE_STUDENT")
                .department("ECE")
                .year("4th Year")
                .build();

        User aanya = User.builder()
                .name("Aanya Sharma")
                .email("aanya@campusconnect.edu")
                .password(passwordEncoder.encode("Student@123"))
                .role("ROLE_STUDENT")
                .department("CSE")
                .year("2nd Year")
                .build();

        userRepository.saveAll(Arrays.asList(superAdmin, cseAdmin, itAdmin, raghavi, siddharth, aanya));

        // 1.1 Student Profiles
        studentProfileRepository.save(StudentProfile.builder()
                .user(raghavi)
                .fullName("Raghavi")
                .email("raghavi@campusconnect.edu")
                .registerNumber("REG2023IT001")
                .department("IT")
                .yearOfStudy("3rd Year")
                .phoneNumber("9876543210")
                .build());

        studentProfileRepository.save(StudentProfile.builder()
                .user(siddharth)
                .fullName("Siddharth Roy")
                .email("siddharth@campusconnect.edu")
                .registerNumber("REG2022ECE042")
                .department("ECE")
                .yearOfStudy("4th Year")
                .phoneNumber("9876543211")
                .build());

        studentProfileRepository.save(StudentProfile.builder()
                .user(aanya)
                .fullName("Aanya Sharma")
                .email("aanya@campusconnect.edu")
                .registerNumber("REG2024CSE015")
                .department("CSE")
                .yearOfStudy("2nd Year")
                .phoneNumber("9876543212")
                .build());

        // 2. Clubs
        Club codingClub = Club.builder()
                .clubName("Coding Club")
                .description("A vibrant community for coders to learn, build projects, and prepare for competitive coding challenges.")
                .category("Technical")
                .department("CSE")
                .createdBy(cseAdmin)
                .build();

        Club roboticsClub = Club.builder()
                .clubName("Robotics Club")
                .description("Exploring automation, IoT, and embedded systems. We design, build, and program robots for national competitions.")
                .category("Robotics")
                .department("ECE")
                .createdBy(superAdmin)
                .build();

        Club photoClub = Club.builder()
                .clubName("Photography Club")
                .description("Capture moments, tell stories. Join us for weekly photo walks, editing workshops, and exhibitions.")
                .category("Creative")
                .department("IT")
                .createdBy(itAdmin)
                .build();

        clubRepository.saveAll(Arrays.asList(codingClub, roboticsClub, photoClub));

        // 3. Club Members
        clubMemberRepository.save(ClubMember.builder().user(raghavi).club(codingClub).build());
        clubMemberRepository.save(ClubMember.builder().user(raghavi).club(roboticsClub).build());
        clubMemberRepository.save(ClubMember.builder().user(siddharth).club(codingClub).build());
        clubMemberRepository.save(ClubMember.builder().user(siddharth).club(photoClub).build());
        clubMemberRepository.save(ClubMember.builder().user(aanya).club(roboticsClub).build());

        // 4. Events
        Event event1 = Event.builder()
                .title("Tech Fest 2027")
                .description("Our annual national level technical symposium. Events include coding, web designing, paper presentation, and gaming.")
                .date(LocalDateTime.of(2027, 8, 15, 9, 30))
                .venue("Auditorium")
                .category("Tech Fest")
                .department("CSE")
                .maxSeats(100)
                .createdBy(cseAdmin)
                .build();

        Event event2 = Event.builder()
                .title("AI Workshop")
                .description("Hands-on training session on AI & Machine Learning. Topics: Deep Learning, Neural Networks, and building simple models.")
                .date(LocalDateTime.of(2027, 8, 20, 10, 0))
                .venue("Seminar Hall")
                .category("Workshop")
                .department("IT")
                .maxSeats(1) // Set maxSeats to 1 for AI Workshop to demonstrate full capacity
                .createdBy(itAdmin)
                .build();

        Event event3 = Event.builder()
                .title("Hackathon 2027")
                .description("A 24-hour non-stop coding sprint to build innovative solutions for real-world college and community challenges.")
                .date(LocalDateTime.of(2027, 8, 25, 9, 0))
                .venue("Lab Block")
                .category("Competition")
                .department("CSE")
                .maxSeats(50)
                .createdBy(cseAdmin)
                .build();

        eventRepository.saveAll(Arrays.asList(event1, event2, event3));

        // 5. Event Registrations & Waitlists
        eventRegistrationRepository.save(EventRegistration.builder().user(raghavi).event(event1).status("REGISTERED").build());
        eventRegistrationRepository.save(EventRegistration.builder().user(raghavi).event(event2).status("REGISTERED").build());
        eventRegistrationRepository.save(EventRegistration.builder().user(siddharth).event(event1).status("REGISTERED").build());
        // Siddharth is waitlisted for AI Workshop (event2) since capacity = 1
        eventRegistrationRepository.save(EventRegistration.builder().user(siddharth).event(event2).status("WAITLISTED").build());
        eventRegistrationRepository.save(EventRegistration.builder().user(aanya).event(event3).status("REGISTERED").build());

        // 6. Announcements
        announcementRepository.save(Announcement.builder()
                .title("CSE Semester Exam Schedule Released")
                .message("The end semester examination schedules for CSE department have been posted. Exams commence on November 15th.")
                .category("Academic")
                .department("CSE")
                .createdBy(cseAdmin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("IT Hackathon Registration Open")
                .message("Registrations for IT Hackathon 2027 are officially open. Register in teams of 2 to 4 before August 22nd.")
                .category("Event")
                .department("IT")
                .createdBy(itAdmin)
                .build());

        announcementRepository.save(Announcement.builder()
                .title("Independence Day Celebration")
                .message("Join us for flag hoisting and cultural programs on August 15th at 8:00 AM in the campus ground.")
                .category("Event")
                .department("All")
                .createdBy(superAdmin)
                .build());

        // 7. Opportunities
        opportunityRepository.save(Opportunity.builder()
                .title("Internship - Web Development")
                .companyName("TechLabs")
                .description("We are looking for a Web Development intern proficient in HTML, CSS, JavaScript, and Java Spring Boot. Duration: 6 months.")
                .deadline(LocalDate.of(2027, 8, 30))
                .category("Internship")
                .department("IT")
                .createdBy(itAdmin)
                .build());

        opportunityRepository.save(Opportunity.builder()
                .title("Placement Drive - CSE TechForce")
                .companyName("TechForce Systems")
                .description("On-campus recruitment drive for CSE final year B.Tech students. Role: Associate Software Engineer. CTC: 8 LPA.")
                .deadline(LocalDate.of(2027, 9, 5))
                .category("Placement")
                .department("CSE")
                .createdBy(cseAdmin)
                .build());

        // 8. Seed Sample Attendance Records
        attendanceRepository.save(Attendance.builder()
                .event(event1)
                .user(raghavi)
                .status("PRESENT")
                .markedBy(cseAdmin)
                .build());

        attendanceRepository.save(Attendance.builder()
                .event(event1)
                .user(siddharth)
                .status("ABSENT")
                .markedBy(cseAdmin)
                .build());

        System.out.println("Campus Connect Hub Database successfully seeded.");
    }
}
