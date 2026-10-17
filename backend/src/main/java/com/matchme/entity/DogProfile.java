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
@Table(name = "dog_profile", schema = "matching")
public class DogProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_id", nullable = false)
    private Long appUserId;

    @Column(name = "platform_dog_id")
    private Long platformDogId;

    @Column(name = "about_me", nullable = false)
    private String aboutMe;

    @Column(name = "size", nullable = false)
    private String size;

    @Column(name = "age", nullable = false)
    private Integer age;

    @Column(name = "sex", nullable = false)
    private String sex;

    @Column(name = "breed", nullable = false)
    private String breed;

    @Column(name = "energy_level", nullable = false)
    private String energyLevel;

    @Column(name = "temperament", nullable = false)
    private String temperament;

    @Column(name = "good_with_kids", nullable = false)
    private String goodWithKids;

    @Column(name = "good_with_cats", nullable = false)
    private String goodWithCats;

    @Column(name = "good_with_dogs", nullable = false)
    private String goodWithDogs;

    @Column(name = "adoption_status", nullable = false)
    private String adoptionStatus;

    @CreationTimestamp
    @Column(name = "date_created", nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    public Long getId() { return id; }

    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }

    public Long getPlatformDogId() { return platformDogId; }
    public void setPlatformDogId(Long platformDogId) { this.platformDogId = platformDogId; }

    public String getAboutMe() { return aboutMe; }
    public void setAboutMe(String aboutMe) { this.aboutMe = aboutMe; }

    public String getSize() { return size; }
    public void setSize(String size) { this.size = size; }

    public Integer getAge() { return age; }
    public void setAge(Integer age) { this.age = age; }

    public String getSex() { return sex; }
    public void setSex(String sex) { this.sex = sex; }

    public String getBreed() { return breed; }
    public void setBreed(String breed) { this.breed = breed; }

    public String getEnergyLevel() { return energyLevel; }
    public void setEnergyLevel(String energyLevel) { this.energyLevel = energyLevel; }

    public String getTemperament() { return temperament; }
    public void setTemperament(String temperament) { this.temperament = temperament; }

    public String getGoodWithKids() { return goodWithKids; }
    public void setGoodWithKids(String goodWithKids) { this.goodWithKids = goodWithKids; }

    public String getGoodWithCats() { return goodWithCats; }
    public void setGoodWithCats(String goodWithCats) { this.goodWithCats = goodWithCats; }

    public String getGoodWithDogs() { return goodWithDogs; }
    public void setGoodWithDogs(String goodWithDogs) { this.goodWithDogs = goodWithDogs; }

    public String getAdoptionStatus() { return adoptionStatus; }
    public void setAdoptionStatus(String adoptionStatus) { this.adoptionStatus = adoptionStatus; }

    public OffsetDateTime getDateCreated() { return dateCreated; }
    public OffsetDateTime getDateUpdated() { return dateUpdated; }
}