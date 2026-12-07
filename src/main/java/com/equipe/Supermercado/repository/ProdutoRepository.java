package com.equipe.Supermercado.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.equipe.Supermercado.model.Produto;

import jakarta.persistence.LockModeType;

@Repository
public interface ProdutoRepository extends JpaRepository<Produto, Long> {

    /** Busca um produto pelo código de barras (consultas e cadastro). */
    Optional<Produto> findByCodigoBarras(String codigoBarras);

    /**
     * Busca o produto bloqueando a linha no banco até o fim da transação.
     * Usado na venda para que duas vendas simultâneas não vendam além do estoque.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from Produto p where p.codigoBarras = :codigoBarras")
    Optional<Produto> buscarParaAtualizacao(@Param("codigoBarras") String codigoBarras);
}
