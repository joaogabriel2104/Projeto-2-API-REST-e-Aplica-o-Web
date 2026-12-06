package com.projeto2.api_ataques.service;

import com.projeto2.api_ataques.repository.AtaqueRepository;
import com.projeto2.api_ataques.repository.EstatisticaPorTipo;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CompletableFuture;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RelatorioService {
    private static final Logger logger = LoggerFactory.getLogger(RelatorioService.class);
    private final AtaqueRepository repository;

    public RelatorioService(AtaqueRepository repository) {
        this.repository = repository;
    }

    @Async("relatorioExecutor")
    @Transactional(readOnly = true)
    public CompletableFuture<byte[]> gerarRelatorioPorTipo() {
        logger.info("Gerando relatório por tipo na thread {}", Thread.currentThread().getName());

        StringBuilder csv = new StringBuilder("\uFEFFattackType,total\n");
        for (EstatisticaPorTipo estatistica : repository.contarPorTipoDeAtaque()) {
            csv.append(campoCsv(estatistica.getAttackType()))
                    .append(',')
                    .append(estatistica.getTotal())
                    .append('\n');
        }

        return CompletableFuture.completedFuture(csv.toString().getBytes(StandardCharsets.UTF_8));
    }

    private String campoCsv(String valor) {
        if (valor == null) {
            return "";
        }
        return "\"" + valor.replace("\"", "\"\"") + "\"";
    }
}