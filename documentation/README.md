# EduQuest — Gamified Learning Platform for Rural Education

**Learn, Play, Grow!**  
A complete full-stack educational web application built as a college final-year project using **Spring Boot, Spring Security (JWT + BCrypt), Spring Data JPA, MySQL 8.0, HTML5, CSS3, JavaScript, Bootstrap 5, and Chart.js**, with **English & Tamil (தமிழ்)** bilingual support.

---

## 1. Key Features

- **Modern Responsive UI**: Blue, purple, and white accessible design with skip-links, keyboard focus indicators, `<label>` bindings, ARIA attributes, low-bandwidth inline SVG illustrations, and mobile/tablet/desktop support.
- **Bilingual Support (`EN | தமிழ்`)**: Live language toggle across navigation, hero, subjects, badges, forms, buttons, and footer.
- **Secure Role-Based Authentication**: Separate access for **Students**, **Teachers**, and **Administrators** powered by Spring Security, BCrypt password hashing, and stateless JWT tokens. Includes **Forgot / Reset Password** token flow.
- **Student Dashboard**: Real MySQL-driven KPIs (enrolled subjects, completed lessons, average quiz score, XP points, level progress bar, streak, leaderboard rank), weekly activity chart, daily learning challenges, earned badges, recent activities, available lessons, upcoming quizzes, and **Continue Learning** resume button.
- **Teacher Dashboard**: Total students/subjects/lessons/quizzes, average student score, subject performance chart, recent student activities, searchable/sortable/paginated student progress reports, and full CRUD management for subjects, lessons, quizzes, and MCQ questions.
- **Admin Console**: User account listing, enable/disable/delete controls, platform overview metrics, and contact inquiry management.
- **Subject & Lesson Modules**: 6 core subjects (*Mathematics, Science, English, Computer Science, Environmental Studies, Social Science*) with 30 complete bilingual lessons, categories, difficulty filters, resource links, and completion tracking.
- **Interactive Quiz & Assessment Module**: 8 quizzes (46 MCQs across all 6 subjects) with countdown timer, automatic grading, instant detailed answer review with explanations, quiz history table, and automatic XP & badge awarding.
- **Gamification & Rewards**: Automatic XP points for lessons & quizzes, level progression (`150 pts/level`), streak tracking, 8 achievement badges (*First Lesson Completed, Learning Star, Knowledge Explorer, Quiz Champion, Perfect Score, Dedicated Scholar, Point Collector, Consistent Learner*), daily challenges, and toast reward notifications.
- **Leaderboard**: Live ranked student table with podium for Top 3, profile initials, district, grade, lessons completed, badge count, level, search, sorting, and pagination.
- **Progress Tracking**: Subject-wise completion bar chart, weekly XP line chart, and filterable lesson completion tracker.
- **Contact Form**: Validated inquiry form persisted in MySQL and viewable by Administrators.

---

## 2. Project Folder Structure

