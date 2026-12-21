package com.eduquest.service;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.*;
import com.eduquest.exception.BadRequestException;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.*;

@Service
@Transactional(readOnly = true)
public class QuizService {

    private final QuizRepository quizRepository;
    private final QuestionRepository questionRepository;
    private final QuizResultRepository quizResultRepository;
    private final SubjectRepository subjectRepository;
    private final StudentRepository studentRepository;
    private final GamificationService gamificationService;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QuizService(QuizRepository quizRepository,
                       QuestionRepository questionRepository,
                       QuizResultRepository quizResultRepository,
                       SubjectRepository subjectRepository,
                       StudentRepository studentRepository,
                       GamificationService gamificationService) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.quizResultRepository = quizResultRepository;
        this.subjectRepository = subjectRepository;
        this.studentRepository = studentRepository;
        this.gamificationService = gamificationService;
    }

    public List<LearningDtos.QuizResponse> getQuizzes(Long subjectId, String query, Long studentId) {
        List<Quiz> quizzes = quizRepository.searchQuizzes(subjectId, query);
        return quizzes.stream().map(q -> toResponse(q, false, false, studentId)).toList();
    }

    public LearningDtos.QuizResponse getQuizById(Long quizId, boolean includeCorrectAnswers, Long studentId) {
        Quiz quiz = quizRepository.findById(quizId)
                .filter(Quiz::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        return toResponse(quiz, true, includeCorrectAnswers, studentId);
    }

    @Transactional
    public LearningDtos.QuizResultResponse submitQuiz(Long quizId, Student detachedStudent, Map<Long, String> answers) {
        Quiz quiz = quizRepository.findById(quizId)
                .filter(Quiz::isActive)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        Student student = studentRepository.findById(detachedStudent.getId()).orElse(detachedStudent);
        List<Question> questions = questionRepository.findByQuizIdOrderByIdAsc(quizId);
        if (questions.isEmpty()) {
            throw new BadRequestException("This quiz does not have any questions yet.");
        }

        int correctCount = 0;
        int scoreMarks = 0;
        int totalMarks = 0;
        List<LearningDtos.QuestionResultDetail> details = new ArrayList<>();

        for (Question q : questions) {
            totalMarks += q.getMarks();
            String selected = answers.getOrDefault(q.getId(), "").trim().toUpperCase();
            boolean isCorrect = !selected.isEmpty() && selected.equalsIgnoreCase(q.getCorrectOption());
            if (isCorrect) {
                correctCount++;
                scoreMarks += q.getMarks();
            }

            LearningDtos.QuestionResultDetail d = new LearningDtos.QuestionResultDetail();
            d.questionId = q.getId();
            d.questionText = q.getQuestionText();
            d.selectedOption = selected.isEmpty() ? null : selected;
            d.correctOption = q.getCorrectOption();
            d.correct = isCorrect;
            d.explanation = q.getExplanation();
            d.marksAwarded = isCorrect ? q.getMarks() : 0;
            details.add(d);
        }

        int incorrectCount = questions.size() - correctCount;
        double percentage = totalMarks > 0 ? (scoreMarks * 100.0) / totalMarks : 0.0;
        BigDecimal pctDecimal = BigDecimal.valueOf(percentage).setScale(2, RoundingMode.HALF_UP);
        boolean passed = percentage >= quiz.getPassingPercentage();

        int pointsEarned = correctCount * quiz.getPointsPerQuestion();
        if (passed) pointsEarned += 20; // Pass bonus
        if (percentage >= 99.99) pointsEarned += 30; // Perfect score bonus

        QuizResult result = new QuizResult();
        result.setStudent(student);
        result.setQuiz(quiz);
        result.setTotalQuestions(questions.size());
        result.setCorrectAnswers(correctCount);
        result.setIncorrectAnswers(incorrectCount);
        result.setScoreMarks(scoreMarks);
        result.setTotalMarks(totalMarks);
        result.setPercentage(pctDecimal);
        result.setPointsEarned(pointsEarned);
        result.setPassed(passed);
        result.setAttemptedAt(Instant.now());
        try {
            result.setAnswersJson(objectMapper.writeValueAsString(answers));
        } catch (JsonProcessingException ignored) {
            result.setAnswersJson("{}");
        }
        result = quizResultRepository.save(result);

        gamificationService.addPointsAndTouchStreak(student, pointsEarned);
        if (passed) {
            gamificationService.checkDailyChallengeProgress(student, "PASS_QUIZ");
        }
        gamificationService.checkDailyChallengeProgress(student, "ATTEMPT_QUIZ");
        List<LearningDtos.RewardNotification> newBadges = gamificationService.evaluateAndAwardBadges(student);

        LearningDtos.QuizResultResponse resp = new LearningDtos.QuizResultResponse();
        resp.id = result.getId();
        resp.quizId = quiz.getId();
        resp.quizTitle = quiz.getTitle();
        resp.subjectName = quiz.getSubject().getName();
        resp.studentName = student.getUser().getFullName();
        resp.totalQuestions = questions.size();
        resp.correctAnswers = correctCount;
        resp.incorrectAnswers = incorrectCount;
        resp.scoreMarks = scoreMarks;
        resp.totalMarks = totalMarks;
        resp.percentage = pctDecimal.doubleValue();
        resp.pointsEarned = pointsEarned;
        resp.passed = passed;
        resp.attemptedAt = result.getAttemptedAt();
        resp.details = details;
        resp.newBadges = newBadges;
        resp.newTotalPoints = student.getTotalPoints();
        resp.newLevel = student.getCurrentLevel();
        return resp;
    }

    public List<LearningDtos.QuizResultResponse> getStudentQuizHistory(Long studentId) {
        return quizResultRepository.findByStudentIdOrderByAttemptedAtDesc(studentId)
                .stream().map(this::toResultSummary).toList();
    }

    public List<LearningDtos.QuizResultResponse> getAllRecentResults() {
        return quizResultRepository.findTop10ByOrderByAttemptedAtDesc()
                .stream().map(this::toResultSummary).toList();
    }

    @Transactional
    public LearningDtos.QuizResponse createQuiz(LearningDtos.QuizRequest req, User creator) {
        Subject subject = subjectRepository.findById(req.subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        Quiz q = new Quiz();
        q.setSubject(subject);
        q.setTitle(req.title.trim());
        q.setTitleTa(req.titleTa);
        q.setDescription(req.description);
        q.setDifficultyLevel(req.difficultyLevel != null && !req.difficultyLevel.isBlank() ? req.difficultyLevel : "Beginner");
        q.setTimeLimitMinutes(req.timeLimitMinutes != null ? req.timeLimitMinutes : 15);
        q.setPassingPercentage(req.passingPercentage != null ? req.passingPercentage : 60);
        q.setPointsPerQuestion(req.pointsPerQuestion != null ? req.pointsPerQuestion : 15);
        q.setDueDate(req.dueDate);
        q.setCreatedBy(creator);
        return toResponse(quizRepository.save(q), true, true, null);
    }

    @Transactional
    public LearningDtos.QuizResponse updateQuiz(Long id, LearningDtos.QuizRequest req) {
        Quiz q = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        if (req.subjectId != null) {
            Subject subject = subjectRepository.findById(req.subjectId)
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
            q.setSubject(subject);
        }
        q.setTitle(req.title.trim());
        q.setTitleTa(req.titleTa);
        q.setDescription(req.description);
        if (req.difficultyLevel != null) q.setDifficultyLevel(req.difficultyLevel);
        if (req.timeLimitMinutes != null) q.setTimeLimitMinutes(req.timeLimitMinutes);
        if (req.passingPercentage != null) q.setPassingPercentage(req.passingPercentage);
        if (req.pointsPerQuestion != null) q.setPointsPerQuestion(req.pointsPerQuestion);
        q.setDueDate(req.dueDate);
        return toResponse(quizRepository.save(q), true, true, null);
    }

    @Transactional
    public void deleteQuiz(Long id) {
        Quiz q = quizRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        q.setActive(false);
        quizRepository.save(q);
    }

    @Transactional
    public LearningDtos.QuestionResponse addQuestion(Long quizId, LearningDtos.QuestionRequest req) {
        Quiz q = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz not found."));
        String opt = req.correctOption.trim().toUpperCase();
        if (!Set.of("A", "B", "C", "D").contains(opt)) {
            throw new BadRequestException("Correct option must be A, B, C, or D.");
        }
        Question question = new Question(q, req.questionText.trim(), req.optionA.trim(), req.optionB.trim(),
                req.optionC.trim(), req.optionD.trim(), opt, req.explanation,
                req.marks != null && req.marks > 0 ? req.marks : 1);
        question = questionRepository.save(question);
        return toQuestionResponse(question, true);
    }

    @Transactional
    public void deleteQuestion(Long questionId) {
        if (!questionRepository.existsById(questionId)) {
            throw new ResourceNotFoundException("Question not found.");
        }
        questionRepository.deleteById(questionId);
    }

    private LearningDtos.QuizResponse toResponse(Quiz q, boolean includeQuestions, boolean includeCorrect, Long studentId) {
        LearningDtos.QuizResponse dto = new LearningDtos.QuizResponse();
        dto.id = q.getId();
        dto.subjectId = q.getSubject().getId();
        dto.subjectName = q.getSubject().getName();
        dto.subjectColor = q.getSubject().getColorTheme();
        dto.title = q.getTitle();
        dto.titleTa = q.getTitleTa();
        dto.description = q.getDescription();
        dto.difficultyLevel = q.getDifficultyLevel();
        dto.timeLimitMinutes = q.getTimeLimitMinutes();
        dto.passingPercentage = q.getPassingPercentage();
        dto.pointsPerQuestion = q.getPointsPerQuestion();
        dto.dueDate = q.getDueDate();

        List<Question> questions = questionRepository.findByQuizIdOrderByIdAsc(q.getId());
        dto.questionCount = questions.size();
        dto.totalMarks = questions.stream().mapToInt(Question::getMarks).sum();
        if (studentId != null) {
            List<QuizResult> results = quizResultRepository.findByStudentIdOrderByAttemptedAtDesc(studentId)
                    .stream().filter(r -> r.getQuiz().getId().equals(q.getId())).toList();
            dto.attemptCount = results.size();
            dto.bestScorePercentage = results.stream()
                    .mapToInt(r -> (int) Math.round(r.getPercentage().doubleValue()))
                    .max().stream().boxed().findFirst().orElse(null);
        }
        if (includeQuestions) {
            dto.questions = questions.stream().map(qn -> toQuestionResponse(qn, includeCorrect)).toList();
        }
        return dto;
    }

    private LearningDtos.QuestionResponse toQuestionResponse(Question q, boolean includeCorrect) {
        LearningDtos.QuestionResponse dto = new LearningDtos.QuestionResponse();
        dto.id = q.getId();
        dto.questionText = q.getQuestionText();
        dto.optionA = q.getOptionA();
        dto.optionB = q.getOptionB();
        dto.optionC = q.getOptionC();
        dto.optionD = q.getOptionD();
        if (includeCorrect) {
            dto.correctOption = q.getCorrectOption();
            dto.explanation = q.getExplanation();
        }
        dto.marks = q.getMarks();
        return dto;
    }

    private LearningDtos.QuizResultResponse toResultSummary(QuizResult r) {
        LearningDtos.QuizResultResponse dto = new LearningDtos.QuizResultResponse();
        dto.id = r.getId();
        dto.quizId = r.getQuiz().getId();
        dto.quizTitle = r.getQuiz().getTitle();
        dto.subjectName = r.getQuiz().getSubject().getName();
        dto.studentName = r.getStudent().getUser().getFullName();
        dto.totalQuestions = r.getTotalQuestions();
        dto.correctAnswers = r.getCorrectAnswers();
        dto.incorrectAnswers = r.getIncorrectAnswers();
        dto.scoreMarks = r.getScoreMarks();
        dto.totalMarks = r.getTotalMarks();
        dto.percentage = r.getPercentage().doubleValue();
        dto.pointsEarned = r.getPointsEarned();
        dto.passed = r.isPassed();
        dto.attemptedAt = r.getAttemptedAt();
        return dto;
    }
}
