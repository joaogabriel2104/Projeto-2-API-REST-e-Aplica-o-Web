package com.projeto2.api_ataques.controller;

import com.projeto2.api_ataques.dto.AtaqueFiltro;
import com.projeto2.api_ataques.dto.AtaqueRequest;
import com.projeto2.api_ataques.dto.PaginaResposta;
import com.projeto2.api_ataques.model.AtaqueCibernetico;
import com.projeto2.api_ataques.repository.EstatisticaPorTipo;
import com.projeto2.api_ataques.service.AtaqueService;
import com.projeto2.api_ataques.service.RelatorioService;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {
    private final AtaqueService service;
    private final RelatorioService relatorioService;

    public AtaqueController(AtaqueService service, RelatorioService relatorioService) {
        this.service = service;
        this.relatorioService = relatorioService;
    }

    @GetMapping
    public PaginaResposta<AtaqueCibernetico> buscarComFiltros(
            @RequestParam(name = "attackType", required = false) String attackType,
            @RequestParam(name = "protocol", required = false) String protocol,
            @RequestParam(name = "severityLevel", required = false) String severityLevel,
            @RequestParam(name = "actionTaken", required = false) String actionTaken,
            @RequestParam(name = "sourceIpAddress", required = false) String sourceIpAddress,
            @RequestParam(name = "destinationIpAddress", required = false) String destinationIpAddress,
            @RequestParam(name = "minAnomalyScore", required = false) Double minAnomalyScore,
            @RequestParam(name = "maxAnomalyScore", required = false) Double maxAnomalyScore,
            @RequestParam(name = "timestampFrom", required = false) LocalDateTime timestampFrom,
            @RequestParam(name = "timestampTo", required = false) LocalDateTime timestampTo,
            @PageableDefault(size = 20, sort = "id", direction = Sort.Direction.ASC) Pageable pageable) {
        AtaqueFiltro filtro = new AtaqueFiltro(
                attackType,
                protocol,
                severityLevel,
                actionTaken,
                sourceIpAddress,
                destinationIpAddress,
                minAnomalyScore,
                maxAnomalyScore,
                timestampFrom,
                timestampTo);
        Page<AtaqueCibernetico> pagina = service.buscarComFiltros(filtro, pageable);
        return new PaginaResposta<>(
                pagina.getContent(),
                pagina.getNumber(),
                pagina.getSize(),
                pagina.getTotalElements(),
                pagina.getTotalPages(),
                pagina.isFirst(),
                pagina.isLast());
    }

    @GetMapping("/admin/acesso")
    public Map<String, String> verificarAcessoAdministrador() {
        return Map.of("role", "ADMIN");
    }

    @GetMapping("/estatisticas/tipos")
    public List<EstatisticaPorTipo> estatisticasPorTipo() {
        return service.contarPorTipoDeAtaque();
    }

    @GetMapping(value = "/relatorios/por-tipo", produces = "text/csv")
    public CompletableFuture<ResponseEntity<byte[]>> gerarRelatorioPorTipo() {
        return relatorioService.gerarRelatorioPorTipo()
                .thenApply(conteudo -> ResponseEntity.ok()
                        .header(
                                HttpHeaders.CONTENT_DISPOSITION,
                                "attachment; filename=\"relatorio-ataques-por-tipo.csv\"")
                        .contentType(new MediaType("text", "csv"))
                        .body(conteudo));
    }

    @GetMapping("/{id}")
    public AtaqueCibernetico buscarPorId(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AtaqueCibernetico criar(@RequestBody AtaqueRequest request) {
        return service.criar(request);
    }

    @PutMapping("/{id}")
    public AtaqueCibernetico atualizar(@PathVariable Long id, @RequestBody AtaqueRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluirLogicamente(@PathVariable Long id) {
        service.excluirLogicamente(id);
    }
}
