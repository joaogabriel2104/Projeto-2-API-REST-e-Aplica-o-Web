package com.projeto2.api_ataques.controller;

import com.projeto2.api_ataques.dto.AtaqueRequest;
import com.projeto2.api_ataques.model.AtaqueCibernetico;
import com.projeto2.api_ataques.service.AtaqueService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ataques")
public class AtaqueController {
    private final AtaqueService service;

    public AtaqueController(AtaqueService service) {
        this.service = service;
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