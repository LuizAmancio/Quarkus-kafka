package com.estudoPos;

import com.estudoPos.dto.EnumStatusPagamento;
import com.estudoPos.dto.PedidoPagamentoDTO;
import com.estudoPos.entity.Pedido;
import com.estudoPos.events.PagamentoSolicitadoEvent;
import com.estudoPos.service.PedidoService;
import io.quarkus.hibernate.reactive.panache.Panache;
import io.quarkus.panache.common.Parameters;
import io.smallrye.mutiny.Uni;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;

import java.util.List;

@Path("/pedidos")
public class PedidoResource {
    @Inject
    private PedidoService service;

    @Inject
    @Channel("pagamentosSolicitados")
    Emitter<PagamentoSolicitadoEvent> emitter;

    @GET
    public Uni<List<Pedido>> listAllPedidos() {
        return Pedido.find("SELECT DISTINCT p FROM Pedido p LEFT JOIN FETCH p.itensPedido").list();
    }

    @GET
    @Path("/{id}")
    public Uni<Pedido> listPedidosById(Long id) {
        return Pedido.find("FROM Pedido p LEFT JOIN FETCH p.itensPedido WHERE p.id = :id", Parameters.with("id", id))
                .firstResult();
    }

    @PUT
    @Path("/{id}/confirmar-pagamento")
    public Uni<Response> pagarPedido(Long id, @RequestBody PedidoPagamentoDTO pedidoPago) {
        return service.confirmarPagamento(id,pedidoPago).onItem().ifNotNull()
                .transform(p -> {
                    if(p.statusPagamento.equals(EnumStatusPagamento.PROCESSANDO)){
                        PagamentoSolicitadoEvent event = new PagamentoSolicitadoEvent(p.pedidoId,p.metodoPagamento,p.valorPago,p.dataPagamento,p.descricaoPagamento);
                        emitter.send(event);

                        return Response.ok(p).build();
                    }
                    return Response.status(Response.Status.PRECONDITION_FAILED).entity(p).build();
                });
    }
}
