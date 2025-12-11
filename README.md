# Sistema de Fila de Espera

API REST em Java 21 + Spring Boot para gerenciar filas com múltiplas categorias, prioridades, histórico e métricas. O projeto segue princípios de Clean Architecture/DDD (camadas de domínio, aplicação e infraestrutura), TDD com testes de serviço e documentação via OpenAPI.

## Arquitetura
- **domain**: modelos (`QueueEntry`, `AttendanceHistory`, enums) e repositórios.
- **application**: casos de uso no `QueueService` e DTOs.
- **infrastructure**: adaptadores (ex.: `LoggingNotificationService`).
- **api/config**: controladores REST, validação, tratamento de erros e configuração do Swagger.

Persistência padrão em H2 em memória (JPA). Troque o datasource no `application.yml` para Postgres/MySQL se quiser um banco real.

## Rodando
Requisitos: Java 21+ e Maven.

```bash
mvn spring-boot:run
```
Swagger UI: `http://localhost:8080/swagger-ui.html`

## Endpoints principais
- `POST /api/queue` — cadastra cliente na fila (retorna id e posição).
- `GET /api/queue/{id}/position` — consulta posição e tempo estimado.
- `DELETE /api/queue/{id}` — cancela inscrição.
- `GET /api/queue` — lista fila ordenada por prioridade/tempo.
- `POST /api/queue/next` — chama próximo cliente (grava histórico e notifica).
- `GET /api/admin/metrics` — tempo médio de espera, total atendido, por categoria.

Modelo de registro:
```json
{
  "name": "João Silva",
  "category": "Consulta",
  "priority": "NORMAL",
  "contact": "email@example.com"
}
```

## Decisões de design
- Ordenação por peso da prioridade (URGENT > HIGH > NORMAL > LOW) e `createdAt`.
- Tempo estimado calculado com a média histórica de espera (fallback 5 minutos).
- Histórico separado (`AttendanceHistory`) para métricas e auditoria.
- Serviço de notificação desacoplado por interface; implementação default apenas loga (troque por Twilio/SendGrid facilmente).

## Testes
```bash
mvn test
```

Cobrem ordenação por prioridade, cancelamento, chamada e geração de métricas.

## Próximos passos (sugestões)
1) Autenticação JWT para rotas administrativas.  
2) Integração real de e-mail/SMS e fila assíncrona.  
3) Painel web simples (React/Vue) consumindo a API.  
4) Observabilidade: métricas Prometheus/Grafana e logs estruturados.
