package br.com.fiap.produtosms.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(columnDefinition = "CHAR(36)")
    private UUID id;

    @Column(name = "reference_id", nullable = false)
    private String referenceId;

    @Column(name = "class", nullable = false, columnDefinition = "TEXT")
    private String type;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String destination;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "trace_id", length = 32)
    private String traceId;

    @Column(name = "parent_span_id", length = 16)
    private String parentSpanId;

    @Column(name = "trace_sampled")
    private Boolean traceSampled;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "enviado_em")
    private LocalDateTime enviadoEm;

    public OutboxEvent() {
    }

    public OutboxEvent(String referenceId, String type, String destination, String payload) {
        this(referenceId, type, destination, payload, null, null, null);
    }

    public OutboxEvent(String referenceId, String type, String destination, String payload,
                       String traceId, String parentSpanId, Boolean traceSampled) {
        this.referenceId = referenceId;
        this.type = type;
        this.destination = destination;
        this.payload = payload;
        this.traceId = traceId;
        this.parentSpanId = parentSpanId;
        this.traceSampled = traceSampled;
        this.criadoEm = LocalDateTime.now();
        this.status = Status.PENDENTE;
    }

    public UUID getId() {
        return id;
    }

    public String getDestination() {
        return destination;
    }

    public String getPayload() {
        return payload;
    }

    public String getTraceId() {
        return traceId;
    }

    public String getParentSpanId() {
        return parentSpanId;
    }

    public Boolean getTraceSampled() {
        return traceSampled;
    }

    public void marcarComoEnviado() {
        this.status = Status.ENVIADO;
        this.enviadoEm = LocalDateTime.now();
    }

    public enum Status {
        PENDENTE,
        ENVIADO
    }
}
