package com.example.sistemafila.domain.repository;

import com.example.sistemafila.domain.model.QueueEntry;
import com.example.sistemafila.domain.model.QueueStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface QueueEntryRepository extends JpaRepository<QueueEntry, UUID> {

    List<QueueEntry> findByStatus(QueueStatus status);
}
