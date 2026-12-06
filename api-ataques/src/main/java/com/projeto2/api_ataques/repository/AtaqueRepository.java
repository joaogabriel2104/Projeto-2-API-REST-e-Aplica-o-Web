package com.projeto2.api_ataques.repository;

import com.projeto2.api_ataques.model.AtaqueCibernetico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface AtaqueRepository extends JpaRepository<AtaqueCibernetico, Long>, JpaSpecificationExecutor<AtaqueCibernetico> {
}