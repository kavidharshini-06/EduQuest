package com.eduquest.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "subjects")
public class Subject {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column(name = "name_ta", length = 150)
    private String nameTa;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "description_ta", columnDefinition = "TEXT")
    private String descriptionTa;

    @Column(name = "icon_name", nullable = false, length = 60)
    private String iconName = "bi-book";

    @Column(name = "image_url", length = 255)
    private String imageUrl;

    @Column(name = "color_theme", length = 30)
    private String colorTheme = "blue";

    @Column(name = "learning_level", nullable = false, length = 40)
    private String learningLevel = "Beginner";

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id")
    private Teacher teacher;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    public Subject() {}

    public Subject(String name, String nameTa, String code, String description, String descriptionTa,
                   String iconName, String colorTheme, String learningLevel, Teacher teacher) {
        this.name = name;
        this.nameTa = nameTa;
        this.code = code;
        this.description = description;
        this.descriptionTa = descriptionTa;
        this.iconName = iconName;
        this.colorTheme = colorTheme;
        this.learningLevel = learningLevel;
        this.teacher = teacher;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameTa() { return nameTa; }
    public void setNameTa(String nameTa) { this.nameTa = nameTa; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDescriptionTa() { return descriptionTa; }
    public void setDescriptionTa(String descriptionTa) { this.descriptionTa = descriptionTa; }

    public String getIconName() { return iconName; }
    public void setIconName(String iconName) { this.iconName = iconName; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public String getColorTheme() { return colorTheme; }
    public void setColorTheme(String colorTheme) { this.colorTheme = colorTheme; }

    public String getLearningLevel() { return learningLevel; }
    public void setLearningLevel(String learningLevel) { this.learningLevel = learningLevel; }

    public Teacher getTeacher() { return teacher; }
    public void setTeacher(Teacher teacher) { this.teacher = teacher; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
