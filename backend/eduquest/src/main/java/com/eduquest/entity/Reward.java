package com.eduquest.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "rewards")
public class Reward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 60)
    private String code;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(name = "name_ta", length = 140)
    private String nameTa;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "description_ta", length = 300)
    private String descriptionTa;

    @Column(name = "badge_icon", nullable = false, length = 60)
    private String badgeIcon = "bi-award";

    @Column(name = "badge_color", nullable = false, length = 30)
    private String badgeColor = "purple";

    @Column(name = "points_bonus", nullable = false)
    private int pointsBonus = 20;

    @Column(name = "criteria_type", nullable = false, length = 50)
    private String criteriaType;

    @Column(name = "criteria_threshold", nullable = false)
    private int criteriaThreshold = 1;

    public Reward() {}

    public Reward(String code, String name, String nameTa, String description, String descriptionTa,
                  String badgeIcon, String badgeColor, int pointsBonus, String criteriaType, int criteriaThreshold) {
        this.code = code;
        this.name = name;
        this.nameTa = nameTa;
        this.description = description;
        this.descriptionTa = descriptionTa;
        this.badgeIcon = badgeIcon;
        this.badgeColor = badgeColor;
        this.pointsBonus = pointsBonus;
        this.criteriaType = criteriaType;
        this.criteriaThreshold = criteriaThreshold;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNameTa() { return nameTa; }
    public void setNameTa(String nameTa) { this.nameTa = nameTa; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getDescriptionTa() { return descriptionTa; }
    public void setDescriptionTa(String descriptionTa) { this.descriptionTa = descriptionTa; }

    public String getBadgeIcon() { return badgeIcon; }
    public void setBadgeIcon(String badgeIcon) { this.badgeIcon = badgeIcon; }

    public String getBadgeColor() { return badgeColor; }
    public void setBadgeColor(String badgeColor) { this.badgeColor = badgeColor; }

    public int getPointsBonus() { return pointsBonus; }
    public void setPointsBonus(int pointsBonus) { this.pointsBonus = pointsBonus; }

    public String getCriteriaType() { return criteriaType; }
    public void setCriteriaType(String criteriaType) { this.criteriaType = criteriaType; }

    public int getCriteriaThreshold() { return criteriaThreshold; }
    public void setCriteriaThreshold(int criteriaThreshold) { this.criteriaThreshold = criteriaThreshold; }
}
