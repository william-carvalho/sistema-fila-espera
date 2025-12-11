package com.example.sistemafila.application.service;

import com.example.sistemafila.application.dto.CalledClientView;
import com.example.sistemafila.application.dto.MetricsView;
import com.example.sistemafila.application.dto.PositionResponse;
import com.example.sistemafila.application.dto.QueueClientView;
import com.example.sistemafila.application.dto.RegisterClientCommand;
import com.example.sistemafila.application.dto.RegisterClientResponse;
import com.example.sistemafila.application.exception.BusinessException;
import com.example.sistemafila.application.exception.NotFoundException;
import com.example.sistemafila.domain.model.AttendanceHistory;
import com.example.sistemafila.domain.model.Priority;
import com.example.sistemafila.domain.model.QueueEntry;
import com.example.sistemafila.domain.model.QueueStatus;
import com.example.sistemafila.domain.repository.AttendanceHistoryRepository;
import com.example.sistemafila.domain.repository.QueueEntryRepository;
import com.example.sistemafila.infrastructure.notification.NotificationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional
public class QueueService {

    private static final long DEFAULT_SERVICE_TIME_SECONDS = 300; // 5 minutes

    private final QueueEntryRepository queueRepository;
    private final AttendanceHistoryRepository historyRepository;
    private final NotificationService notificationService;

    public QueueService(QueueEntryRepository queueRepository,
                        AttendanceHistoryRepository historyRepository,
                        NotificationService notificationService) {
        this.queueRepository = queueRepository;
        this.historyRepository = historyRepository;
        this.notificationService = notificationService;
    }

    public RegisterClientResponse register(RegisterClientCommand command) {
        QueueEntry entry = new QueueEntry(command.name(), command.category(), command.priority(), command.contact());
        queueRepository.save(entry);

        int position = calculatePosition(entry.getId());
        return new RegisterClientResponse(entry.getId(), position);
    }

    public PositionResponse getPosition(UUID id) {
        QueueEntry entry = queueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado na fila"));

        if (entry.getStatus() != QueueStatus.WAITING) {
            throw new BusinessException("Cliente não está mais na fila");
        }

        int position = calculatePosition(id);
        String estimate = formatDurationSeconds(estimateWaitSeconds(position));
        return new PositionResponse(position, estimate);
    }

    public void cancel(UUID id) {
        QueueEntry entry = queueRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Cliente não encontrado"));

        if (entry.getStatus() != QueueStatus.WAITING) {
            throw new BusinessException("Apenas clientes aguardando podem ser cancelados");
        }
        entry.setStatus(QueueStatus.CANCELLED);
        queueRepository.save(entry);
    }

    public List<QueueClientView> listWaiting() {
        List<QueueEntry> ordered = orderedWaitingEntries();
        return mapWithPositions(ordered);
    }

    public CalledClientView callNext() {
        List<QueueEntry> ordered = orderedWaitingEntries();
        if (ordered.isEmpty()) {
            throw new NotFoundException("Nenhum cliente aguardando");
        }

        QueueEntry next = ordered.getFirst();
        next.setStatus(QueueStatus.CALLED);
        next.setCalledAt(Instant.now());
        queueRepository.save(next);

        long waitSeconds = Duration.between(next.getCreatedAt(), next.getCalledAt()).toSeconds();
        historyRepository.save(new AttendanceHistory(next, waitSeconds));
        notificationService.notifyClientCalled(next);

        return new CalledClientView(
                next.getId(),
                next.getName(),
                next.getCategory(),
                next.getPriority(),
                next.getCalledAt(),
                1
        );
    }

    public MetricsView metrics() {
        List<AttendanceHistory> history = historyRepository.findAll();
        if (history.isEmpty()) {
            return new MetricsView("N/A", 0, Map.of());
        }

        long totalSeconds = history.stream().mapToLong(AttendanceHistory::getWaitTimeSeconds).sum();
        long avgSeconds = totalSeconds / history.size();
        Map<String, Long> byCategory = history.stream()
                .collect(Collectors.groupingBy(AttendanceHistory::getCategory, Collectors.counting()));

        return new MetricsView(formatDurationSeconds(avgSeconds), history.size(), byCategory);
    }

    private int calculatePosition(UUID id) {
        List<QueueEntry> ordered = orderedWaitingEntries();
        for (int i = 0; i < ordered.size(); i++) {
            if (ordered.get(i).getId().equals(id)) {
                return i + 1;
            }
        }
        throw new BusinessException("Cliente não está mais aguardando");
    }

    private List<QueueEntry> orderedWaitingEntries() {
        List<QueueEntry> waiting = queueRepository.findByStatus(QueueStatus.WAITING);
        Comparator<QueueEntry> comparator = Comparator
                .comparingInt((QueueEntry e) -> e.getPriority().getWeight()).reversed()
                .thenComparing(QueueEntry::getCreatedAt);
        return waiting.stream()
                .sorted(comparator)
                .toList();
    }

    private List<QueueClientView> mapWithPositions(List<QueueEntry> ordered) {
        java.util.concurrent.atomic.AtomicInteger position = new java.util.concurrent.atomic.AtomicInteger(0);
        return ordered.stream()
                .map(entry -> {
                    return new QueueClientView(
                            entry.getId(),
                            entry.getName(),
                            entry.getCategory(),
                            entry.getPriority(),
                            position.incrementAndGet()
                    );
                })
                .toList();
    }

    private long estimateWaitSeconds(int position) {
        if (position <= 0) {
            return 0;
        }
        long averageSeconds = Math.round(historyRepository.findAll().stream()
                .mapToLong(AttendanceHistory::getWaitTimeSeconds)
                .average()
                .orElse((double) DEFAULT_SERVICE_TIME_SECONDS));
        return position * averageSeconds;
    }

    private String formatDurationSeconds(long seconds) {
        Duration duration = Duration.ofSeconds(seconds);
        long minutes = duration.toMinutes();
        if (minutes < 60) {
            return minutes + " minutos";
        }
        long hours = minutes / 60;
        long remainingMinutes = minutes % 60;
        return hours + "h" + (remainingMinutes > 0 ? remainingMinutes + "m" : "");
    }
}
