package com.example.sistemafila.application.service;

import com.example.sistemafila.application.dto.CalledClientView;
import com.example.sistemafila.application.dto.RegisterClientCommand;
import com.example.sistemafila.domain.model.Priority;
import com.example.sistemafila.domain.model.QueueEntry;
import com.example.sistemafila.domain.model.QueueStatus;
import com.example.sistemafila.domain.repository.AttendanceHistoryRepository;
import com.example.sistemafila.domain.repository.QueueEntryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.Instant;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class QueueServiceTest {

    @Autowired
    private QueueService queueService;

    @Autowired
    private QueueEntryRepository queueEntryRepository;

    @Autowired
    private AttendanceHistoryRepository historyRepository;

    @BeforeEach
    void setup() {
        historyRepository.deleteAll();
        queueEntryRepository.deleteAll();
    }

    @Test
    void shouldRespectPriorityOrdering() {
        var first = queueService.register(new RegisterClientCommand("Ana", "Consulta", Priority.LOW, "ana@mail.com"));
        assertThat(first.position()).isEqualTo(1);

        var urgent = queueService.register(new RegisterClientCommand("Bruno", "Consulta", Priority.URGENT, "bru@mail.com"));
        assertThat(urgent.position()).isEqualTo(1);

        var high = queueService.register(new RegisterClientCommand("Carla", "Exame", Priority.HIGH, "c@mail.com"));
        assertThat(high.position()).isEqualTo(2);

        assertThat(queueService.listWaiting())
                .extracting("name")
                .containsExactly("Bruno", "Carla", "Ana");
    }

    @Test
    void shouldCancelOnlyWaitingClients() {
        var client = queueService.register(new RegisterClientCommand("Diego", "RaioX", Priority.NORMAL, "d@mail.com"));
        queueService.cancel(client.id());
        assertThat(queueService.listWaiting()).isEmpty();

        QueueEntry cancelled = queueEntryRepository.findById(client.id()).orElseThrow();
        cancelled.setStatus(QueueStatus.CALLED);
        queueEntryRepository.save(cancelled);

        assertThatThrownBy(() -> queueService.cancel(client.id()))
                .hasMessageContaining("Apenas clientes aguardando");
    }

    @Test
    void shouldCallNextByPriorityAndPersistHistory() {
        queueService.register(new RegisterClientCommand("Elisa", "Consulta", Priority.HIGH, "e@mail.com"));
        var low = queueService.register(new RegisterClientCommand("Fabio", "Consulta", Priority.LOW, "f@mail.com"));
        queueService.register(new RegisterClientCommand("Gabi", "Consulta", Priority.URGENT, "g@mail.com"));

        CalledClientView called = queueService.callNext();
        assertThat(called.name()).isEqualTo("Gabi");
        assertThat(queueService.listWaiting()).hasSize(2);
        assertThat(historyRepository.count()).isEqualTo(1);

        queueService.callNext();
        queueService.callNext();
        assertThat(queueService.listWaiting()).isEmpty();

        assertThatThrownBy(queueService::callNext)
                .hasMessageContaining("Nenhum cliente");
    }

    @Test
    void metricsShouldReturnAverageWaitTime() {
        var register = queueService.register(new RegisterClientCommand("Helena", "Consulta", Priority.NORMAL, "h@mail.com"));
        QueueEntry entry = queueEntryRepository.findById(register.id()).orElseThrow();
        entry.setCreatedAt(Instant.now().minusSeconds(300));
        queueEntryRepository.save(entry);

        queueService.callNext();

        var metrics = queueService.metrics();
        assertThat(metrics.totalAttended()).isEqualTo(1);
        assertThat(metrics.averageWaitTime()).contains("5");
        assertThat(metrics.categories()).containsEntry("Consulta", 1L);
    }
}
