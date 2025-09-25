package com.estudoPos.events;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class PagamentoSolicitadoEvent {
    public Long pedidoId;
    public String metodoPagamento;
    public BigDecimal valorPago;
    public OffsetDateTime dataPagamento;
    public String descricaoPagamento;

    public PagamentoSolicitadoEvent(Long pedidoId, String metodoPagamento, BigDecimal valorPago, OffsetDateTime dataPagamento, String descricaoPagamento) {
        this.pedidoId = pedidoId;
        this.metodoPagamento = metodoPagamento;
        this.valorPago = valorPago;
        this.dataPagamento = dataPagamento;
        this.descricaoPagamento = descricaoPagamento;
    }
}
