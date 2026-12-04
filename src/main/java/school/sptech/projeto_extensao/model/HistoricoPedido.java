package school.sptech.projeto_extensao.model;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Schema(description = "Representa uma atualização antiga de um pedido do sistema")
@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class HistoricoPedido {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "id_pedido")
    private Pedido idPedido;

    @ManyToOne
    @JoinColumn(name = "id_cliente")
    private Cliente idCliente;

    @ManyToOne
    @JoinColumn(name = "status_entrega")
    private Entrega statusEntrega;

    @ManyToOne
    @JoinColumn(name = "status_pagamento")
    private Pagamento statusPagamento;

    private LocalDateTime dataCriacao;

    @ManyToOne
    @JoinColumn(name = "status_producao")
    private Producao statusProducao;

    public HistoricoPedido(Integer id, Pedido idPedido, Cliente idCliente, Entrega statusEntrega,
                           Pagamento statusPagamento, LocalDateTime dataCriacao) {
        this.id = id;
        this.idPedido = idPedido;
        this.idCliente = idCliente;
        this.statusEntrega = statusEntrega;
        this.statusPagamento = statusPagamento;
        this.dataCriacao = dataCriacao;
    }
}
