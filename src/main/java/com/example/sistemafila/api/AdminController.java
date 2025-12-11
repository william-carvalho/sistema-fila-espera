package com.example.sistemafila.api;

import com.example.sistemafila.application.dto.MetricsView;
import com.example.sistemafila.application.service.QueueService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final QueueService queueService;

    public AdminController(QueueService queueService) {
        this.queueService = queueService;
    }

    @GetMapping("/metrics")
    public MetricsView metrics() {
        return queueService.metrics();
    }
}
