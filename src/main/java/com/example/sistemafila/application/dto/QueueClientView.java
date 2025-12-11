package com.example.sistemafila.application.dto;

import com.example.sistemafila.domain.model.Priority;

import java.util.UUID;

public record QueueClientView(UUID id, String name, String category, Priority priority, int position) {
}
