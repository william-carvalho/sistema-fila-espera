package com.example.sistemafila.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "attendance_history")
public class AttendanceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID queueEntryId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String category;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Priority priority;

    @Column(nullable = false)
    private Instant calledAt;

    @Column(nullable = false)
    private long waitTimeSeconds;

    protected AttendanceHistory() {
        // JPA
    }

    public AttendanceHistory(QueueEntry entry, long waitTimeSeconds) {
        this.queueEntryId = entry.getId();
        this.name = entry.getName();
        this.category = entry.getCategory();
        this.priority = entry.getPriority();
        this.calledAt = entry.getCalledAt();
        this.waitTimeSeconds = waitTimeSeconds;
    }

    public UUID getId() {
        return id;
    }

    public UUID getQueueEntryId() {
        return queueEntryId;
    }

    public String getName() {
        return name;
    }

    public String getCategory() {
        return category;
    }

    public Priority getPriority() {
        return priority;
    }

    public Instant getCalledAt() {
        return calledAt;
    }

    public long getWaitTimeSeconds() {
        return waitTimeSeconds;
    }
}
