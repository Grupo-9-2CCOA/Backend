package school.sptech.projeto_extensao.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.dto.pedido.PedidosPadraoCacheDto;
import school.sptech.projeto_extensao.mapper.PedidoMapper;
import school.sptech.projeto_extensao.repository.PedidoRepository;

@Service
public class PedidoListaCacheService {

    private final PedidoRepository pedidoRepository;

    public PedidoListaCacheService(PedidoRepository pedidoRepository) {
        this.pedidoRepository = pedidoRepository;
    }

    @Cacheable(cacheNames = "pedidos", key = "'padrao'")
    @Transactional(readOnly = true)
    public PedidosPadraoCacheDto buscarPadrao() {
        Page<PedidoResponseDto> pagina = PedidoMapper.toDto(
                pedidoRepository.findEmAbertoByIsAtivoTrue(
                        PedidoConsultaService.ENTREGAS_FINAIS_IDS,
                        PedidoConsultaService.PADRAO_PAGEABLE
                )
        );
        return new PedidosPadraoCacheDto(pagina.getContent(), pagina.getTotalElements());
    }
}
