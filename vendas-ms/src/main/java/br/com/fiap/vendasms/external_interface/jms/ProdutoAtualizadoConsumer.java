package br.com.fiap.vendasms.external_interface.jms;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import io.micrometer.tracing.propagation.Propagator;
import jakarta.jms.JMSException;
import jakarta.jms.Message;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.jms.annotation.JmsListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ProdutoAtualizadoConsumer {

    private static final Logger logger = LoggerFactory.getLogger(ProdutoAtualizadoConsumer.class);

    private final ObjectMapper objectMapper;
    private final Tracer tracer;
    private final Propagator propagator;

    public ProdutoAtualizadoConsumer(ObjectMapper objectMapper, Tracer tracer, Propagator propagator) {
        this.objectMapper = objectMapper;
        this.tracer = tracer;
        this.propagator = propagator;
    }

    private record ProdutoEventOutput(UUID codigo) {
    }

    @JmsListener(destination = "produto.queue")
    public void consume(Message jmsMessage) {
        Span span = propagator.extract(jmsMessage, (message, key) -> {
                    try {
                        return message.getStringProperty(key.replace("-", "_"));
                    } catch (JMSException e) {
                        logger.warn("Falha ao extrair header de trace: {}", key, e);
                        return null;
                    }
                })
                .name("jms.produto.consume")
                .tag("destination", "produto.queue")
                .start();

        try (var ignored = tracer.withSpan(span)) {
            String payload = jmsMessage.getBody(String.class);
            ProdutoEventOutput produtoEvent = objectMapper.readValue(payload, ProdutoEventOutput.class);
            span.tag("produto.codigo", produtoEvent.codigo().toString());
            logger.info("Atualizacao de produto recebida codigo={}", produtoEvent.codigo());
        } catch (Exception e) {
            span.error(e);
            logger.error("Erro ao processar mensagem de produto.queue: {}", e.getMessage(), e);
        } finally {
            span.end();
        }
    }
}
