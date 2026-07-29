# Campus Connect Hub

Campus Connect Hub is a centralized college management platform that helps students stay connected with campus activities.

It is built as a complete full-stack web application with a **Java 25 & Spring Boot 3** backend, **MySQL 8** database, and a **dynamic HTML5/CSS3/Bootstrap 5 SPA** frontend.

---

## Technical Stack
- **Frontend**: HTML5, CSS3, Bootstrap 5, Vanilla JavaScript (Single Page Application architecture)
- **Backend**: Spring Boot 3.4.1, Spring Security 6, JPA Hibernate, JWT Authentication, Bean Validation
- **Database**: MySQL 8
- **Build Tool**: Maven

---

## Design System (Poster Reference Specs)
- **Dark Blue Primary**: `#08162f`
- **Dark Blue Secondary**: `#0b1c3a`
- **Amber Gold Accent**: `#f5b800`
- **Card Background**: `#ffffff` (White, rounded, elevated cards)

---

## Seed User Accounts
On the first application startup, if the database is empty, it will automatically populate default credentials:
- **Administrator**:
  - **Email**: `admin@campusconnect.edu`
  - **Password**: `Admin@123`
  - **Role**: `ROLE_ADMIN`
- **Student (Raghavi)**:
  - **Email**: `raghavi@campusconnect.edu`
  - **Password**: `Student@123`
  - **Role**: `ROLE_STUDENT`

Other default students (`siddharth@campusconnect.edu`, `aanya@campusconnect.edu`), clubs ("Coding Club", "Robotics Club"), events, announcements, and career opportunities are pre-seeded automatically.

---

## Folder Structure
```text
CampusConnectedHub/
├── pom.xml
├── README.md
└── src/
    └── main/
        ├── java/
        │   └── com/
        │       └── campusconnecthub/
        │           ├── CampusConnectHubApplication.java
        │           ├── config/
        │           │   └── DatabaseInitializer.java
        │           ├── security/
        │           │   ├── JwtTokenProvider.java
        │           │   ├── JwtAuthenticationFilter.java
        │           │   ├── CustomUserDetailsService.java
        │           │   └── SecurityConfig.java
        │           ├── entity/
        │           │   ├── User.java
        │           │   ├── Event.java
        │           │   ├── EventRegistration.java
        │           │   ├── Club.java
        │           │   ├── ClubMember.java
        │           │   ├── Announcement.java
        │           │   └── Opportunity.java
        │           ├── dto/
        │           │   ├── LoginRequest.java
        │           │   ├── RegisterRequest.java
        │           │   ├── AuthResponse.java
        │           │   ├── UserDto.java
        │           │   ├── EventDto.java
        │           │   ├── ClubDto.java
        │           │   ├── AnnouncementDto.java
        │           │   ├── OpportunityDto.java
        │           │   └── DashboardStatsDto.java
        │           ├── repository/
        │           │   ├── UserRepository.java
        │           │   ├── EventRepository.java
        │           │   ├── EventRegistrationRepository.java
        │           │   ├── ClubRepository.java
        │           │   ├── ClubMemberRepository.java
        │           │   ├── AnnouncementRepository.java
        │           │   └── OpportunityRepository.java
        │           ├── service/
        │           │   ├── AuthService.java
        │           │   ├── EventService.java
        │           │   ├── ClubService.java
        │           │   ├── AnnouncementService.java
        │           │   ├── OpportunityService.java
        │           │   └── UserService.java
        │           │   └── impl/
        │           │       ├── AuthServiceImpl.java
        │           │       ├── EventServiceImpl.java
        │           │       ├── ClubServiceImpl.java
        │           │       ├── AnnouncementServiceImpl.java
        │           │       ├── OpportunityServiceImpl.java
        │           │       └── UserServiceImpl.java
        │           ├── controller/
        │           │   ├── AuthController.java
        │           │   ├── EventController.java
        │           │   ├── ClubController.java
        │           │   ├── AnnouncementController.java
        │           │   ├── OpportunityController.java
        │           │   └── UserController.java
        │           └── exception/
        │               ├── ResourceNotFoundException.java
        │               ├── BadRequestException.java
        │               └── GlobalExceptionHandler.java
        └── resources/
            ├── application.properties
            ├── schema.sql
            ├── data.sql
            └── static/
                ├── index.html
                ├── css/
                │   └── styles.css
                └── js/
                    └── app.js
```

---

## REST API Documentation

