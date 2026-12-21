package com.eduquest.service;

import com.eduquest.dto.LearningDtos;
import com.eduquest.entity.*;
import com.eduquest.exception.DuplicateResourceException;
import com.eduquest.exception.ResourceNotFoundException;
import com.eduquest.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class SubjectService {

    private final SubjectRepository subjectRepository;
    private final TeacherRepository teacherRepository;
    private final LessonRepository lessonRepository;
    private final QuizRepository quizRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final StudentProgressRepository progressRepository;

    public SubjectService(SubjectRepository subjectRepository,
                          TeacherRepository teacherRepository,
                          LessonRepository lessonRepository,
                          QuizRepository quizRepository,
                          EnrollmentRepository enrollmentRepository,
                          StudentProgressRepository progressRepository) {
        this.subjectRepository = subjectRepository;
        this.teacherRepository = teacherRepository;
        this.lessonRepository = lessonRepository;
        this.quizRepository = quizRepository;
        this.enrollmentRepository = enrollmentRepository;
        this.progressRepository = progressRepository;
    }

    public List<LearningDtos.SubjectResponse> getSubjects(String query, Long studentId) {
        List<Subject> subjects = (query != null && !query.isBlank())
                ? subjectRepository.searchSubjects(query.trim())
                : subjectRepository.findByActiveTrueOrderByNameAsc();
        return subjects.stream().map(s -> toResponse(s, studentId)).toList();
    }

    public LearningDtos.SubjectResponse getSubjectById(Long id, Long studentId) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        return toResponse(subject, studentId);
    }

    @Transactional
    public LearningDtos.SubjectResponse createSubject(LearningDtos.SubjectRequest req) {
        if (subjectRepository.existsByNameIgnoreCase(req.name.trim())) {
            throw new DuplicateResourceException("A subject with this name already exists.");
        }
        if (subjectRepository.existsByCodeIgnoreCase(req.code.trim())) {
            throw new DuplicateResourceException("A subject with this code already exists.");
        }
        Teacher teacher = req.teacherId != null
                ? teacherRepository.findById(req.teacherId).orElse(null)
                : null;
        Subject s = new Subject(
                req.name.trim(),
                req.nameTa,
                req.code.trim().toUpperCase(),
                req.description.trim(),
                req.descriptionTa,
                req.iconName != null && !req.iconName.isBlank() ? req.iconName.trim() : "bi-book",
                req.colorTheme != null && !req.colorTheme.isBlank() ? req.colorTheme.trim() : "blue",
                req.learningLevel != null && !req.learningLevel.isBlank() ? req.learningLevel.trim() : "Beginner",
                teacher
        );
        s.setImageUrl(req.imageUrl);
        return toResponse(subjectRepository.save(s), null);
    }

    @Transactional
    public LearningDtos.SubjectResponse updateSubject(Long id, LearningDtos.SubjectRequest req) {
        Subject s = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        s.setName(req.name.trim());
        s.setNameTa(req.nameTa);
        s.setCode(req.code.trim().toUpperCase());
        s.setDescription(req.description.trim());
        s.setDescriptionTa(req.descriptionTa);
        if (req.iconName != null && !req.iconName.isBlank()) s.setIconName(req.iconName.trim());
        if (req.colorTheme != null && !req.colorTheme.isBlank()) s.setColorTheme(req.colorTheme.trim());
        if (req.learningLevel != null && !req.learningLevel.isBlank()) s.setLearningLevel(req.learningLevel.trim());
        s.setImageUrl(req.imageUrl);
        if (req.teacherId != null) {
            s.setTeacher(teacherRepository.findById(req.teacherId).orElse(null));
        }
        return toResponse(subjectRepository.save(s), null);
    }

    @Transactional
    public void deleteSubject(Long id) {
        Subject s = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        s.setActive(false);
        subjectRepository.save(s);
    }

    @Transactional
    public void enrollStudent(Student student, Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found."));
        if (!enrollmentRepository.existsByStudentIdAndSubjectId(student.getId(), subjectId)) {
            enrollmentRepository.save(new Enrollment(student, subject));
        }
    }

    public LearningDtos.SubjectResponse toResponse(Subject s, Long studentId) {
        LearningDtos.SubjectResponse dto = new LearningDtos.SubjectResponse();
        dto.id = s.getId();
        dto.name = s.getName();
        dto.nameTa = s.getNameTa();
        dto.code = s.getCode();
        dto.description = s.getDescription();
        dto.descriptionTa = s.getDescriptionTa();
        dto.iconName = s.getIconName();
        dto.imageUrl = s.getImageUrl();
        dto.colorTheme = s.getColorTheme();
        dto.learningLevel = s.getLearningLevel();
        dto.teacherId = s.getTeacher() != null ? s.getTeacher().getId() : null;
        dto.teacherName = s.getTeacher() != null ? s.getTeacher().getUser().getFullName() : "EduQuest Faculty";
        dto.lessonCount = lessonRepository.countBySubjectIdAndActiveTrue(s.getId());
        dto.quizCount = quizRepository.countBySubjectIdAndActiveTrue(s.getId());
        dto.enrolledCount = enrollmentRepository.countBySubjectId(s.getId());
        if (studentId != null) {
            dto.enrolled = enrollmentRepository.existsByStudentIdAndSubjectId(studentId, s.getId());
            dto.completedLessons = progressRepository.countByStudentIdAndSubjectIdAndStatus(
                    studentId, s.getId(), StudentProgress.Status.COMPLETED);
            dto.completionPercentage = dto.lessonCount > 0
                    ? (int) Math.round((dto.completedLessons * 100.0) / dto.lessonCount)
                    : 0;
        }
        return dto;
    }
}
