package com.estudoPos.events;

import com.estudoPos.dto.EnumStatusPedido;
import com.estudoPos.entity.Pedido;
import io.quarkus.hibernate.reactive.panache.Panache;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.hibernate.reactive.mutiny.Mutiny;

import java.math.BigDecimal;

@ApplicationScoped
public class PagamentoConfirmadoConsumer {

    /*
        Ao tentar acessar o itensPedido erro de lazy loading, solução é usar Mutiny.fetch ou fazer a query com Fetch no meth find():
        .onItem().ifNotNull().call(pedido -> Mutiny.fetch(pedido.itensPedido))
                                    OU

        Pedido.find("FROM Pedido p JOIN FETCH p.itensPedido WHERE p.id = ?1", evento.pedidoId).firstResult()
     */
    @Incoming("pagamentosConfirmados") // nome do tópico
    public Uni<Void> consome(PagamentoConfirmadoEvent evento){
        return Panache.withTransaction(() ->
                    Pedido.<Pedido>findById(evento.pedidoId)
                            .onItem().ifNotNull().call(pedido -> Mutiny.fetch(pedido.itensPedido))
                                                  .invoke(pedido -> {

                                BigDecimal valorTotalPedido = pedido.itensPedido.stream()
                                                        .map(i -> i.precoUnitario.multiply(BigDecimal.valueOf(i.quantidade)))
                                                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                                if(valorTotalPedido.equals(evento.valor)){
                                    pedido.status = EnumStatusPedido.PAGO;
                                }else{
                                    pedido.status = EnumStatusPedido.FALHA_NO_PAGAMENTO;
                                }
                            })
                ).replaceWithVoid();
    }

}