### 1. Auth Module (`/api/auth`)
- `POST /api/auth/register`: Register a student.
- `POST /api/auth/login`: Login user. Returns JWT bearer token.

### 2. User & Analytics Module (`/api/users`)
- `GET /api/users/profile`: Retrieve profile of logged in user.
- `PUT /api/users/profile`: Edit details (Name/Dept).
- `GET /api/users/stats`: Aggregates metrics for the student or admin dashboard.
- `GET /api/users` *(Admin only)*: Page-wise listing of all users.
- `DELETE /api/users/{id}` *(Admin only)*: Remove a user.

### 3. Events Module (`/api/events`)
- `GET /api/events`: Page-wise view of events (publicly searchable).
- `GET /api/events/{id}`: Single event details.
- `POST /api/events` *(Admin only)*: Add new event.
- `PUT /api/events/{id}` *(Admin only)*: Update details.
- `DELETE /api/events/{id}` *(Admin only)*: Remove event.
- `POST /api/events/{id}/register` *(Student only)*: Sign up.
- `POST /api/events/{id}/cancel` *(Student only)*: Deregister.

### 4. Clubs Module (`/api/clubs`)
- `GET /api/clubs`: Page-wise view of clubs.
- `POST /api/clubs` *(Admin only)*: Create club.
- `PUT /api/clubs/{id}` *(Admin only)*: Update details.
- `DELETE /api/clubs/{id}` *(Admin only)*: Delete club.
- `POST /api/clubs/{id}/join` *(Student only)*: Become member.
- `POST /api/clubs/{id}/leave` *(Student only)*: Resign membership.

### 5. Announcements Module (`/api/announcements`)
- `GET /api/announcements`: Page-wise bulletins list.
- `POST /api/announcements` *(Admin only)*: Publish notice.
- `PUT /api/announcements/{id}` *(Admin only)*: Update announcement.
- `DELETE /api/announcements/{id}` *(Admin only)*: Remove announcement.

### 6. Opportunities Module (`/api/opportunities`)
- `GET /api/opportunities`: Listings filtered by category/text.
- `POST /api/opportunities` *(Admin only)*: Create opportunity.
- `PUT /api/opportunities/{id}` *(Admin only)*: Update details.
- `DELETE /api/opportunities/{id}` *(Admin only)*: Delete opportunity.

---

## Build & Execution Instructions

### Prerequisites
1. **Java Development Kit (JDK) 25** installed.
2. **Maven 3.x** installed.
3. **MySQL 8 Server** running locally.

### Setup Steps
1. Create a MySQL database schema named `campus_connect_db`:
   ```sql
   CREATE DATABASE campus_connect_db;
   ```
2. Update database username and password parameters in the configurations file:
   [application.properties](file:///c:/Users/KARTHICK/Downloads/CampusConnectedHub/src/main/resources/application.properties)
3. Navigate to the project root directory and build using Maven:
   ```bash
   mvn clean package -DskipTests
   ```
4. Run the Spring Boot application:
   ```bash
   mvn spring-boot:run
   ```
5. Open browser at: `http://localhost:8080/index.html` to browse the portal.

---

## Running with Docker

You can package and orchestrate the entire stack (Spring Boot Application + MySQL Database) using Docker.

### Prerequisites
- **Docker Desktop** (or Docker Engine + Docker Compose) installed.

### Setup and Start Instructions
1. Run the following command from the project root directory:
   ```bash
   docker compose up --build
   ```
   *(For older docker compose configurations, run `docker-compose up --build`)*
2. The MySQL database container will initialize, create the schema, and automatically seed the sample events, clubs, opportunities, announcements, and default users.
3. The Spring Boot application container will wait for the database health check to succeed, compile, package itself, and start.
4. Once the logs show the server is running, open your web browser at:
   ```text
   http://localhost:8080/index.html
   ```

### Custom Configuration (Environment Variables)
You can override the default parameters by setting environment variables in a `.env` file in the project root directory:
- `DB_PASSWORD`: Password for the MySQL root user (default: `RR03@nila`).
- `DB_NAME`: Database name (default: `campus_connect_db`).
- `DB_HOST_PORT`: Port exposed by the MySQL container on the host machine (default: `3306`).
- `APP_HOST_PORT`: Port exposed by the Spring Boot App container on the host machine (default: `8080`).

**Example `.env` configuration:**
```env
APP_HOST_PORT=9090
DB_HOST_PORT=3307
DB_PASSWORD=MyCustomSecurePassword123
```

