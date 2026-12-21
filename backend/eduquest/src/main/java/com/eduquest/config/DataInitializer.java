package com.eduquest.config;

import com.eduquest.entity.*;
import com.eduquest.repository.*;
import com.eduquest.service.GamificationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final SubjectRepository subjectRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentProgressRepository progressRepository;
    private final QuizResultRepository quizResultRepository;
    private final RewardRepository rewardRepository;
    private final StudentRewardRepository studentRewardRepository;
    private final DailyChallengeRepository challengeRepository;
    private final ContactMessageRepository contactRepository;
    private final PasswordEncoder passwordEncoder;
    private final GamificationService gamificationService;

    public DataInitializer(UserRepository userRepository,
                           StudentRepository studentRepository,
                           TeacherRepository teacherRepository,
                           SubjectRepository subjectRepository,
                           LessonRepository lessonRepository,
                           QuizRepository quizRepository,
                           QuestionRepository questionRepository,
                           EnrollmentRepository enrollmentRepository,
                           StudentProgressRepository progressRepository,
                           QuizResultRepository quizResultRepository,
                           RewardRepository rewardRepository,
                           StudentRewardRepository studentRewardRepository,
                           DailyChallengeRepository challengeRepository,
                           ContactMessageRepository contactRepository,
                           PasswordEncoder passwordEncoder,
                           GamificationService gamificationService) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.subjectRepository = subjectRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
        this.quizResultRepository = quizResultRepository;
        this.rewardRepository = rewardRepository;
        this.studentRewardRepository = studentRewardRepository;
        this.challengeRepository = challengeRepository;
        this.contactRepository = contactRepository;
        this.passwordEncoder = passwordEncoder;
        this.gamificationService = gamificationService;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (userRepository.count() > 0) {
            log.info("EduQuest database already initialized. Skipping sample data seed.");
            return;
        }
        log.info("Seeding EduQuest sample demonstration data...");

        // 1. Seed Rewards / Badges
        seedRewards();

        // 2. Seed Daily Challenges
        seedDailyChallenges();

        // 3. Seed Admin Account
        User admin = createUser("EduQuest Administrator", "admin@eduquest.demo", "Admin@123", "9876500001", Role.ADMIN, "en");

        // 4. Seed 4 Teacher Accounts
        Teacher t1 = createTeacher("Dr. Rajeshwari Pillai", "teacher@eduquest.demo", "Teacher@123", "9876500101",
                "Mathematics & Computer Science", "Ph.D. Mathematics Education", "Passionate about simplifying math and coding concepts for rural students.", 12);
        Teacher t2 = createTeacher("Mr. Senthil Nathan", "senthil.teacher@eduquest.demo", "Teacher@123", "9876500102",
                "Science & Environmental Studies", "M.Sc., B.Ed.", "Helping students discover everyday science through low-cost experiments.", 9);
        Teacher t3 = createTeacher("Ms. Lakshmi Narayanan", "lakshmi.teacher@eduquest.demo", "Teacher@123", "9876500103",
                "English Language", "M.A. English, B.Ed.", "Building confident spoken and written English skills for first-generation learners.", 7);
        Teacher t4 = createTeacher("Mr. Moorthy Sundar", "moorthy.teacher@eduquest.demo", "Teacher@123", "9876500104",
                "Social Science", "M.A. History, M.Ed.", "Connecting Indian history, civics, and geography to community life.", 11);

        // 5. Seed 6 Subjects
        Subject math = subjectRepository.save(new Subject(
                "Mathematics", "கணிதம்", "MATH",
                "Build strong foundations in arithmetic, fractions, algebra, geometry, and real-life problem solving.",
                "எண்கணிதம், பின்னங்கள், இயற்கணிதம், வடிவியல் மற்றும் நடைமுறை கணக்கு தீர்வுகளில் வலுவான அடித்தளம் உருவாக்குங்கள்.",
                "bi-calculator", "blue", "Beginner", t1));

        Subject science = subjectRepository.save(new Subject(
                "Science", "அறிவியல்", "SCI",
                "Explore living systems, forces, energy, electricity, and simple experiments you can try at home.",
                "உயிரினங்கள், விசை, ஆற்றல், மின்சாரம் மற்றும் வீட்டிலேயே செய்யக்கூடிய எளிய அறிவியல் சோதனைகளை கற்றுக்கொள்ளுங்கள்.",
                "bi-atom", "purple", "Beginner", t2));

        Subject english = subjectRepository.save(new Subject(
                "English", "ஆங்கிலம்", "ENG",
                "Strengthen grammar, vocabulary, reading comprehension, and everyday spoken communication.",
                "இலக்கணம், சொற்களஞ்சியம், வாசிப்புப் புரிதல் மற்றும் அன்றாட ஆங்கில உரையாடல் திறன்களை வளர்த்துக்கொள்ளுங்கள்.",
                "bi-translate", "indigo", "Beginner", t3));

        Subject cs = subjectRepository.save(new Subject(
                "Computer Science", "கணினி அறிவியல்", "CS",
                "Learn digital literacy, computer basics, algorithms, internet safety, and beginner programming logic.",
                "கணினி அடிப்படைகள், டிஜிட்டல் அறிவு, வழிமுறைகள், இணைய பாதுகாப்பு மற்றும் தொடக்க நிரலாக்க தர்க்கம் கற்றுக்கொள்ளுங்கள்.",
                "bi-cpu", "blue", "Intermediate", t1));

        Subject evs = subjectRepository.save(new Subject(
                "Environmental Studies", "சுற்றுச்சூழல் கல்வி", "EVS",
                "Understand water conservation, soil health, sustainable farming, biodiversity, and climate action.",
                "நீர் பாதுகாப்பு, மண் வளம், நிலையான வேளாண்மை, உயிர்ப் பன்முகத்தன்மை மற்றும் காலநிலை பாதுகாப்பு பற்றி அறிந்துகொள்ளுங்கள்.",
                "bi-tree", "teal", "Beginner", t2));

        Subject social = subjectRepository.save(new Subject(
                "Social Science", "சமூக அறிவியல்", "SOC",
                "Discover Indian history, democracy, local village governance, geography, and civic responsibilities.",
                "இந்திய வரலாறு, ஜனநாயகம், உள்ளாட்சி நிர்வாகம், புவியியல் மற்றும் குடிமக்கள் பொறுப்புகள் பற்றி அறிந்துகொள்ளுங்கள்.",
                "bi-globe-asia-australia", "purple", "Intermediate", t4));

        List<Subject> allSubjects = List.of(math, science, english, cs, evs, social);

        // 6. Seed 30 Lessons (5 per subject)
        Map<Subject, List<Lesson>> lessonsBySubject = new LinkedHashMap<>();
        lessonsBySubject.put(math, seedMathLessons(math, t1.getUser()));
        lessonsBySubject.put(science, seedScienceLessons(science, t2.getUser()));
        lessonsBySubject.put(english, seedEnglishLessons(english, t3.getUser()));
        lessonsBySubject.put(cs, seedCsLessons(cs, t1.getUser()));
        lessonsBySubject.put(evs, seedEvsLessons(evs, t2.getUser()));
        lessonsBySubject.put(social, seedSocialLessons(social, t4.getUser()));

        // 7. Seed 8 Quizzes (6 subject quizzes x 6 questions + 2 bonus quizzes x 5 questions = 46 MCQs)
        List<Quiz> allQuizzes = seedQuizzesAndQuestions(math, science, english, cs, evs, social, t1.getUser());

        // 8. Seed 12 Fictional Rural Students
        List<Student> students = List.of(
                createStudent("Ananya Krishnan", "student@eduquest.demo", "Student@123", "9876511001", "Grade 8", "GHSS Melur", "Madurai District"),
                createStudent("Kavitha Raman", "kavitha.r@eduquest.demo", "Student@123", "9876511002", "Grade 9", "GHSS Tirumangalam", "Madurai District"),
                createStudent("Aravind Kumar", "aravind.k@eduquest.demo", "Student@123", "9876511003", "Grade 8", "GHSS Kovilpatti", "Thoothukudi District"),
                createStudent("Meena Sundaram", "meena.s@eduquest.demo", "Student@123", "9876511004", "Grade 10", "GHSS Dindigul Rural", "Dindigul District"),
                createStudent("Karthik Selvam", "karthik.s@eduquest.demo", "Student@123", "9876511005", "Grade 9", "GHSS Salem West", "Salem District"),
                createStudent("Divya Lakshmi", "divya.l@eduquest.demo", "Student@123", "9876511006", "Grade 8", "GHSS Thanjavur", "Thanjavur District"),
                createStudent("Surya Prakash", "surya.p@eduquest.demo", "Student@123", "9876511007", "Grade 10", "GHSS Erode Rural", "Erode District"),
                createStudent("Priyadharshini N", "priya.n@eduquest.demo", "Student@123", "9876511008", "Grade 9", "GHSS Kanchipuram", "Kanchipuram District"),
                createStudent("Vignesh Babu", "vignesh.b@eduquest.demo", "Student@123", "9876511009", "Grade 8", "GHSS Villupuram", "Villupuram District"),
                createStudent("Deepak Raj", "deepak.r@eduquest.demo", "Student@123", "9876511010", "Grade 7", "GHSS Sivaganga", "Sivaganga District"),
                createStudent("Swathi Murugan", "swathi.m@eduquest.demo", "Student@123", "9876511011", "Grade 9", "GHSS Karur", "Karur District"),
                createStudent("Harish Vel", "harish.v@eduquest.demo", "Student@123", "9876511012", "Grade 7", "GHSS Ramanathapuram", "Ramanathapuram District")
        );

        // 9. Enroll students & seed realistic progress, quiz results, badges, and leaderboard scores
        Random rnd = new Random(42);
        int[] targetCompletedLessons = {14, 22, 19, 17, 15, 13, 12, 11, 9, 8, 6, 5};
        int[] targetQuizzes = {5, 7, 6, 6, 5, 4, 4, 4, 3, 3, 2, 2};
        int[] baseStreaks = {6, 12, 9, 8, 5, 4, 7, 3, 2, 4, 3, 1};

        for (int idx = 0; idx < students.size(); idx++) {
            Student st = students.get(idx);
            for (Subject s : allSubjects) {
                enrollmentRepository.save(new Enrollment(st, s));
            }

            List<Lesson> flatLessons = new ArrayList<>();
            lessonsBySubject.values().forEach(flatLessons::addAll);

            int toComplete = Math.min(targetCompletedLessons[idx], flatLessons.size());
            int totalPts = 0;

            for (int lIdx = 0; lIdx < toComplete; lIdx++) {
                // Round-robin pick across subjects so progress bars span multiple subjects
                int pickIdx = (lIdx % 6) * 5 + (lIdx / 6);
                if (pickIdx >= flatLessons.size()) pickIdx = lIdx;
                Lesson lesson = flatLessons.get(pickIdx);

                StudentProgress sp = new StudentProgress();
                sp.setStudent(st);
                sp.setSubject(lesson.getSubject());
                sp.setLesson(lesson);
                sp.setStatus(StudentProgress.Status.COMPLETED);
                sp.setPointsEarned(lesson.getPointsReward());
                Instant when = Instant.now().minus(rnd.nextInt(7), ChronoUnit.DAYS).minus(rnd.nextInt(12), ChronoUnit.HOURS);
                sp.setStartedAt(when.minus(20, ChronoUnit.MINUTES));
                sp.setCompletedAt(when);
                sp.setUpdatedAt(when);
                progressRepository.save(sp);
                st.setLastLesson(lesson);
                totalPts += lesson.getPointsReward();
            }

            // Seed quiz attempts
            int qCount = Math.min(targetQuizzes[idx], allQuizzes.size());
            for (int qIdx = 0; qIdx < qCount; qIdx++) {
                Quiz quiz = allQuizzes.get(qIdx);
                List<Question> qList = questionRepository.findByQuizIdOrderByIdAsc(quiz.getId());
                int totalQ = qList.size();
                // Top students score higher; demo student gets a great mix including one 100% score
                int correct;
                if (idx == 0 && qIdx == 0) {
                    correct = totalQ; // Perfect score badge demo
                } else if (idx == 1 && qIdx < 2) {
                    correct = totalQ;
                } else {
                    int minCorrect = Math.max(2, totalQ - 3 + (idx < 4 ? 1 : 0));
                    correct = Math.min(totalQ, minCorrect + rnd.nextInt(Math.max(1, totalQ - minCorrect + 1)));
                }
                double pct = (correct * 100.0) / totalQ;
                boolean passed = pct >= quiz.getPassingPercentage();
                int earnedPts = correct * quiz.getPointsPerQuestion() + (passed ? 20 : 0) + (pct >= 99.99 ? 30 : 0);

                QuizResult qr = new QuizResult();
                qr.setStudent(st);
                qr.setQuiz(quiz);
                qr.setTotalQuestions(totalQ);
                qr.setCorrectAnswers(correct);
                qr.setIncorrectAnswers(totalQ - correct);
                qr.setScoreMarks(correct);
                qr.setTotalMarks(totalQ);
                qr.setPercentage(BigDecimal.valueOf(pct).setScale(2, RoundingMode.HALF_UP));
                qr.setPointsEarned(earnedPts);
                qr.setPassed(passed);
                qr.setAnswersJson("{}");
                qr.setAttemptedAt(Instant.now().minus(rnd.nextInt(6), ChronoUnit.DAYS).minus(rnd.nextInt(8), ChronoUnit.HOURS));
                quizResultRepository.save(qr);
                totalPts += earnedPts;
            }

            st.setTotalPoints(totalPts);
            st.setCurrentLevel(gamificationService.calculateLevel(totalPts));
            st.setStreakDays(baseStreaks[idx]);
            st.setLastActivityDate(LocalDate.now());
            studentRepository.save(st);

            // Evaluate & award earned badges automatically
            gamificationService.evaluateAndAwardBadges(st);
        }

        // 10. Seed sample contact messages
        contactRepository.save(new ContactMessage(
                "Murugesan K", "murugesan.parent@example.com",
                "Request for Grade 7 Tamil Worksheets",
                "Thank you for creating EduQuest. Could you add more printable revision worksheets for Grade 7 Mathematics in Tamil?"
        ));
        contactRepository.save(new ContactMessage(
                "Selvi R", "selvi.headmistress@example.com",
                "School Onboarding Inquiry",
                "We would like to onboard 45 students from our rural panchayat middle school onto EduQuest this semester."
        ));

        log.info("EduQuest seed complete! Admin={}, Teachers={}, Students={}, Subjects={}, Lessons={}, Quizzes={}, Questions={}",
                admin.getEmail(), teacherRepository.count(), studentRepository.count(),
                subjectRepository.count(), lessonRepository.count(), quizRepository.count(), questionRepository.count());
    }

    private User createUser(String fullName, String email, String rawPassword, String phone, Role role, String lang) {
        User u = new User(fullName, email, passwordEncoder.encode(rawPassword), phone, role);
        u.setPreferredLanguage(lang);
        return userRepository.save(u);
    }

    private Teacher createTeacher(String name, String email, String password, String phone,
                                  String dept, String qual, String bio, int years) {
        User u = createUser(name, email, password, phone, Role.TEACHER, "en");
        return teacherRepository.save(new Teacher(u, dept, qual, bio, years));
    }

    private Student createStudent(String name, String email, String password, String phone,
                                  String grade, String school, String village) {
        User u = createUser(name, email, password, phone, Role.STUDENT, "en");
        return studentRepository.save(new Student(u, grade, school, village));
    }

    private void seedRewards() {
        rewardRepository.saveAll(List.of(
                new Reward("FIRST_LESSON", "First Lesson Completed", "முதல் பாடம் முடித்தவர்",
                        "Complete your very first lesson on EduQuest.", "எடுக்வெஸ்டில் உங்கள் முதல் பாடத்தை முடியுங்கள்.",
                        "bi-bookmark-star-fill", "blue", 25, "LESSONS_COMPLETED", 1),
                new Reward("LEARNING_STAR", "Learning Star", "கற்றல் நட்சத்திரம்",
                        "Complete 5 or more lessons across any subjects.", "எந்த பாடத்திலும் 5 அல்லது அதற்கு மேற்பட்ட பாடங்களை முடியுங்கள்.",
                        "bi-star-fill", "purple", 40, "LESSONS_COMPLETED", 5),
                new Reward("KNOWLEDGE_EXPLORER", "Knowledge Explorer", "அறிவு ஆய்வாளர்",
                        "Complete at least one lesson in 4 different subjects.", "4 வெவ்வேறு பாடங்களில் குறைந்தது ஒரு பாடத்தை முடியுங்கள்.",
                        "bi-compass-fill", "indigo", 50, "DISTINCT_SUBJECTS", 4),
                new Reward("QUIZ_CHAMPION", "Quiz Champion", "வினாடி-வினா வெற்றியாளர்",
                        "Pass 3 or more quizzes with qualifying marks.", "3 அல்லது அதற்கு மேற்பட்ட வினாடி-வினாக்களில் தேர்ச்சி பெறுங்கள்.",
                        "bi-trophy-fill", "amber", 60, "QUIZZES_PASSED", 3),
                new Reward("PERFECT_SCORE", "Perfect Score", "முழு மதிப்பெண்",
                        "Achieve 100% score in any quiz attempt.", "ஏதேனும் ஒரு வினாடி-வினாவில் 100% மதிப்பெண் பெறுங்கள்.",
                        "bi-patch-check-fill", "emerald", 75, "PERFECT_SCORE", 1),
                new Reward("SUBJECT_MASTER", "Dedicated Scholar", "அர்ப்பணிப்புள்ள மாணவர்",
                        "Complete 12 or more lessons on your learning journey.", "உங்கள் கற்றல் பயணத்தில் 12 அல்லது அதற்கு மேற்பட்ட பாடங்களை முடியுங்கள்.",
                        "bi-mortarboard-fill", "blue", 80, "LESSONS_COMPLETED", 12),
                new Reward("POINTS_HERO", "Point Collector", "புள்ளி சேகரிப்பாளர்",
                        "Earn 500 or more total learning points.", "மொத்தம் 500 அல்லது அதற்கு மேற்பட்ட கற்றல் புள்ளிகளை பெறுங்கள்.",
                        "bi-gem", "purple", 50, "POINTS_TOTAL", 500),
                new Reward("STREAK_HERO", "Consistent Learner", "தொடர் கற்றல் வீரர்",
                        "Maintain a learning streak of 5 days or more.", "5 நாட்கள் அல்லது அதற்கு மேல் தொடர்ந்து படியுங்கள்.",
                        "bi-fire", "orange", 45, "STREAK_DAYS", 5)
        ));
    }

    private void seedDailyChallenges() {
        challengeRepository.saveAll(List.of(
                new DailyChallenge("Complete 1 Lesson Today", "இன்று 1 பாடம் முடியுங்கள்",
                        "Read any lesson carefully and mark it as completed to earn bonus points.", "COMPLETE_LESSON", 1, 30),
                new DailyChallenge("Attempt Any Quiz", "ஏதேனும் ஒரு வினாடி-வினா எழுதுங்கள்",
                        "Test your knowledge by submitting at least one interactive quiz today.", "ATTEMPT_QUIZ", 1, 25),
                new DailyChallenge("Pass a Quiz Challenge", "வினாடி-வினாவில் தேர்ச்சி பெறுங்கள்",
                        "Score at least the passing mark in any subject quiz today.", "PASS_QUIZ", 1, 40)
        ));
    }

    private Lesson makeLesson(Subject subject, User creator, int order, String title, String titleTa,
                              String desc, String category, String difficulty, int minutes, int points,
                              String resourceUrl, String content) {
        Lesson l = new Lesson();
        l.setSubject(subject);
        l.setCreatedBy(creator);
        l.setOrderIndex(order);
        l.setTitle(title);
        l.setTitleTa(titleTa);
        l.setDescription(desc);
        l.setCategory(category);
        l.setDifficultyLevel(difficulty);
        l.setEstimatedMinutes(minutes);
        l.setPointsReward(points);
        l.setResourceUrl(resourceUrl);
        l.setContent(content);
        return l;
    }

    private List<Lesson> seedMathLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Understanding Fractions & Decimals", "பின்னங்கள் மற்றும் தசமங்கள்",
                        "Learn how parts of a whole are written as fractions and converted to decimals using everyday market examples.",
                        "Arithmetic", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>What is a Fraction?</h3><p>A fraction represents equal parts of a whole. For example, if a roti is divided into 4 equal pieces and you eat 1 piece, you ate <strong>1/4</strong> of the roti.</p><h4>Parts of a Fraction</h4><ul><li><strong>Numerator:</strong> The top number showing how many parts are selected.</li><li><strong>Denominator:</strong> The bottom number showing total equal parts.</li></ul><h4>Converting to Decimals</h4><p>Divide the numerator by the denominator: <code>1/2 = 0.5</code>, <code>1/4 = 0.25</code>, <code>3/4 = 0.75</code>.</p><div class='alert alert-primary'><strong>Practice Tip:</strong> Check grain weights at the local shop — 500 g is 1/2 kg or 0.5 kg!</div>"),
                makeLesson(s, u, 2, "Percentages in Daily Life", "அன்றாட வாழ்வில் சதவீதம்",
                        "Calculate discounts, exam scores, savings interest, and harvest yields easily using percentages.",
                        "Arithmetic", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Percent Means 'Per Hundred'</h3><p>A percentage expresses a fraction out of 100 using the <strong>%</strong> symbol.</p><h4>Formula</h4><p><code>Percentage = (Part ÷ Whole) × 100</code></p><h4>Real-Life Example</h4><p>If a student scores 42 out of 50 in Mathematics: <code>(42 ÷ 50) × 100 = 84%</code>.</p><h4>Discount Calculation</h4><p>A notebook costs ₹60 with a 10% discount. Discount = <code>₹6</code>. Final price = <code>₹54</code>.</p>"),
                makeLesson(s, u, 3, "Introduction to Simple Algebra", "எளிய இயற்கணிதம் அறிமுகம்",
                        "Use variables like x and y to turn word problems into simple solvable equations.",
                        "Algebra", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>What is a Variable?</h3><p>A variable (like <code>x</code>) is a symbol representing an unknown number.</p><h4>Solving Linear Equations</h4><p>Keep both sides balanced like a weighing scale:</p><ol><li>Equation: <code>x + 7 = 15</code></li><li>Subtract 7 from both sides: <code>x = 15 − 7</code></li><li>Answer: <code>x = 8</code></li></ol><p><strong>Check:</strong> Substitute 8 back: <code>8 + 7 = 15</code> ✓</p>"),
                makeLesson(s, u, 4, "Area and Perimeter of Shapes", "வடிவங்களின் பரப்பளவு மற்றும் சுற்றளவு",
                        "Measure land plots, classrooms, and garden fences using perimeter and area formulas.",
                        "Geometry", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Perimeter vs Area</h3><ul><li><strong>Perimeter</strong> is the distance around the boundary of a shape.</li><li><strong>Area</strong> is the flat space inside the shape.</li></ul><h4>Key Formulas</h4><ul><li>Square: Perimeter = <code>4s</code>, Area = <code>s²</code></li><li>Rectangle: Perimeter = <code>2(l + w)</code>, Area = <code>l × w</code></li><li>Triangle: Area = <code>½ × base × height</code></li></ul><p>Example: A rectangular kitchen garden 10 m long and 6 m wide needs <strong>32 m</strong> of fencing and covers <strong>60 m²</strong>.</p>"),
                makeLesson(s, u, 5, "Ratios and Proportions", "விகிதம் மற்றும் விகிதாசாரம்",
                        "Compare quantities fairly for recipes, mixing fertilizers, map scales, and sharing costs.",
                        "Applied Math", "Intermediate", 15, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Understanding Ratios</h3><p>A ratio compares two quantities of the same unit. If there are 12 girls and 18 boys in a class, the ratio is <code>12:18</code>, which simplifies to <strong>2:3</strong>.</p><h4>Proportion</h4><p>Two equal ratios form a proportion: <code>a:b = c:d</code>. Use cross multiplication to solve missing values in real-world problems.</p>")
        ));
    }

    private List<Lesson> seedScienceLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Photosynthesis & Plant Nutrition", "ஒளிச்சேர்க்கை மற்றும் தாவர ஊட்டச்சத்து",
                        "Discover how green plants use sunlight, water, and carbon dioxide to prepare food and release oxygen.",
                        "Biology", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>How Plants Make Food</h3><p>Green leaves contain <strong>chlorophyll</strong>, which traps sunlight energy.</p><p><strong>Equation:</strong> Carbon Dioxide + Water + Sunlight → Glucose + Oxygen</p><h4>Why It Matters for Rural Life</h4><p>Healthy crops require good sunlight, proper spacing, clean water, and fertile soil containing nitrogen, phosphorus, and potassium.</p>"),
                makeLesson(s, u, 2, "States of Matter & Water Cycle", "பொருளின் நிலைகள் மற்றும் நீர் சுழற்சி",
                        "Understand solids, liquids, gases, evaporation, condensation, and rainfall formation.",
                        "Chemistry", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Three States of Matter</h3><ul><li><strong>Solid:</strong> Fixed shape and volume (ice, stone).</li><li><strong>Liquid:</strong> Fixed volume, takes container shape (water, milk).</li><li><strong>Gas:</strong> Expands to fill space (steam, air).</li></ul><h4>Water Cycle Steps</h4><p>Evaporation → Condensation → Precipitation (Rain) → Collection in ponds, rivers, and groundwater.</p>"),
                makeLesson(s, u, 3, "Force, Motion, and Simple Machines", "விசை, இயக்கம் மற்றும் எளிய இயந்திரங்கள்",
                        "Learn how levers, pulleys, and inclined planes reduce effort in farming and daily chores.",
                        "Physics", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>What is a Force?</h3><p>A force is a push or pull that can start, stop, or change the direction of an object.</p><h4>Simple Machines</h4><ul><li><strong>Lever:</strong> Crowbar or seesaw</li><li><strong>Pulley:</strong> Drawing water from a well</li><li><strong>Wheel & Axle:</strong> Bullock cart or bicycle</li><li><strong>Inclined Plane:</strong> Ramp to move heavy sacks</li></ul>"),
                makeLesson(s, u, 4, "Electricity & Safe Circuits", "மின்சாரம் மற்றும் பாதுகாப்பான மின்சுற்றுகள்",
                        "Understand current, voltage, conductors, insulators, and safe electricity habits at home.",
                        "Physics", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Closed vs Open Circuits</h3><p>Electric current flows only through a complete (closed) path made of conductors like copper wire.</p><h4>Conductors vs Insulators</h4><p><strong>Conductors:</strong> Copper, iron, water with salts. <strong>Insulators:</strong> Rubber, dry wood, plastic.</p><div class='alert alert-warning'><strong>Safety Rule:</strong> Never touch switches or plugs with wet hands!</div>"),
                makeLesson(s, u, 5, "Nutrition & Balanced Diet", "ஊட்டச்சத்து மற்றும் சமச்சீர் உணவு",
                        "Explore carbohydrates, proteins, vitamins, minerals, and affordable local nutritious foods.",
                        "Health Science", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Building a Balanced Plate</h3><ul><li><strong>Energy Foods:</strong> Ragi, rice, millets, sweet potato</li><li><strong>Body-Building Foods:</strong> Pulses (dal), eggs, milk, groundnuts</li><li><strong>Protective Foods:</strong> Greens (keerai), drumstick leaves, seasonal fruits</li></ul><p>Drinking clean boiled water and washing hands before meals prevents common illnesses.</p>")
        ));
    }

    private List<Lesson> seedEnglishLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Parts of Speech Made Simple", "சொல்லிலக்கண வகைகள்",
                        "Identify nouns, pronouns, verbs, adjectives, and adverbs easily with everyday sentences.",
                        "Grammar", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Core Building Blocks</h3><ul><li><strong>Noun:</strong> Name of a person, place, or thing (<em>farmer, village, book</em>).</li><li><strong>Verb:</strong> Action word (<em>read, plant, write</em>).</li><li><strong>Adjective:</strong> Describes a noun (<em>green field, bright sun</em>).</li><li><strong>Adverb:</strong> Describes a verb (<em>reads carefully, walks quickly</em>).</li></ul>"),
                makeLesson(s, u, 2, "Present, Past, and Future Tenses", "காலங்கள் – நிகழ்காலம், இறந்தகாலம், எதிர்காலம்",
                        "Express time accurately when speaking and writing in English.",
                        "Grammar", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Three Simple Tenses</h3><ul><li><strong>Simple Present:</strong> I <em>study</em> every morning.</li><li><strong>Simple Past:</strong> I <em>studied</em> Science yesterday.</li><li><strong>Simple Future:</strong> I <em>will study</em> English tomorrow.</li></ul><p>Practice writing 3 sentences about your day using all three tenses!</p>"),
                makeLesson(s, u, 3, "Everyday Spoken English Conversations", "அன்றாட ஆங்கில உரையாடல்",
                        "Gain confidence greeting teachers, asking directions, and speaking politely in public.",
                        "Communication", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Useful Polite Phrases</h3><ul><li>“Good morning, Teacher. May I come in?”</li><li>“Could you please explain that again?”</li><li>“Thank you for helping me understand this lesson.”</li><li>“Excuse me, where is the nearest library?”</li></ul>"),
                makeLesson(s, u, 4, "Reading Comprehension Strategies", "வாசிப்புப் புரிதல் உத்திகள்",
                        "Find the main idea, supporting facts, and new vocabulary meanings in short passages.",
                        "Reading", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>The 3-Step Reading Method</h3><ol><li><strong>Preview:</strong> Read the title and first sentence.</li><li><strong>Underline:</strong> Mark key names, dates, and unfamiliar words.</li><li><strong>Summarize:</strong> Explain the paragraph in one simple sentence of your own.</li></ol>"),
                makeLesson(s, u, 5, "Writing Formal Letters & Applications", "அலுவலகக் கடிதம் எழுதுதல்",
                        "Learn the clean format for school leave letters, scholarship requests, and feedback letters.",
                        "Writing", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Letter Structure</h3><ol><li>Sender Address & Date</li><li>Receiver Address (e.g., The Headmaster)</li><li>Subject Line (short & clear)</li><li>Polite Greeting & Body Paragraph</li><li>Closing (<em>Yours sincerely</em>) and Signature</li></ol>")
        ));
    }

    private List<Lesson> seedCsLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Computer Hardware & Software Basics", "கணினி வன்பொருள் மற்றும் மென்பொருள்",
                        "Recognize input devices, output devices, CPU, memory, and operating systems.",
                        "Digital Literacy", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Two Parts of a Computer</h3><ul><li><strong>Hardware:</strong> Physical parts you can touch — Monitor, Keyboard, Mouse, Printer, CPU.</li><li><strong>Software:</strong> Programs that tell hardware what to do — Windows, Linux, Browsers, Word Processors.</li></ul><p>Remember: <strong>Input → Process (CPU) → Output</strong>.</p>"),
                makeLesson(s, u, 2, "Introduction to Algorithms & Flowcharts", "வழிமுறைகள் மற்றும் பாய்வுப்படங்கள்",
                        "Break real problems into clear step-by-step instructions before writing code.",
                        "Logic", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>What is an Algorithm?</h3><p>An algorithm is a finite, step-by-step set of instructions to solve a problem.</p><h4>Example: Making Tea</h4><ol><li>Start</li><li>Boil water</li><li>Add tea powder and milk</li><li>Add sugar and strain</li><li>Stop</li></ol><p>Flowcharts use <strong>Ovals</strong> (Start/End), <strong>Rectangles</strong> (Steps), and <strong>Diamonds</strong> (Decisions).</p>"),
                makeLesson(s, u, 3, "Internet Safety & Cyber Hygiene", "இணைய பாதுகாப்பு",
                        "Protect passwords, spot phishing scams, and behave responsibly online.",
                        "Safety", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Stay Safe Online</h3><ul><li>Use strong passwords with uppercase, lowercase, numbers, and symbols.</li><li>Never share OTPs or passwords over phone or chat.</li><li>Avoid clicking unknown links promising free prizes.</li><li>Always log out from shared school or browsing-center computers.</li></ul>"),
                makeLesson(s, u, 4, "Binary Numbers & How Computers Think", "இரும எண்கள் (Binary)",
                        "Understand why computers store text, images, and sounds using only 0s and 1s.",
                        "Fundamentals", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Base-2 Number System</h3><p>Humans count in base-10 (0–9). Computers use base-2 (0 and 1, called <strong>bits</strong>).</p><ul><li><code>0</code> = 0</li><li><code>1</code> = 1</li><li><code>10</code> = 2</li><li><code>101</code> = 5</li><li><code>1010</code> = 10</li></ul><p>8 bits make <strong>1 Byte</strong>.</p>"),
                makeLesson(s, u, 5, "Variables, Loops & Conditions in Coding", "நிரலாக்கத்தில் மாறிகள் மற்றும் மடக்குகள்",
                        "Learn the three essential concepts behind every modern programming language.",
                        "Programming", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Three Pillars of Code</h3><ul><li><strong>Variables:</strong> Named boxes storing data (e.g., <code>score = 50</code>).</li><li><strong>Conditions (if/else):</strong> Make decisions (if score ≥ 60, print Pass).</li><li><strong>Loops (for/while):</strong> Repeat tasks automatically without rewriting code.</li></ul>")
        ));
    }

    private List<Lesson> seedEvsLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Rainwater Harvesting Methods", "மழைநீர் சேகரிப்பு முறைகள்",
                        "Learn practical rooftop and farm-bund techniques to recharge groundwater.",
                        "Conservation", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Saving Every Drop</h3><p>Rainwater harvesting collects rainwater from roofs into underground recharge pits or tanks.</p><h4>Benefits</h4><ul><li>Raises local well and borewell water levels</li><li>Reduces water scarcity during summer</li><li>Improves drinking water quality over time</li></ul>"),
                makeLesson(s, u, 2, "Soil Health & Organic Composting", "மண் வளம் மற்றும் இயற்கை உரம்",
                        "Turn dry leaves and kitchen waste into rich organic compost for healthy crops.",
                        "Agriculture", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Why Healthy Soil Matters</h3><p>Rich soil contains microbes, earthworms, moisture, and organic humus. Composting reduces chemical fertilizer dependency and protects groundwater.</p>"),
                makeLesson(s, u, 3, "Waste Segregation (Reduce, Reuse, Recycle)", "கழிவு பிரிப்பு மற்றும் மறுசுழற்சி",
                        "Separate biodegradable, recyclable, and hazardous waste at home and school.",
                        "Sustainability", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Two-Bin System</h3><ul><li><strong>Green Bin (Wet/Organic):</strong> Food scraps, leaves, vegetable peels → Compost.</li><li><strong>Blue Bin (Dry/Recyclable):</strong> Paper, metal, clean plastic, glass → Recycling.</li></ul>"),
                makeLesson(s, u, 4, "Renewable Energy in Rural India", "புதுப்பிக்கத்தக்க ஆற்றல்",
                        "Explore solar pumps, biogas plants, and wind power driving clean village growth.",
                        "Energy", "Intermediate", 15, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Clean Energy Options</h3><ul><li><strong>Solar Energy:</strong> Rooftop panels and solar irrigation pumps.</li><li><strong>Wind Energy:</strong> Electricity generation in windy plains.</li><li><strong>Biogas:</strong> Clean cooking gas produced from cattle dung.</li></ul>"),
                makeLesson(s, u, 5, "Biodiversity & Protecting Local Trees", "உயிர்ப் பன்முகத்தன்மை மற்றும் மரங்கள் பாதுகாப்பு",
                        "Understand food webs, pollinators like bees, and why native trees cool our villages.",
                        "Ecology", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Why Native Trees Matter</h3><p>Trees like Neem, Banyan, Tamarind, and Pongam provide shade, prevent soil erosion, support birds and pollinators, and absorb carbon dioxide.</p>")
        ));
    }

    private List<Lesson> seedSocialLessons(Subject s, User u) {
        return lessonRepository.saveAll(List.of(
                makeLesson(s, u, 1, "Local Self-Government & Gram Sabha", "உள்ளாட்சி நிர்வாகம் மற்றும் கிராம சபை",
                        "Understand how villages plan roads, water supply, sanitation, and schools democratically.",
                        "Civics", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Panchayati Raj System</h3><p>The Gram Sabha includes every registered adult voter in a village. It meets regularly to approve local development works and ensure transparency.</p>"),
                makeLesson(s, u, 2, "Fundamental Rights & Duties of Citizens", "அடிப்படை உரிமைகள் மற்றும் கடமைகள்",
                        "Learn the rights guaranteed by the Indian Constitution and every citizen's duties.",
                        "Civics", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Core Rights</h3><ul><li>Right to Equality</li><li>Right to Freedom</li><li>Right to Education (ages 6–14)</li><li>Right against Exploitation</li></ul><p>Key duties include respecting public property, protecting the environment, and promoting harmony.</p>"),
                makeLesson(s, u, 3, "Major Rivers & Geography of India", "இந்திய ஆறுகள் மற்றும் புவியியல்",
                        "Map Himalayan and Peninsular rivers and understand their role in agriculture.",
                        "Geography", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Two River Systems</h3><ul><li><strong>Himalayan Rivers:</strong> Ganga, Yamuna, Brahmaputra (perennial).</li><li><strong>Peninsular Rivers:</strong> Kaveri, Godavari, Krishna, Vaigai (mostly rain-fed).</li></ul>"),
                makeLesson(s, u, 4, "Indian Freedom Movement Highlights", "இந்திய சுதந்திரப் போராட்டம்",
                        "Key milestones from 1857 to 1947 and leaders who shaped an independent India.",
                        "History", "Intermediate", 20, 30, "https://ncert.nic.in/textbook.php",
                        "<h3>Key Turning Points</h3><ol><li>1857 — First War of Independence</li><li>1930 — Dandi Salt March</li><li>1942 — Quit India Movement</li><li>15 August 1947 — Independence Day</li></ol>"),
                makeLesson(s, u, 5, "Smart Saving & Basic Economics", "சேமிப்பு மற்றும் அடிப்படை பொருளாதாரம்",
                        "Learn the difference between needs and wants, household budgets, and bank savings.",
                        "Economics", "Beginner", 15, 25, "https://ncert.nic.in/textbook.php",
                        "<h3>Needs vs Wants</h3><p><strong>Needs</strong> are essentials like food, clean water, healthcare, and education. <strong>Wants</strong> are extra comforts. Saving a small fixed amount every month builds family security.</p>")
        ));
    }

    private List<Quiz> seedQuizzesAndQuestions(Subject math, Subject sci, Subject eng, Subject cs, Subject evs, Subject soc, User u) {
        List<Quiz> quizzes = new ArrayList<>();

        Quiz qMath = createQuiz(math, u, "Mathematics Essentials Quiz", "கணிதம் அடிப்படை வினாடி-வினா",
                "Test your skills in fractions, percentages, simple algebra, and geometry.", "Beginner", 12, 60, 15, 3);
        questionRepository.saveAll(List.of(
                new Question(qMath, "What is the decimal value of 3/4?", "0.25", "0.50", "0.75", "0.80", "C", "3 divided by 4 equals 0.75.", 1),
                new Question(qMath, "A student scores 40 out of 50. What is the percentage?", "75%", "80%", "85%", "90%", "B", "(40 ÷ 50) × 100 = 80%.", 1),
                new Question(qMath, "Solve for x: x + 9 = 17", "6", "7", "8", "9", "C", "Subtract 9 from both sides: x = 17 - 9 = 8.", 1),
                new Question(qMath, "What is the area of a rectangle with length 8 m and width 5 m?", "13 m²", "26 m²", "40 m²", "45 m²", "C", "Area = length × width = 8 × 5 = 40 m².", 1),
                new Question(qMath, "Simplify the ratio 12 : 18 to its lowest form.", "2 : 3", "3 : 4", "4 : 6", "6 : 9", "A", "Divide both numbers by their GCD (6): 2 : 3.", 1),
                new Question(qMath, "What is the perimeter of a square with side 7 cm?", "14 cm", "21 cm", "28 cm", "49 cm", "C", "Perimeter = 4 × side = 4 × 7 = 28 cm.", 1)
        ));
        quizzes.add(qMath);

        Quiz qSci = createQuiz(sci, u, "Everyday Science Challenge", "அன்றாட அறிவியல் சவால்",
                "Assess your understanding of plants, matter, energy, electricity, and nutrition.", "Beginner", 12, 60, 15, 4);
        questionRepository.saveAll(List.of(
                new Question(qSci, "Which pigment enables green plants to absorb sunlight?", "Hemoglobin", "Chlorophyll", "Melanin", "Keratin", "B", "Chlorophyll captures sunlight energy for photosynthesis.", 1),
                new Question(qSci, "Which gas do plants release during photosynthesis?", "Carbon dioxide", "Nitrogen", "Oxygen", "Hydrogen", "C", "Plants take in CO₂ and release Oxygen.", 1),
                new Question(qSci, "Drawing water from a well uses which simple machine?", "Wedge", "Pulley", "Screw", "Inclined plane", "B", "A pulley changes the direction of force to lift buckets easily.", 1),
                new Question(qSci, "Which of these is a good conductor of electricity?", "Rubber", "Dry wood", "Copper wire", "Plastic", "C", "Metals like copper allow electric current to flow easily.", 1),
                new Question(qSci, "Which nutrient is mainly responsible for body building and growth?", "Proteins", "Fats", "Water", "Fiber", "A", "Proteins (found in pulses, milk, eggs) build and repair tissues.", 1),
                new Question(qSci, "The change of water vapour into liquid water droplets is called:", "Evaporation", "Melting", "Condensation", "Boiling", "C", "Condensation cools gas into liquid drops, forming clouds.", 1)
        ));
        quizzes.add(qSci);

        Quiz qEng = createQuiz(eng, u, "English Grammar & Usage Quiz", "ஆங்கில இலக்கணம் வினாடி-வினா",
                "Check your grammar, tenses, vocabulary, and formal communication skills.", "Beginner", 12, 60, 15, 5);
        questionRepository.saveAll(List.of(
                new Question(qEng, "Identify the adjective in: 'The green field looked peaceful.'", "field", "looked", "green", "The", "C", "'Green' describes the noun 'field'.", 1),
                new Question(qEng, "Choose the correct simple past form: 'She ___ to school yesterday.'", "go", "goes", "went", "going", "C", "'Went' is the past tense of 'go'.", 1),
                new Question(qEng, "Which sentence is in the future tense?", "I read a book.", "I will visit Madurai tomorrow.", "I wrote a letter.", "I am playing.", "B", "'Will visit' indicates a future action.", 1),
                new Question(qEng, "Choose the most polite way to ask a teacher to repeat a point.", "Say it again!", "Could you please explain that again?", "I didn't hear you.", "Repeat fast.", "B", "Using 'Could you please...' is polite and formal.", 1),
                new Question(qEng, "Which word is an adverb?", "Quickly", "River", "Blue", "Farmer", "A", "'Quickly' modifies a verb and describes how an action happens.", 1),
                new Question(qEng, "Which is an appropriate closing for a formal letter to a Headmaster?", "See you soon,", "Yours sincerely,", "Bye friend,", "Cheers,", "B", "'Yours sincerely,' is standard for formal letters.", 1)
        ));
        quizzes.add(qEng);

        Quiz qCs = createQuiz(cs, u, "Computer Science & Digital Quiz", "கணினி அறிவியல் வினாடி-வினா",
                "Test your knowledge of hardware, algorithms, binary numbers, and online safety.", "Intermediate", 15, 60, 15, 6);
        questionRepository.saveAll(List.of(
                new Question(qCs, "Which of the following is an input device?", "Monitor", "Printer", "Keyboard", "Speaker", "C", "A keyboard sends data into the computer.", 1),
                new Question(qCs, "What is the decimal equivalent of binary number 101?", "3", "4", "5", "6", "C", "(1×4) + (0×2) + (1×1) = 5.", 1),
                new Question(qCs, "How many bits make 1 Byte?", "4", "8", "16", "32", "B", "1 Byte consists of exactly 8 bits.", 1),
                new Question(qCs, "In a flowchart, which shape represents a decision (Yes/No)?", "Oval", "Rectangle", "Diamond", "Arrow", "C", "A diamond shape checks conditions and branches paths.", 1),
                new Question(qCs, "Which is a SAFE online practice?", "Sharing OTPs with callers", "Using a strong unique password", "Clicking unknown prize links", "Leaving accounts logged in on shared PCs", "B", "Strong unique passwords help protect your accounts.", 1),
                new Question(qCs, "Which programming concept repeats an action multiple times?", "Variable", "Loop", "Comment", "File", "B", "Loops (for/while) automate repeated steps.", 1)
        ));
        quizzes.add(qCs);

        Quiz qEvs = createQuiz(evs, u, "Environment & Sustainability Quiz", "சுற்றுச்சூழல் வினாடி-வினா",
                "Explore water saving, soil health, waste sorting, and renewable energy.", "Beginner", 12, 60, 15, 7);
        questionRepository.saveAll(List.of(
                new Question(qEvs, "Which waste goes into the GREEN bin?", "Plastic bottle", "Vegetable peels", "Broken glass", "Aluminum can", "B", "Biodegradable organic waste belongs in the green bin.", 1),
                new Question(qEvs, "Which practice directly helps recharge underground water?", "Burning plastic", "Rainwater harvesting", "Excess chemical spray", "Cutting trees", "B", "Harvesting rainwater directs water into the ground.", 1),
                new Question(qEvs, "Which of these is a renewable energy source?", "Coal", "Petrol", "Solar energy", "Diesel", "C", "Solar power is naturally replenished by sunlight.", 1),
                new Question(qEvs, "Which organism naturally enriches soil fertility?", "Earthworm", "Termite only", "Plastic bag", "Synthetic dye", "A", "Earthworms aerate soil and create nutrient-rich castings.", 1),
                new Question(qEvs, "Which gas is absorbed by trees from the atmosphere?", "Oxygen", "Carbon dioxide", "Argon", "Neon", "B", "Trees absorb CO₂ during photosynthesis.", 1),
                new Question(qEvs, "Biogas used in rural homes is mainly produced from:", "Glass waste", "Cattle dung & organic waste", "Metal scraps", "Stones", "B", "Anaerobic digestion of organic waste generates biogas.", 1)
        ));
        quizzes.add(qEvs);

        Quiz qSoc = createQuiz(soc, u, "Social Science & Civics Quiz", "சமூக அறிவியல் வினாடி-வினா",
                "Review Gram Sabha, fundamental rights, Indian rivers, and freedom history.", "Intermediate", 12, 60, 15, 8);
        questionRepository.saveAll(List.of(
                new Question(qSoc, "Who are the members of a village Gram Sabha?", "Only teachers", "All registered adult voters of the village", "Only students", "District officers only", "B", "Every registered voter in the village belongs to the Gram Sabha.", 1),
                new Question(qSoc, "Which river flows through Tamil Nadu and is known for delta farming?", "Ganga", "Kaveri", "Yamuna", "Brahmaputra", "B", "The Kaveri delta is called the rice bowl of Tamil Nadu.", 1),
                new Question(qSoc, "In which year did India gain independence?", "1942", "1945", "1947", "1950", "C", "India became independent on 15 August 1947.", 1),
                new Question(qSoc, "The Right to Free and Compulsory Education covers children aged:", "3–6 years", "6–14 years", "15–18 years", "18–21 years", "B", "RTE applies to children aged 6 to 14 years.", 1),
                new Question(qSoc, "Which of these is an example of a NEED rather than a WANT?", "Video game", "Clean drinking water", "Designer shoes", "Cinema ticket", "B", "Clean drinking water is essential for survival.", 1),
                new Question(qSoc, "The Dandi Salt March took place in which year?", "1919", "1930", "1942", "1947", "B", "Mahatma Gandhi led the Salt March in 1930.", 1)
        ));
        quizzes.add(qSoc);

        // 2 Bonus Practice Quizzes (5 questions each)
        Quiz qMathBonus = createQuiz(math, u, "Math Speed Practice Set", "கணிதம் வேகப் பயிற்சி",
                "Quick 5-question practice round to boost your math points and streak!", "Intermediate", 10, 60, 15, 9);
        questionRepository.saveAll(List.of(
                new Question(qMathBonus, "What is 15% of 200?", "20", "25", "30", "35", "C", "15% of 200 = (15/100) × 200 = 30.", 1),
                new Question(qMathBonus, "Which number is prime?", "9", "15", "17", "21", "C", "17 has only two factors: 1 and 17.", 1),
                new Question(qMathBonus, "What is the value of 6² − 4?", "8", "32", "36", "40", "B", "36 − 4 = 32.", 1),
                new Question(qMathBonus, "If 3 notebooks cost ₹45, how much do 5 notebooks cost?", "₹60", "₹70", "₹75", "₹90", "C", "Each notebook costs ₹15, so 5 cost ₹75.", 1),
                new Question(qMathBonus, "Sum of interior angles of a triangle is:", "90°", "180°", "270°", "360°", "B", "A triangle's angles always add up to 180°.", 1)
        ));
        quizzes.add(qMathBonus);

        Quiz qCsBonus = createQuiz(cs, u, "Coding Logic Mini Quiz", "நிரலாக்க தர்க்கம் வினாடி-வினா",
                "Check your understanding of basic logic, conditions, and binary concepts.", "Intermediate", 10, 60, 15, 10);
        questionRepository.saveAll(List.of(
                new Question(qCsBonus, "What does CPU stand for?", "Central Processing Unit", "Computer Personal Unit", "Core Power Unit", "Central Print Utility", "A", "CPU executes program instructions.", 1),
                new Question(qCsBonus, "Which symbol is used to test equality in most programming languages?", "=", "==", "+=", "->", "B", "'==' compares two values for equality.", 1),
                new Question(qCsBonus, "What is the binary number for decimal 2?", "01", "10", "11", "100", "B", "In base-2, 10 equals 2.", 1),
                new Question(qCsBonus, "An algorithm must always have:", "Infinite steps", "Clear finite steps", "Only pictures", "No output", "B", "Good algorithms terminate with a clear result.", 1),
                new Question(qCsBonus, "Which device prints hard copies on paper?", "Scanner", "Keyboard", "Printer", "Webcam", "C", "A printer outputs digital documents onto paper.", 1)
        ));
        quizzes.add(qCsBonus);

        return quizzes;
    }

    private Quiz createQuiz(Subject s, User u, String title, String titleTa, String desc,
                            String difficulty, int minutes, int passPct, int pointsPerQ, int dueInDays) {
        Quiz q = new Quiz();
        q.setSubject(s);
        q.setCreatedBy(u);
        q.setTitle(title);
        q.setTitleTa(titleTa);
        q.setDescription(desc);
        q.setDifficultyLevel(difficulty);
        q.setTimeLimitMinutes(minutes);
        q.setPassingPercentage(passPct);
        q.setPointsPerQuestion(pointsPerQ);
        q.setDueDate(LocalDate.now().plusDays(dueInDays));
        return quizRepository.save(q);
    }
}
