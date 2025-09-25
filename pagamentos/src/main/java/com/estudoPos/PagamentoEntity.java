package com.estudoPos;

import io.quarkus.hibernate.reactive.panache.PanacheEntity;
import io.quarkus.hibernate.reactive.panache.PanacheEntityBase;
import io.smallrye.mutiny.Uni;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "Pagamento")
public class PagamentoEntity extends PanacheEntityBase {

    @Id
    @GeneratedValue( strategy = GenerationType.IDENTITY)
    public Long id;

    public BigDecimal valor;

    @Enumerated(EnumType.STRING)
    public StatusPagamento status;

    public Long pedidoId;

    public static Uni<PagamentoEntity> findByPedidoId(Long pedidoId){
        return find("pedidoId",  pedidoId).firstResult();
    }

    @Override
    public String toString() {
        return "PagamentoEntity{" +
                "valor=" + valor +
                ", status=" + status +
                ", pedidoId=" + pedidoId +
                ", id=" + id +
                '}';
    }
}
