package com.estudoPos;

public class NotaFiscalEvent {
    public Long pedidoId;
    public String notaFiscal;

    public NotaFiscalEvent(Long pedidoId, String notaFiscal) {
        this.pedidoId = pedidoId;
        this.notaFiscal = notaFiscal;
    }
}
