package com.projeto2.api_ataques.controller;

import com.projeto2.api_ataques.model.AtaqueCibernetico;
import com.projeto2.api_ataques.repository.AtaqueRepository;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {
    private final AtaqueRepository repository;

    public AtaqueController(AtaqueRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/{id}")
    public AtaqueCibernetico buscarPorId(@PathVariable Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ataque não encontrado"));
    }
}
