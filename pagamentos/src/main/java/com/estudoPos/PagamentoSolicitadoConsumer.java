package com.estudoPos;

import io.quarkus.hibernate.reactive.panache.Panache;
import io.smallrye.mutiny.Uni;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.reactive.messaging.Channel;
import org.eclipse.microprofile.reactive.messaging.Emitter;
import org.eclipse.microprofile.reactive.messaging.Incoming;

@ApplicationScoped
public class PagamentoSolicitadoConsumer {

    @Inject
    @Channel("pagamentosConfirmados")
    Emitter<PagamentoConfirmadoEvent> emitter;

    @Incoming("pagamentosSolicitados")
    public Uni<Void> consumeAlternative(PagamentoSolicitadoEvent evento) {
        return Panache.withTransaction(() -> {
            return PagamentoEntity.findByPedidoId(evento.pedidoId)
                    .onItem().transformToUni(pagamentoExistente -> {

                        if (pagamentoExistente != null) {
                            return atualizarPagamentoExistente(pagamentoExistente);
                        } else {
                            return criarNovoPagamento(evento);
                        }
                    })
                    .onItem().invoke(this::enviarEventoConfirmacao);
        }).replaceWithVoid();
    }

    private Uni<PagamentoEntity> atualizarPagamentoExistente(PagamentoEntity pagamento) {
        pagamento.status = StatusPagamento.CONFIRMADO;
        // Como o objeto já está gerenciado pela transação,
        // não precisa chamar persist() novamente
        return Uni.createFrom().item(pagamento);
    }

    private Uni<PagamentoEntity> criarNovoPagamento(PagamentoSolicitadoEvent evento) {
        PagamentoEntity novo = new PagamentoEntity();
        novo.pedidoId = evento.pedidoId;
        novo.valor = evento.valorPago;
        novo.status = StatusPagamento.CONFIRMADO;
        return novo.persist();
    }

    private void enviarEventoConfirmacao(PagamentoEntity pagamento) {
        PagamentoConfirmadoEvent event = new PagamentoConfirmadoEvent(
                pagamento.id,
                pagamento.pedidoId,
                pagamento.valor
        );
        emitter.send(event);
    }
}
