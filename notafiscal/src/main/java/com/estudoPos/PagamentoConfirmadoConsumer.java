package com.estudoPos;

import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.PathParam;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@ApplicationScoped
public class PagamentoConfirmadoConsumer {

    @RestClient
    PedidoService pedidoService;

    @Inject
    @Channel("notaFiscal")
    Emitter<NotaFiscalEvent> emitter;

    @Incoming("pagamentosConfirmados")
    public Uni<Void> consume(PagamentoConfirmadoEvent evento) {
        return pedidoService.notaFiscal(evento.pedidoId, evento.valor)
                            .onItem()
                            .invoke(xml -> {
                                NotaFiscalEvent notaFiscal = new NotaFiscalEvent(evento.pedidoId, xml);
                                emitter.send(notaFiscal);
                            })
                .replaceWithVoid();

    }
}