```text
EduQuest/
├── frontend/
│   ├── index.html
│   ├── login.html
│   ├── register.html
│   ├── student-dashboard.html
│   ├── teacher-dashboard.html
│   ├── admin-dashboard.html
│   ├── subjects.html
│   ├── lessons.html
│   ├── quiz.html
│   ├── rewards.html
│   ├── leaderboard.html
│   ├── progress.html
│   ├── contact.html
│   ├── css/
│   │   └── styles.css
│   ├── js/
│   │   ├── config.js
│   │   ├── i18n.js
│   │   ├── api.js
│   │   ├── ui.js
│   │   ├── home.js
│   │   ├── auth.js
│   │   ├── student-dashboard.js
│   │   ├── teacher-dashboard.js
│   │   ├── admin-dashboard.js
│   │   ├── subjects.js
│   │   ├── lessons.js
│   │   ├── quiz.js
│   │   ├── rewards.js
│   │   ├── leaderboard.js
│   │   ├── progress.js
│   │   └── contact.js
│   └── images/
│       ├── logo.svg
│       └── hero-illustration.svg
├── backend/
│   └── eduquest/
│       ├── pom.xml
│       └── src/
│           ├── main/
│           │   ├── java/com/eduquest/
│           │   │   ├── EduQuestApplication.java
│           │   │   ├── config/        (SecurityConfig, JwtService, JwtAuthenticationFilter, CustomUserDetailsService, WebConfig, DataInitializer)
│           │   │   ├── entity/        (Role, User, Student, Teacher, Subject, Lesson, Enrollment, Quiz, Question, QuizResult, Reward, StudentReward, StudentProgress, DailyChallenge, StudentDailyChallenge, ContactMessage, PasswordResetToken)
│           │   │   ├── repository/    (16 Spring Data JPA repositories)
│           │   │   ├── dto/           (AuthDtos, LearningDtos, DashboardDtos)
│           │   │   ├── service/       (AuthService, GamificationService, SubjectService, LessonService, QuizService, DashboardService, ContactService, UserManagementService)
│           │   │   ├── controller/    (Auth, Public, Subject, Lesson, Quiz, Reward, Leaderboard, Progress, Student, Teacher, Admin, Contact)
│           │   │   └── exception/     (GlobalExceptionHandler & custom exceptions)
│           │   └── resources/
│           │       └── application.properties
│           └── test/
│               ├── java/com/eduquest/ (GamificationCalculationTest, EduQuestIntegrationTest)
│               └── resources/application-test.properties
├── database/
│   └── eduquest.sql
└── documentation/
    └── README.md
```

---

## 3. MySQL Database Setup Instructions

1. Open **MySQL Workbench 8.0** (or MySQL CLI) and connect to your local MySQL 8.0 server.
2. Run the schema script located at:
   ```sql
   database/eduquest.sql
   ```
   This creates the `eduquest` database with UTF-8 (`utf8mb4`) support and all tables, primary keys, foreign keys, unique constraints, and indexes.
3. Configure your database credentials in `backend/eduquest/src/main/resources/application.properties` or via environment variables:
   - `DB_URL` (default: `jdbc:mysql://localhost:3306/eduquest?...`)
   - `DB_USERNAME` (default: `root`)
   - `DB_PASSWORD` (default: `root` — **update to match your MySQL root password**)

> **Note:** On first startup, `DataInitializer.java` automatically seeds **1 Admin, 4 Teachers, 12 Students, 6 Subjects, 30 Lessons, 8 Quizzes (46 MCQs), 8 Badges, 3 Daily Challenges, Enrollments, Progress records, Quiz results, and 2 sample Contact messages** using BCrypt-hashed passwords. It safely skips seeding if users already exist.

---

## 4. Spring Boot Backend Run Instructions

### Prerequisites
- **Java 21+** (JDK 21, 24, or 25)
- **Maven 3.9+** (or built-in Maven inside IntelliJ IDEA)
- **MySQL Server 8.0** running on port `3306`

### Option A: IntelliJ IDEA (Recommended)
1. Open IntelliJ IDEA → **File → Open** → select `EduQuest/backend/eduquest/pom.xml`.
2. Choose **Open as Project** and let Maven download dependencies.
3. Update `spring.datasource.password` in `application.properties` if your MySQL password differs from `root`.
4. Run `EduQuestApplication.java`.
5. Backend starts at **`http://localhost:8080`**.

### Option B: Command Line (Maven)
```powershell
cd EduQuest\backend\eduquest
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
mvn spring-boot:run
```

---

## 5. Frontend Run Instructions

### Option A: Served Directly by Spring Boot (Zero extra server!)
Because `WebConfig.java` maps `../../frontend` directly, once Spring Boot is running simply open:
```text
http://localhost:8080/index.html
```

