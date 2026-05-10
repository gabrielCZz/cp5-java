package br.com.fiap.produtosms.jobs;

import br.com.fiap.produtosms.entities.OutboxEvent;
import br.com.fiap.produtosms.service.OutBoxService;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import jakarta.jms.JMSException;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.NestedRuntimeException;
import org.springframework.jms.core.JmsTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OutBoxJob {

    private final Logger logger = LoggerFactory.getLogger(OutBoxJob.class);
    private final OutBoxService outBoxService;
    private final JmsTemplate jmsTemplate;
    private final Tracer tracer;
    private final Propagator propagator;

    public OutBoxJob(OutBoxService outBoxService, JmsTemplate jmsTemplate, Tracer tracer, Propagator propagator) {
        this.outBoxService = outBoxService;
        this.jmsTemplate = jmsTemplate;
        this.tracer = tracer;
        this.propagator = propagator;
    }

    @Scheduled(fixedRate = 10000)
    public void produtosPendentes() {
        List<OutboxEvent> pendentesToProcess = outBoxService.findPedentesToProcess();
        for (OutboxEvent outboxEvent : pendentesToProcess) {
            try {
                publish(outboxEvent);
                logger.info("Evento {} pendente processado com sucesso", outboxEvent.getId());
            } catch (Exception e) {
                logger.error("Erro ao processar evento pendente {}", outboxEvent.getId(), e);
            }
        }
    }

    @Transactional
    void publish(OutboxEvent outboxEvent) throws Exception {
        Span span = buildSpan(outboxEvent);

        try (var ignored = tracer.withSpan(span)) {
            outboxEvent.marcarComoEnviado();
            outBoxService.save(outboxEvent);

            jmsTemplate.send(outboxEvent.getDestination(), session -> {
                var message = session.createTextMessage(outboxEvent.getPayload());
                propagator.inject(span.context(), message, (msg, key, value) -> {
                    try {
                        msg.setStringProperty(key.replace("-", "_"), value);
                    } catch (JMSException e) {
                        logger.warn("Falha ao injetar header de trace: {}", key, e);
                    }
                });
                return message;
            });
        } catch (NestedRuntimeException e) {
            span.error(e);
            throw new Exception("Falha ao publicar o evento: " + outboxEvent.getId(), e);
        } finally {
            span.end();
        }
    }

    private Span buildSpan(OutboxEvent outboxEvent) {
        if (outboxEvent.getTraceId() != null && outboxEvent.getParentSpanId() != null) {
            TraceContext parentContext = tracer.traceContextBuilder()
                    .traceId(outboxEvent.getTraceId())
                    .spanId(outboxEvent.getParentSpanId())
                    .sampled(outboxEvent.getTraceSampled())
                    .build();

            return tracer.spanBuilder()
                    .setParent(parentContext)
                    .name("jms.outbox.publish")
                    .tag("destination", outboxEvent.getDestination())
                    .tag("outbox.event.id", outboxEvent.getId().toString())
                    .start();
        }

        logger.warn("Evento outbox {} sem contexto de trace persistido; publicando com novo trace", outboxEvent.getId());
        return tracer.nextSpan()
                .name("jms.outbox.publish")
                .tag("destination", outboxEvent.getDestination())
                .tag("outbox.event.id", outboxEvent.getId().toString())
                .start();
    }
}
