package com.estudoPos.service;

import com.estudoPos.dto.EnumStatusPagamento;
import com.estudoPos.dto.EnumStatusPedido;
import com.estudoPos.dto.PedidoPagamentoDTO;
import com.estudoPos.entity.Pedido;
import io.quarkus.hibernate.reactive.panache.Panache;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@ApplicationScoped
public class PedidoService {

    public Uni<PedidoPagamentoDTO> confirmarPagamento(Long pedidoId, PedidoPagamentoDTO pedidoPago) {
        return Panache.withTransaction(() ->
                buscarPedidoComItens(pedidoId)
                        .onItem().ifNotNull().transform(pedido -> {
                            BigDecimal valorTotalPedido = pedido.itensPedido.stream()
                                    .map(i -> i.itemCardapio.preco.multiply(BigDecimal.valueOf(i.quantidade)))
                                    .reduce(BigDecimal.ZERO, BigDecimal::add);

                            if (valorTotalPedido.equals(pedidoPago.valorPago)) {
                                pedido.status = EnumStatusPedido.PROCESSANDO_PAGAMENTO;
                            } else {
                                pedido.status = EnumStatusPedido.FALHA_NO_PAGAMENTO;
                            }

                            return new PedidoPagamentoDTO(
                                    pedido.id,
                                    pedidoPago.metodoPagamento,
                                    pedidoPago.valorPago,
                                    valorTotalPedido.equals(pedidoPago.valorPago) ? OffsetDateTime.now() : null,
                                    valorTotalPedido.equals(pedidoPago.valorPago)
                                            ? "Pagamento registrado, aguardando confirmação"
                                            : "Pagamento não efetuado. Motivo: Valor pago diferente do valor do pedido",
                                    valorTotalPedido.equals(pedidoPago.valorPago)
                                            ? EnumStatusPagamento.PROCESSANDO
                                            : EnumStatusPagamento.FALHA
                            );
                        })
        );
    }

    public Uni<Pedido> buscarPedidoComItens(Long pedidoId) {
       return Pedido.find("FROM Pedido p LEFT JOIN FETCH p.itensPedido WHERE p.id = :id", Parameters.with("id", pedidoId)).firstResult();
    }
}
