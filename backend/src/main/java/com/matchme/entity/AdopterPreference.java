package com.matchme.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "adopter_preference", schema = "matching")
public class AdopterPreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_id", nullable = false)
    private Long appUserId;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "wanted_size", nullable = false, length = 20)
    private String[] wantedSize;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "wanted_age_group", nullable = false, length = 20)
    private String[] wantedAgeGroup;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "wanted_energy_level", nullable = false, length = 20)
    private String[] wantedEnergyLevel;

    @Column(name = "wanted_good_with_cats", nullable = false)
    private Boolean wantedGoodWithCats;

    @Column(name = "wanted_good_with_kids", nullable = false)
    private Boolean wantedGoodWithKids;

    @CreationTimestamp
    @Column(name = "date_created", nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    public Long getId() { return id; }

    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }

    public String[] getWantedSize() { return wantedSize; }
    public void setWantedSize(String[] wantedSize) { this.wantedSize = wantedSize; }

    public String[] getWantedAgeGroup() { return wantedAgeGroup; }
    public void setWantedAgeGroup(String[] wantedAgeGroup) { this.wantedAgeGroup = wantedAgeGroup; }

    public String[] getWantedEnergyLevel() { return wantedEnergyLevel; }
    public void setWantedEnergyLevel(String[] wantedEnergyLevel) { this.wantedEnergyLevel = wantedEnergyLevel; }

    public Boolean getWantedGoodWithCats() { return wantedGoodWithCats; }
    public void setWantedGoodWithCats(Boolean wantedGoodWithCats) { this.wantedGoodWithCats = wantedGoodWithCats; }

    public Boolean getWantedGoodWithKids() { return wantedGoodWithKids; }
    public void setWantedGoodWithKids(Boolean wantedGoodWithKids) { this.wantedGoodWithKids = wantedGoodWithKids; }

    public OffsetDateTime getDateCreated() { return dateCreated; }
    public OffsetDateTime getDateUpdated() { return dateUpdated; }
}