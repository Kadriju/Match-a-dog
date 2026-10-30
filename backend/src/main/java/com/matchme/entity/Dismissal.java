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
@Table(name = "dismissal", schema = "matching")
public class Dismissal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "app_user_id", nullable = false)
    private Long appUserId;

    @Column(name = "dismissed_user_id", nullable = false)
    private Long dismissedUserId;

    @CreationTimestamp
    @Column(name = "date_created", nullable = false, updatable = false)
    private OffsetDateTime dateCreated;

    @UpdateTimestamp
    @Column(name = "date_updated", nullable = false)
    private OffsetDateTime dateUpdated;

    public Long getId() { return id; }

    public Long getAppUserId() { return appUserId; }
    public void setAppUserId(Long appUserId) { this.appUserId = appUserId; }

    public Long getDismissedUserId() { return dismissedUserId; }
    public void setDismissedUserId(Long dismissedUserId) { this.dismissedUserId = dismissedUserId; }

    public OffsetDateTime getDateCreated() { return dateCreated; }
    public OffsetDateTime getDateUpdated() { return dateUpdated; }
}