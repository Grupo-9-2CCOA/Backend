package school.sptech.projeto_extensao.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import school.sptech.projeto_extensao.Config.CacheTestConfig;
import school.sptech.projeto_extensao.dto.RelatorioDto;
import school.sptech.projeto_extensao.dto.pedido.PeriodoFiltroDto;
import school.sptech.projeto_extensao.repository.PedidoRepository;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CacheTestConfig.class, RelatorioCacheTest.Config.class})
class RelatorioCacheTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {
        @Bean
        PedidoRepository pedidoRepository() {
            return Mockito.mock(PedidoRepository.class);
        }

        @Bean
        RelatorioService relatorioService(PedidoRepository pedidoRepository) {
            return new RelatorioService(pedidoRepository);
        }
    }

    @Autowired
    private RelatorioService relatorioService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void limparCache() {
        cacheManager.getCacheNames().forEach(nome -> cacheManager.getCache(nome).clear());
        Mockito.reset(pedidoRepository);
        configurarRepositorio();
    }

    @Test
    @DisplayName("Deve reutilizar relatório com os mesmos filtros")
    void deveReutilizarRelatorioComMesmosFiltros() {
        PeriodoFiltroDto filtro = filtro("2026-01-01T00:00:00-03:00", "2026-01-31T23:59:59-03:00", 2);

        RelatorioDto primeiro = relatorioService.relatorioVendas(filtro);
        RelatorioDto segundo = relatorioService.relatorioVendas(filtro);

        assertSame(primeiro, segundo);
        assertTrue(primeiro instanceof RelatorioDto);
        verify(pedidoRepository, times(1))
                .findAllByDataCriacaoBetweenOrderByDataCriacaoDesc(any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Deve consultar o banco com filtros diferentes")
    void deveConsultarBancoComFiltrosDiferentes() {
        PeriodoFiltroDto primeiroFiltro = filtro("2026-01-01T00:00:00-03:00", "2026-01-31T23:59:59-03:00", 2);
        PeriodoFiltroDto segundoFiltro = filtro("2026-01-01T00:00:00-03:00", "2026-01-31T23:59:59-03:00", 3);

        relatorioService.relatorioVendas(primeiroFiltro);
        relatorioService.relatorioVendas(segundoFiltro);

        Cache cache = cacheManager.getCache("relatorio");
        assertNotNull(cache.get(chave(primeiroFiltro)));
        assertNotNull(cache.get(chave(segundoFiltro)));
        verify(pedidoRepository, times(2))
                .findAllByDataCriacaoBetweenOrderByDataCriacaoDesc(any(LocalDateTime.class), any(LocalDateTime.class));
    }

    @Test
    @DisplayName("Deve renovar relatório após expiração do cache")
    void deveRenovarRelatorioAposExpiracaoDoCache() throws InterruptedException {
        PeriodoFiltroDto filtro = filtro("2026-01-01T00:00:00-03:00", "2026-01-31T23:59:59-03:00", 2);

        relatorioService.relatorioVendas(filtro);
        Thread.sleep(1100);
        relatorioService.relatorioVendas(filtro);

        verify(pedidoRepository, times(2))
                .findAllByDataCriacaoBetweenOrderByDataCriacaoDesc(any(LocalDateTime.class), any(LocalDateTime.class));
    }

    private PeriodoFiltroDto filtro(String inicio, String fim, Integer minimo) {
        return new PeriodoFiltroDto(OffsetDateTime.parse(inicio), OffsetDateTime.parse(fim), minimo);
    }

    private String chave(PeriodoFiltroDto filtro) {
        return filtro.getDataInicio() + "|" + filtro.getDataFim() + "|" + filtro.getMinimoPedidosFidelizacao();
    }

    private void configurarRepositorio() {
        when(pedidoRepository.findAllByDataCriacaoBetweenOrderByDataCriacaoDesc(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(pedidoRepository.findAllByDataCriacaoBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(Collections.emptyList());
        when(pedidoRepository.countPedidosCanceladosByDataModificacaoBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0);
        when(pedidoRepository.countPedidosReagendadosByDataCriacaoBetween(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0);
        when(pedidoRepository.countClientesFidelizadosComPedidoNoPeriodo(any(LocalDateTime.class), any(LocalDateTime.class), anyInt()))
                .thenReturn(0);
        when(pedidoRepository.countClientesNaoFidelizadosComPedidoNoPeriodo(any(LocalDateTime.class), any(LocalDateTime.class), anyInt()))
                .thenReturn(0);
        when(pedidoRepository.countClientesNovosNoPeriodo(any(LocalDateTime.class), any(LocalDateTime.class)))
                .thenReturn(0);
    }
}