### Option B: Standalone Live Server / Python HTTP Server
```powershell
cd EduQuest\frontend
python -m http.server 5500
```
Then open **`http://localhost:5500/index.html`**. `js/config.js` automatically detects port `5500` and points API calls to `http://localhost:8080/api`.

---

## 6. Demo Login Credentials (Local Development / Testing Only)

> **Security Note:** These credentials are intentionally omitted from the live login page and included **only** in this setup documentation for local demonstration.

| Role    | Email                   | Password      |
|---------|-------------------------|---------------|
| Student | `student@eduquest.demo` | `Student@123` |
| Teacher | `teacher@eduquest.demo` | `Teacher@123` |
| Admin   | `admin@eduquest.demo`   | `Admin@123`   |

Additional sample student accounts (`kavitha.r@eduquest.demo`, `aravind.k@eduquest.demo`, etc.) share `Student@123`, and additional teachers (`senthil.teacher@eduquest.demo`, etc.) share `Teacher@123`.

**Forgot Password Flow (Local Demo):** Submitting the email inside the *Forgot password?* modal logs a 12-character reset code (valid for 30 minutes) to the Spring Boot console so it can be entered in the *Reset Password* section without requiring external SMTP.

---

## 7. REST API Documentation

Base URL: `http://localhost:8080/api`  
Protected routes require header: `Authorization: Bearer <JWT_TOKEN>`

### Authentication (`/api/auth`)
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| POST | `/api/auth/register` | Public | Register a new `STUDENT` or `TEACHER` |
| POST | `/api/auth/login` | Public | Authenticate & receive JWT + user profile |
| GET | `/api/auth/me` | Authenticated | Fetch current user summary |
| PUT | `/api/auth/profile` | Authenticated | Update own profile details |
| POST | `/api/auth/forgot-password` | Public | Generate a time-limited reset token |
| POST | `/api/auth/reset-password` | Public | Reset password using valid token |
| POST | `/api/auth/logout` | Authenticated | Confirm logout |

### Public & Contact
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/public/stats` | Public | Sample platform statistics for home page |
| POST | `/api/contact` | Public | Save a contact message in MySQL |

### Subjects (`/api/subjects`)
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/subjects?q=` | Public | List/search subjects with lesson/quiz counts |
| GET | `/api/subjects/{id}` | Public | Get single subject |
| POST | `/api/subjects/{id}/enroll` | STUDENT | Enroll student in subject |
| POST | `/api/subjects` | TEACHER, ADMIN | Create subject |
| PUT | `/api/subjects/{id}` | TEACHER, ADMIN | Update subject |
| DELETE | `/api/subjects/{id}` | TEACHER, ADMIN | Soft-delete subject |

### Lessons (`/api/lessons`)
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/lessons?subjectId=&difficulty=&q=` | Authenticated | List/filter lessons with completion status |
| GET | `/api/lessons/{id}` | Authenticated | View lesson content & record `IN_PROGRESS` |
| POST | `/api/lessons/{id}/complete` | STUDENT | Mark complete, award XP, update streak & badges |
| POST | `/api/lessons` | TEACHER, ADMIN | Create lesson |
| PUT | `/api/lessons/{id}` | TEACHER, ADMIN | Update lesson |
| DELETE | `/api/lessons/{id}` | TEACHER, ADMIN | Soft-delete lesson |

### Quizzes (`/api/quizzes`)
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/quizzes?subjectId=&q=` | Authenticated | List quizzes with best score & attempt count |
| GET | `/api/quizzes/{id}` | Authenticated | Fetch quiz questions (answers hidden for students) |
| POST | `/api/quizzes/{id}/submit` | STUDENT | Auto-grade answers, save result, award XP & badges |
| GET | `/api/quizzes/history` | STUDENT | Own quiz attempt history |
| GET | `/api/quizzes/results/recent` | TEACHER, ADMIN | Recent quiz results across students |
| POST | `/api/quizzes` | TEACHER, ADMIN | Create quiz |
| PUT | `/api/quizzes/{id}` | TEACHER, ADMIN | Update quiz |
| DELETE | `/api/quizzes/{id}` | TEACHER, ADMIN | Soft-delete quiz |
| POST | `/api/quizzes/{id}/questions` | TEACHER, ADMIN | Add MCQ question |
| DELETE | `/api/quizzes/questions/{questionId}` | TEACHER, ADMIN | Delete MCQ question |

