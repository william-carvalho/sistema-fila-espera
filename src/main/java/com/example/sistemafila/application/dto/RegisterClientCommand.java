package com.example.sistemafila.application.dto;

import com.example.sistemafila.domain.model.Priority;

public record RegisterClientCommand(String name, String category, Priority priority, String contact) {
}
