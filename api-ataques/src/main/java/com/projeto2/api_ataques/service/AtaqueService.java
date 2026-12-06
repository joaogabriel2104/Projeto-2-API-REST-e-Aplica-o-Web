package com.projeto2.api_ataques.service;

import com.projeto2.api_ataques.dto.AtaqueFiltro;
import com.projeto2.api_ataques.dto.AtaqueRequest;
import com.projeto2.api_ataques.model.AtaqueCibernetico;
import com.projeto2.api_ataques.repository.AtaqueRepository;
import com.projeto2.api_ataques.repository.AtaqueSpecifications;
import com.projeto2.api_ataques.repository.EstatisticaPorTipo;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class AtaqueService {
    private final AtaqueRepository repository;
    private final JdbcTemplate jdbcTemplate;

    public AtaqueService(AtaqueRepository repository, JdbcTemplate jdbcTemplate) {
        this.repository = repository;
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional(readOnly = true)
    public AtaqueCibernetico buscarPorId(Long id) {
        if (estaExcluido(id)) {
            throw naoEncontrado();
        }

        return repository.findById(id).orElseThrow(this::naoEncontrado);
    }

    @Transactional(readOnly = true)
    public Page<AtaqueCibernetico> buscarComFiltros(AtaqueFiltro filtro, Pageable pageable) {
        if (filtro.minAnomalyScore() != null && filtro.maxAnomalyScore() != null
                && filtro.minAnomalyScore() > filtro.maxAnomalyScore()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A pontuação mínima excede a máxima");
        }
        if (filtro.timestampFrom() != null && filtro.timestampTo() != null
                && filtro.timestampFrom().isAfter(filtro.timestampTo())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "O início do período excede o fim");
        }

        return repository.findAll(AtaqueSpecifications.comFiltros(filtro), pageable);
    }

    @Transactional(readOnly = true)
    public List<EstatisticaPorTipo> contarPorTipoDeAtaque() {
        return repository.contarPorTipoDeAtaque();
    }

    @Transactional
    public AtaqueCibernetico criar(AtaqueRequest request) {
        return repository.save(request.toEntity());
    }

    @Transactional
    public AtaqueCibernetico atualizar(Long id, AtaqueRequest request) {
        AtaqueCibernetico ataque = buscarPorId(id);
        request.applyTo(ataque);
        return repository.save(ataque);
    }

    @Transactional
    public void excluirLogicamente(Long id) {
        buscarPorId(id);
        jdbcTemplate.update(
                "INSERT INTO api_ataques_exclusoes (ataque_id) VALUES (?) ON CONFLICT (ataque_id) DO NOTHING",
                id);
    }

    private boolean estaExcluido(Long id) {
        Boolean excluido = jdbcTemplate.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM api_ataques_exclusoes WHERE ataque_id = ?)",
                Boolean.class,
                id);
        return Boolean.TRUE.equals(excluido);
    }

    private ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Ataque não encontrado");
    }
}