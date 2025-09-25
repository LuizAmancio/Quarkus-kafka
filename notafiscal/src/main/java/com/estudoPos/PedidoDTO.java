package com.estudoPos;

import java.time.LocalDateTime;

public class PedidoDTO {
    public Long id;

    public LocalDateTime dataHora;

    public String status;

    public ClienteDTO cliente;
}
