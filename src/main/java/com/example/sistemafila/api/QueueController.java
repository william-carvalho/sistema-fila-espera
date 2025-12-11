package com.example.sistemafila.api;

import com.example.sistemafila.api.request.RegisterClientRequest;
import com.example.sistemafila.application.dto.CalledClientView;
import com.example.sistemafila.application.dto.PositionResponse;
import com.example.sistemafila.application.dto.QueueClientView;
import com.example.sistemafila.application.dto.RegisterClientCommand;
import com.example.sistemafila.application.dto.RegisterClientResponse;
import com.example.sistemafila.application.service.QueueService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/queue")
public class QueueController {

    private final QueueService queueService;

    public QueueController(QueueService queueService) {
        this.queueService = queueService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RegisterClientResponse register(@Valid @RequestBody RegisterClientRequest request) {
        return queueService.register(
                new RegisterClientCommand(
                        request.name(),
                        request.category(),
                        request.priority(),
                        request.contact()
                )
        );
    }

    @GetMapping("/{id}/position")
    public PositionResponse position(@PathVariable UUID id) {
        return queueService.getPosition(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancel(@PathVariable UUID id) {
        queueService.cancel(id);
    }

    @GetMapping
    public List<QueueClientView> list() {
        return queueService.listWaiting();
    }

    @PostMapping("/next")
    public CalledClientView callNext() {
        return queueService.callNext();
    }
}
