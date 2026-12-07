package com.equipe.Supermercado.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.equipe.Supermercado.model.Movimentacao;

/** Os métodos save() e findAll() já são fornecidos pelo JpaRepository. */
@Repository
public interface MovimentacaoRepository extends JpaRepository<Movimentacao, Long> {
}
