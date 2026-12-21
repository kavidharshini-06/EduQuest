package com.eduquest.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "daily_challenges")
public class DailyChallenge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String title;

    @Column(name = "title_ta", length = 200)
    private String titleTa;

    @Column(nullable = false, length = 300)
    private String description;

    @Column(name = "challenge_type", nullable = false, length = 50)
    private String challengeType;

    @Column(name = "target_count", nullable = false)
    private int targetCount = 1;

    @Column(name = "reward_points", nullable = false)
    private int rewardPoints = 30;

    @Column(nullable = false)
    private boolean active = true;

    public DailyChallenge() {}

    public DailyChallenge(String title, String titleTa, String description,
                          String challengeType, int targetCount, int rewardPoints) {
        this.title = title;
        this.titleTa = titleTa;
        this.description = description;
        this.challengeType = challengeType;
        this.targetCount = targetCount;
        this.rewardPoints = rewardPoints;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getTitleTa() { return titleTa; }
    public void setTitleTa(String titleTa) { this.titleTa = titleTa; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getChallengeType() { return challengeType; }
    public void setChallengeType(String challengeType) { this.challengeType = challengeType; }

    public int getTargetCount() { return targetCount; }
    public void setTargetCount(int targetCount) { this.targetCount = targetCount; }

    public int getRewardPoints() { return rewardPoints; }
    public void setRewardPoints(int rewardPoints) { this.rewardPoints = rewardPoints; }

    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
