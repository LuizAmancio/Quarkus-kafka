package com.estudoPos;

import io.quarkus.hibernate.reactive.panache.Panache;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import java.util.List;

@Path("/pagamentos")
public class PagamentoResource {


    @Inject
    @Channel("pagamentosConfirmados")
    Emitter<PagamentoConfirmadoEvent> emitter;


    @GET
    public Uni<List<PagamentoEntity>> listAllPagamentos(){
        return PagamentoEntity.listAll();
    }

    @GET
    @Path("/{id}")public Uni<PagamentoEntity> getPagamentoById(@PathParam("id") long id){
        return PagamentoEntity.findById(id);
    }

    @PUT
    @Path("/{id}")
    public Uni<PagamentoEntity> confirmarPagamento(@PathParam("id") long id){
        return Panache.withTransaction(() ->
                PagamentoEntity.<PagamentoEntity>findById(id)
                        .onItem().ifNotNull().invoke(pagamento -> {
                            pagamento.status = StatusPagamento.CONFIRMADO;

                            // produzir a mensagem de pagaento confirmado para o Kafka
                                PagamentoConfirmadoEvent event = new PagamentoConfirmadoEvent(pagamento.id, pagamento.pedidoId, pagamento.valor);
                                emitter.send(event);
                        }));
    }
}
