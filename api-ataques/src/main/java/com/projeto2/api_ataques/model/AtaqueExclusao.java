package com.projeto2.api_ataques.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.OffsetDateTime;

@Entity
@Table(name = "api_ataques_exclusoes")
public class AtaqueExclusao {
    @Id
    @Column(name = "ataque_id")
    private Long ataqueId;

    @Column(name = "excluido_em")
    private OffsetDateTime excluidoEm;

    protected AtaqueExclusao() {
    }
}