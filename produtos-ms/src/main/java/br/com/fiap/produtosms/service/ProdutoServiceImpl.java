package br.com.fiap.produtosms.service;

import br.com.fiap.produtosms.dto.ProdutoEventOutput;
import br.com.fiap.produtosms.entities.OutboxEvent;
import br.com.fiap.produtosms.entities.Produto;
import br.com.fiap.produtosms.repositories.OutboxEventRepository;
import br.com.fiap.produtosms.repositories.ProdutoRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.Tracer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
class ProdutoServiceImpl implements ProdutoService {

    private static final Logger logger = LoggerFactory.getLogger(ProdutoServiceImpl.class);
    private static final String PRODUTO = "PRODUTO";
    private static final String QUEUE = "produto.queue";

    private final ProdutoRepository produtoRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final Counter produtosSalvosCounter;
    private final Tracer tracer;

    public ProdutoServiceImpl(ProdutoRepository produtoRepository, OutboxEventRepository outboxEventRepository,
                              ObjectMapper objectMapper, MeterRegistry meterRegistry, Tracer tracer) {
        this.produtoRepository = produtoRepository;
        this.outboxEventRepository = outboxEventRepository;
        this.objectMapper = objectMapper;
        this.produtosSalvosCounter = Counter.builder("produtos.salvos.total")
                .description("Total de produtos salvos")
                .register(meterRegistry);
        this.tracer = tracer;
    }

    @Override
    public Produto findByCodigo(UUID codigo) {
        logger.debug("Buscando produto codigo={}", codigo);
        return produtoRepository.findById(codigo).orElseThrow();
    }

    @Override
    public List<Produto> findAll() {
        logger.debug("Listando produtos");
        return produtoRepository.findAll();
    }

    @Override
    @Transactional
    public void saveOrUpdate(Produto produto) {
        logger.info("Salvando produto codigo={}", produto.getCodigo());
        Produto saved = produtoRepository.save(produto);
        try {
            String payload = objectMapper.writeValueAsString(new ProdutoEventOutput(saved.getCodigo()));
            Span currentSpan = tracer.currentSpan();
            String traceId = currentSpan != null ? currentSpan.context().traceId() : null;
            String parentSpanId = currentSpan != null ? currentSpan.context().spanId() : null;
            Boolean traceSampled = currentSpan != null ? currentSpan.context().sampled() : null;

            outboxEventRepository.save(new OutboxEvent(
                    saved.getCodigo().toString(),
                    PRODUTO,
                    QUEUE,
                    payload,
                    traceId,
                    parentSpanId,
                    traceSampled
            ));
            produtosSalvosCounter.increment();
            logger.info("Evento outbox criado codigo={} queue={} traceId={}", saved.getCodigo(), QUEUE, traceId);
        } catch (JsonProcessingException e) {
            logger.error("Erro ao serializar produto para outbox codigo={}", saved.getCodigo(), e);
            throw new RuntimeException(e);
        }
    }

    @Override
    @Transactional
    public void deleteByCodigo(UUID codigo) {
        logger.warn("Removendo produto codigo={}", codigo);
        produtoRepository.deleteById(codigo);
    }
}
