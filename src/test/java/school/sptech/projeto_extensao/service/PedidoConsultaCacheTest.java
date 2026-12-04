package school.sptech.projeto_extensao.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import school.sptech.projeto_extensao.Config.CacheTestConfig;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.model.Pedido;
import school.sptech.projeto_extensao.repository.PedidoRepository;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CacheTestConfig.class, PedidoConsultaCacheTest.Config.class})
class PedidoConsultaCacheTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {
        @Bean
        PedidoRepository pedidoRepository() {
            return Mockito.mock(PedidoRepository.class);
        }

        @Bean
        PedidoListaCacheService pedidoListaCacheService(PedidoRepository pedidoRepository) {
            return new PedidoListaCacheService(pedidoRepository);
        }

        @Bean
        PedidoConsultaService pedidoConsultaService(
                PedidoRepository pedidoRepository,
                PedidoListaCacheService pedidoListaCacheService
        ) {
            return new PedidoConsultaService(pedidoRepository, pedidoListaCacheService);
        }
    }

    @Autowired
    private PedidoConsultaService pedidoConsultaService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void limparCache() {
        cacheManager.getCacheNames().forEach(nome -> cacheManager.getCache(nome).clear());
        Mockito.reset(pedidoRepository);
        when(pedidoRepository.findEmAbertoByIsAtivoTrue(any(), any(Pageable.class))).thenAnswer(invocacao -> {
            Pageable pageable = invocacao.getArgument(1);
            Pedido pedido = new Pedido();
            pedido.setId(1);
            pedido.setProduto("Bolo de Chocolate");
            return new PageImpl<>(List.of(pedido), pageable, 1);
        });
    }

    @Test
    @DisplayName("Deve reutilizar a listagem padrão")
    void deveReutilizarListagemPadrao() {
        Page<PedidoResponseDto> primeiro = pedidoConsultaService.listarPedidosPadrao();
        Page<PedidoResponseDto> segundo = pedidoConsultaService.listarPedidosPadrao();

        assertEquals(primeiro.getContent(), segundo.getContent());
        assertEquals(primeiro.getTotalElements(), segundo.getTotalElements());
        assertEquals("Bolo de Chocolate", primeiro.getContent().get(0).getProduto());
        verify(pedidoRepository, times(1)).findEmAbertoByIsAtivoTrue(any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Deve usar paginação padrão na consulta cacheada")
    void deveUsarPaginacaoPadraoNaConsultaCacheada() {
        pedidoConsultaService.listarPedidosPadrao();

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(pedidoRepository).findEmAbertoByIsAtivoTrue(any(), captor.capture());
        Pageable pageable = captor.getValue();
        assertEquals(0, pageable.getPageNumber());
        assertEquals(10, pageable.getPageSize());
        assertEquals(Sort.by(Sort.Direction.ASC, "dataPedido"), pageable.getSort());
    }

    @Test
    @DisplayName("Deve consultar o banco em paginação diferente da padrão")
    void deveConsultarBancoEmPaginacaoDiferente() {
        pedidoConsultaService.listarPedidosPadrao();
        pedidoConsultaService.listarPedidos(PageRequest.of(1, 10, Sort.by(Sort.Direction.ASC, "dataPedido")));

        verify(pedidoRepository, times(2)).findEmAbertoByIsAtivoTrue(any(), any(Pageable.class));
        assertNotNull(cacheManager.getCache("pedidos").get("padrao"));
    }

    @Test
    @DisplayName("Deve renovar a listagem após expiração do cache")
    void deveRenovarListagemAposExpiracaoDoCache() throws InterruptedException {
        pedidoConsultaService.listarPedidosPadrao();
        Thread.sleep(1100);
        pedidoConsultaService.listarPedidosPadrao();

        verify(pedidoRepository, times(2)).findEmAbertoByIsAtivoTrue(any(), any(Pageable.class));
    }
}
