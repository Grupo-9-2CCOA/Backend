package school.sptech.projeto_extensao.repository;

import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import school.sptech.projeto_extensao.model.Cliente;
import school.sptech.projeto_extensao.model.Pedido;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Integer> {

    List<Pedido> findAllByDataCriacaoBetweenOrderByDataCriacaoDesc(LocalDateTime dataInicio, LocalDateTime dataFim);

    List<Pedido> findAllByDataCriacaoBetween(LocalDateTime dataInicio, LocalDateTime dataFim);

    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.isAtivo = false AND p.dataModificacao BETWEEN :dataInicio AND :dataFim")
    Integer countPedidosCanceladosByDataModificacaoBetween(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.isReagendado = true AND p.dataCriacao BETWEEN :dataInicio AND :dataFim")
    Integer countPedidosReagendadosByDataCriacaoBetween(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COUNT(DISTINCT p.cliente.id) FROM Pedido p WHERE p.dataCriacao BETWEEN :dataInicio AND :dataFim " +
            "AND (SELECT COUNT(p2) FROM Pedido p2 WHERE p2.cliente.id = p.cliente.id AND p2.dataCriacao BETWEEN :dataInicio AND :dataFim) >= :minimoPedidos")
    Integer countClientesFidelizadosComPedidoNoPeriodo(@Param("dataInicio") LocalDateTime dataInicio,
                                                       @Param("dataFim") LocalDateTime dataFim,
                                                       @Param("minimoPedidos") Integer minimoPedidos);

    @Query("SELECT COUNT(DISTINCT p.cliente.id) FROM Pedido p WHERE p.dataCriacao BETWEEN :dataInicio AND :dataFim " +
            "AND (SELECT COUNT(p2) FROM Pedido p2 WHERE p2.cliente.id = p.cliente.id AND p2.dataCriacao BETWEEN :dataInicio AND :dataFim) < :minimoPedidos")
    Integer countClientesNaoFidelizadosComPedidoNoPeriodo(@Param("dataInicio") LocalDateTime dataInicio,
                                                          @Param("dataFim") LocalDateTime dataFim,
                                                          @Param("minimoPedidos") Integer minimoPedidos);

    @Query("SELECT COUNT(DISTINCT p.cliente.id) FROM Pedido p WHERE p.dataCriacao BETWEEN :dataInicio AND :dataFim " +
            "AND (SELECT COUNT(p2) FROM Pedido p2 WHERE p2.cliente.id = p.cliente.id) = 1")
    Integer countClientesNovosNoPeriodo(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT p FROM Pedido p WHERE p.isAtivo = false AND p.dataModificacao BETWEEN :dataInicio AND :dataFim ORDER BY p.dataModificacao DESC LIMIT 15")
    List<Pedido> findTop15CanceladosByDataModificacaoBetween(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT p FROM Pedido p WHERE p.isReagendado = true AND p.dataCriacao BETWEEN :dataInicio AND :dataFim ORDER BY p.dataCriacao DESC LIMIT 15")
    List<Pedido> findTop15ReagendadosByDataCriacaoBetween(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT DISTINCT p.cliente FROM Pedido p WHERE p.dataCriacao BETWEEN :dataInicio AND :dataFim")
    List<Cliente> findTop15ClientesComPedidoNoPeriodo(@Param("dataInicio") LocalDateTime dataInicio, @Param("dataFim") LocalDateTime dataFim);

    @Query("SELECT COUNT(p) FROM Pedido p WHERE p.cliente.id = :clienteId AND p.dataCriacao BETWEEN :dataInicio AND :dataFim")
    Integer countPedidosByClienteIdNoPeriodo(@Param("clienteId") Integer clienteId,
                                            @Param("dataInicio") LocalDateTime dataInicio,
                                            @Param("dataFim") LocalDateTime dataFim);

    @Modifying
    @Transactional
    @Query("UPDATE Pedido p SET p.isAtivo = false, p.dataModificacao = CURRENT_TIMESTAMP WHERE p.id = :id")
    int desativarPedido(@Param("id") Integer id);

    Page<Pedido> findAllByIsAtivoTrueAndDataPedidoBetween(LocalDateTime dataInicio, LocalDateTime dataFim, Pageable pageable);

    Page<Pedido> findAllByIsAtivoTrue(Pageable pageable);

    @Query("""
        SELECT p
        FROM Pedido p
        WHERE p.isAtivo = true
          AND (p.entrega IS NULL OR p.entrega.id NOT IN :entregasFinaisIds)
        """)
    Page<Pedido> findEmAbertoByIsAtivoTrue(
            @Param("entregasFinaisIds") List<Integer> entregasFinaisIds,
            Pageable pageable
    );

    @Query("""
        SELECT p
        FROM Pedido p
        WHERE p.isAtivo = true
          AND (:situacao = 'TODOS'
               OR (:situacao = 'EM_ABERTO' AND (p.entrega IS NULL OR p.entrega.id NOT IN :entregasFinaisIds))
               OR (:situacao = 'FINALIZADOS' AND p.entrega.id IN :entregasFinaisIds))
          AND (:producaoId IS NULL OR p.producao.id = :producaoId)
          AND (:pagamentoId IS NULL OR p.pagamento.id = :pagamentoId)
          AND (:dataInicio IS NULL OR p.dataPedido >= :dataInicio)
          AND (:dataFim IS NULL OR p.dataPedido <= :dataFim)
        """)
    Page<Pedido> findComFiltros(
            @Param("situacao") String situacao,
            @Param("entregasFinaisIds") List<Integer> entregasFinaisIds,
            @Param("producaoId") Integer producaoId,
            @Param("pagamentoId") Integer pagamentoId,
            @Param("dataInicio") LocalDateTime dataInicio,
            @Param("dataFim") LocalDateTime dataFim,
            Pageable pageable
    );

    Page<Pedido> findByEnderecoId(Integer enderecoId, Pageable pageable);

    @Query("""
        SELECT p.id
        FROM Pedido p
        WHERE p.endereco.id = :enderecoId
          AND (p.isAtivo IS NULL OR p.isAtivo = true)
          AND (p.entrega IS NULL OR p.entrega.id <> :entregueId)
        """)
    List<Integer> findIdsByEnderecoIdWithEntregaNot(
            @Param("enderecoId") Integer enderecoId,
            @Param("entregueId") Integer entregueId
    );

    @Query("""
        SELECT p.id
        FROM Pedido p
        WHERE p.endereco.id = :enderecoId
          AND (p.isAtivo IS NULL OR p.isAtivo = true)
          AND (p.entrega IS NULL OR p.entrega.id NOT IN :entregasFinaisIds)
        """)
    List<Integer> findIdsByEnderecoIdWithEntregaNotIn(
            @Param("enderecoId") Integer enderecoId,
            @Param("entregasFinaisIds") List<Integer> entregasFinaisIds
    );

    Pedido findByIdAndIsAtivoTrue(Integer id);
}
