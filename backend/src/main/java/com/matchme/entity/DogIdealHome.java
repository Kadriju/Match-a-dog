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
@Table(name = "dog_ideal_home", schema = "matching")
public class DogIdealHome {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_id", nullable = false)
    private Long appUserId;

    @Column(name = "needs_yard", nullable = false)
    private String needsYard;

    @Column(name = "needs_experienced_owner", nullable = false)
    private String needsExperiencedOwner;

    @Column(name = "max_time_alone", nullable = false)
    private String maxTimeAlone;

    @Column(name = "no_small_kids", nullable = false)
    private String noSmallKids;

    @Column(name = "only_pet", nullable = false)
    private String onlyPet;

    @CreationTimestamp
    @Column(name = "date_created", nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    public Long getId() { return id; }

    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }

    public String getNeedsYard() { return needsYard; }
    public void setNeedsYard(String needsYard) { this.needsYard = needsYard; }

    public String getNeedsExperiencedOwner() { return needsExperiencedOwner; }
    public void setNeedsExperiencedOwner(String needsExperiencedOwner) { this.needsExperiencedOwner = needsExperiencedOwner; }

    public String getMaxTimeAlone() { return maxTimeAlone; }
    public void setMaxTimeAlone(String maxTimeAlone) { this.maxTimeAlone = maxTimeAlone; }

    public String getNoSmallKids() { return noSmallKids; }
    public void setNoSmallKids(String noSmallKids) { this.noSmallKids = noSmallKids; }

    public String getOnlyPet() { return onlyPet; }
    public void setOnlyPet(String onlyPet) { this.onlyPet = onlyPet; }

    public OffsetDateTime getDateCreated() { return dateCreated; }
    public OffsetDateTime getDateUpdated() { return dateUpdated; }
}