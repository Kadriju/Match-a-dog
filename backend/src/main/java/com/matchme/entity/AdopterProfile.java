package com.matchme.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "adopter_profile", schema = "matching")
public class AdopterProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_id", nullable = false)
    private Long appUserId;

    @Column(name = "about_me", nullable = false)
    private String aboutMe;

    @Column(name = "living_space", nullable = false)
    private String livingSpace;

    @Column(name = "has_yard", nullable = false)
    private Boolean hasYard;

    @Column(name = "activity_level", nullable = false)
    private String activityLevel;

    @Column(name = "time_alone", nullable = false)
    private String timeAlone;

    @Column(name = "children_at_home", nullable = false)
    private String childrenAtHome;

    @Column(name = "other_pets", nullable = false)
    private String otherPets;

    @Column(name = "experience_level", nullable = false)
    private String experienceLevel;

    @CreationTimestamp
    @Column(name = "date_created", nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    public Long getId() { return id; }

    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }

    public String getAboutMe() { return aboutMe; }
    public void setAboutMe(String aboutMe) { this.aboutMe = aboutMe; }

    public String getLivingSpace() { return livingSpace; }
    public void setLivingSpace(String livingSpace) { this.livingSpace = livingSpace; }

    public Boolean getHasYard() { return hasYard; }
    public void setHasYard(Boolean hasYard) { this.hasYard = hasYard; }

    public String getActivityLevel() { return activityLevel; }
    public void setActivityLevel(String activityLevel) { this.activityLevel = activityLevel; }

    public String getTimeAlone() { return timeAlone; }
    public void setTimeAlone(String timeAlone) { this.timeAlone = timeAlone; }

    public String getChildrenAtHome() { return childrenAtHome; }
    public void setChildrenAtHome(String childrenAtHome) { this.childrenAtHome = childrenAtHome; }

    public String getOtherPets() { return otherPets; }
    public void setOtherPets(String otherPets) { this.otherPets = otherPets; }

    public String getExperienceLevel() { return experienceLevel; }
    public void setExperienceLevel(String experienceLevel) { this.experienceLevel = experienceLevel; }

    public OffsetDateTime getDateCreated() { return dateCreated; }
    public OffsetDateTime getDateUpdated() { return dateUpdated; }
}
