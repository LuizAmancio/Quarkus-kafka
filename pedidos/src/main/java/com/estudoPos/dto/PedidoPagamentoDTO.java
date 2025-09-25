package com.estudoPos.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class PedidoPagamentoDTO {
    public Long pedidoId;
    public String metodoPagamento;
    public BigDecimal valorPago;
    public OffsetDateTime dataPagamento;
    public String descricaoPagamento;

    public EnumStatusPagamento statusPagamento;

    public PedidoPagamentoDTO(Long pedidoId, String metodoPagamento, BigDecimal valorPago, OffsetDateTime dataPagamento, String descricaoPagamento, EnumStatusPagamento statusPagamento) {
        this.pedidoId = pedidoId;
        this.metodoPagamento = metodoPagamento;
        this.valorPago = valorPago;
        this.dataPagamento = dataPagamento;
        this.descricaoPagamento = descricaoPagamento;
        this.statusPagamento = statusPagamento;
    }
}
