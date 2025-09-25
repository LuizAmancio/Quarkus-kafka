package com.estudoPos;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class PagamentoSolicitadoEvent {
    public Long pedidoId;
    public String metodoPagamento;
    public BigDecimal valorPago;
    public OffsetDateTime dataPagamento;
    public String descricaoPagamento;
}
