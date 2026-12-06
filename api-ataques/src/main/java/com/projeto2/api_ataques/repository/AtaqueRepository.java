package com.projeto2.api_ataques.repository;

import com.projeto2.api_ataques.model.AtaqueCibernetico;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {
    @Query(value = """
            SELECT ac.attack_type AS "attackType", COUNT(*) AS total
            FROM ataques_ciberneticos ac
            WHERE NOT EXISTS (
                SELECT 1
                FROM api_ataques_exclusoes ae
                WHERE ae.ataque_id = ac.id
            )
            GROUP BY ac.attack_type
            ORDER BY total DESC
            """, nativeQuery = true)
    List<EstatisticaPorTipo> contarPorTipoDeAtaque();
}