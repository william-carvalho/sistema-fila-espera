package com.example.sistemafila.domain.repository;

import com.example.sistemafila.domain.model.AttendanceHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface AttendanceHistoryRepository extends JpaRepository<AttendanceHistory, UUID> {
}
