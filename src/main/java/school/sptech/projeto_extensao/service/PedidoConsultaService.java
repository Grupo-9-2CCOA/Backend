package school.sptech.projeto_extensao.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.dto.pedido.PedidosPadraoCacheDto;
import school.sptech.projeto_extensao.dto.pedido.SituacaoPedido;
import school.sptech.projeto_extensao.mapper.PedidoMapper;
import school.sptech.projeto_extensao.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class PedidoConsultaService {

    public static final Pageable PADRAO_PAGEABLE =
            PageRequest.of(0, 10, Sort.by(Sort.Direction.ASC, "dataPedido"));

    // 3 = Entregue, 5 = Retirado (IDs fixos do data.sql)
    static final List<Integer> ENTREGAS_FINAIS_IDS = List.of(3, 5);

    private final PedidoRepository pedidoRepository;
    private final PedidoListaCacheService pedidoListaCacheService;

    public PedidoConsultaService(
            PedidoRepository pedidoRepository,
            PedidoListaCacheService pedidoListaCacheService
    ) {
        this.pedidoRepository = pedidoRepository;
        this.pedidoListaCacheService = pedidoListaCacheService;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW, readOnly = true)
    public List<Integer> buscarPedidosIncompletosPorEndereco(Integer enderecoId) {
        return pedidoRepository.findIdsByEnderecoIdWithEntregaNotIn(enderecoId, ENTREGAS_FINAIS_IDS);
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponseDto> listarPedidos(Pageable pageable) {
        return PedidoMapper.toDto(pedidoRepository.findEmAbertoByIsAtivoTrue(ENTREGAS_FINAIS_IDS, pageable));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponseDto> listarPedidosFiltrados(
            SituacaoPedido situacao,
            Integer producaoId,
            Integer pagamentoId,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            Pageable pageable
    ) {
        return PedidoMapper.toDto(pedidoRepository.findComFiltros(
                situacao.name(), ENTREGAS_FINAIS_IDS, producaoId, pagamentoId, dataInicio, dataFim, pageable));
    }

    @Transactional(readOnly = true)
    public Page<PedidoResponseDto> listarPedidosPadrao() {
        PedidosPadraoCacheDto cacheado = pedidoListaCacheService.buscarPadrao();
        return new PageImpl<>(cacheado.getPedidos(), PADRAO_PAGEABLE, cacheado.getTotalElements());
    }
}
