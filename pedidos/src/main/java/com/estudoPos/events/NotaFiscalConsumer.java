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
public class NotaFiscalConsumer {
    @Incoming("notaFiscal") // nome do tópico
    public Uni<Void> consome(NotaFiscalEvent evento){
        return Panache.withTransaction(() ->
                    Pedido.<Pedido>findById(evento.pedidoId)
                            .onItem().ifNotNull().call(pedido -> Mutiny.fetch(pedido.itensPedido))
                                                  .invoke(pedido -> {

                                pedido.status = EnumStatusPedido.CONFIRMADO;
                                pedido.notaFiscal = evento.notaFiscal;
                            })
                ).replaceWithVoid();
    }

}