### Dashboards, Gamification & Admin
| Method | Endpoint | Access | Description |
|--------|----------|--------|-------------|
| GET | `/api/student/dashboard` | STUDENT, ADMIN | Complete student dashboard payload |
| GET | `/api/teacher/dashboard` | TEACHER, ADMIN | Teacher analytics & student progress reports |
| GET | `/api/teacher/students?q=` | TEACHER, ADMIN | Search student reports |
| GET | `/api/rewards` | Authenticated | Earned/locked badges & daily challenges |
| GET | `/api/leaderboard` | Authenticated | Ranked student leaderboard (public-safe fields only) |
| GET | `/api/progress/me` | Authenticated | Subject progress, weekly activity & lesson list |
| GET | `/api/admin/overview` | ADMIN | System metrics, users & contact messages |
| PATCH | `/api/admin/users/{id}/status?active=` | ADMIN | Enable/disable a user account |
| DELETE | `/api/admin/users/{id}` | ADMIN | Delete non-admin user |
| GET | `/api/admin/messages` | ADMIN | List contact form submissions |
| PATCH | `/api/admin/messages/{id}/status?status=` | ADMIN | Update message status (e.g., `RESOLVED`) |

---

## 8. Testing Instructions

### Automated Backend Tests (JUnit 5 + H2 In-Memory DB)
```powershell
cd EduQuest\backend\eduquest
mvn test
```
Includes:
- `GamificationCalculationTest`: Verifies XP level thresholds and progress percentages.
- `EduQuestIntegrationTest`: Verifies demo user login, new registration, BCrypt authentication, and duplicate email rejection against H2.

### Manual End-to-End Verification Checklist
1. Open `index.html` → verify hero, featured subjects, sample stats load from MySQL, and test `EN | தமிழ்` switching.
2. Register a new **Student** account → verify duplicate email is rejected and valid signup redirects to `student-dashboard.html`.
3. Open a lesson → click **Mark as Completed** → verify XP increases, badge unlocks, and dashboard updates on refresh.
4. Attempt a quiz → submit → verify instant grading, explanations, history table entry, and leaderboard rank update.
5. Sign in as **Teacher** → verify student reports table search/sort/pagination, add a lesson, create a quiz & question, edit/delete them.
6. Verify role security → confirm a student JWT receives `403 Forbidden` on `/api/teacher/**` and `/api/admin/**`.
7. Sign in as **Admin** → inspect user list, disable/enable a test account, and mark a contact message as `RESOLVED`.
8. Submit the Contact page form → confirm it persists and appears in Admin Console.

---

## 9. Deployment Instructions

1. **Database**: Provision a managed MySQL 8.0 instance (e.g., AWS RDS, Railway, Aiven) and import `database/eduquest.sql`.
2. **Environment Variables**: Set strong production values for:
   - `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
   - `JWT_SECRET` (new random 256-bit Base64 secret)
   - `EDUQUEST_CORS_ALLOWED_ORIGINS` (your deployed frontend domain)
3. **Build Backend JAR**:
   ```powershell
   mvn clean package -DskipTests
   java -jar target/eduquest-1.0.0.jar
   ```
4. **Deploy Frontend**: Upload `EduQuest/frontend/` to Netlify, Vercel, GitHub Pages, or Nginx, and update `API_BASE_URL` in `frontend/js/config.js` to your HTTPS backend URL.

---

*Note: Offline service-worker caching is intentionally not claimed or bundled; pages are kept lightweight and low-bandwidth friendly for rural networks.*
