package com.estudoPos.entity;

import com.estudoPos.dto.EnumCategoriaCardapio;
import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

import java.math.BigDecimal;

@Entity
public class ItemCardapio extends PanacheEntity {

    public String nome;
    public String descricao;

    @Enumerated(EnumType.STRING)
    public EnumCategoriaCardapio categoria;

    public BigDecimal preco;
    public BigDecimal precoPromocional;
}
