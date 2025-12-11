package com.example.sistemafila.application.dto;

import com.example.sistemafila.domain.model.Priority;

import java.time.Instant;
import java.util.UUID;

public record CalledClientView(UUID id, String name, String category, Priority priority, Instant calledAt, int position) {
}
