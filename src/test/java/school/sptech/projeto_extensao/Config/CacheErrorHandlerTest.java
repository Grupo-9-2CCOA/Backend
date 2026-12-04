package school.sptech.projeto_extensao.Config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.model.Pedido;
import school.sptech.projeto_extensao.repository.PedidoRepository;
import school.sptech.projeto_extensao.service.PedidoConsultaService;
import school.sptech.projeto_extensao.service.PedidoListaCacheService;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = CacheErrorHandlerTest.Config.class)
class CacheErrorHandlerTest {

    @TestConfiguration(proxyBeanMethods = false)
    @EnableCaching
    static class Config implements CachingConfigurer {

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

        @Bean
        public CacheManager cacheManager() {
            Cache cache = Mockito.mock(Cache.class);
            when(cache.getName()).thenReturn("pedidos");
            when(cache.get(any())).thenThrow(new RuntimeException("Redis indisponível"));
            doThrow(new RuntimeException("Redis indisponível")).when(cache).put(any(), any());

            CacheManager cacheManager = Mockito.mock(CacheManager.class);
            when(cacheManager.getCache("pedidos")).thenReturn(cache);
            when(cacheManager.getCacheNames()).thenReturn(Set.of("pedidos"));
            return cacheManager;
        }

        @Override
        public CacheErrorHandler errorHandler() {
            return new RedisCacheErrorHandler();
        }
    }

    @Autowired
    private PedidoConsultaService pedidoConsultaService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Test
    @DisplayName("Deve consultar o banco quando o cache estiver indisponível")
    void deveConsultarBancoQuandoCacheEstiverIndisponivel() {
        Pedido pedido = new Pedido();
        pedido.setId(1);
        pedido.setProduto("Bolo");
        when(pedidoRepository.findEmAbertoByIsAtivoTrue(any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(pedido)));

        Page<PedidoResponseDto> resultado = pedidoConsultaService.listarPedidosPadrao();

        assertNotNull(resultado);
        assertEquals(1, resultado.getContent().size());
        verify(pedidoRepository).findEmAbertoByIsAtivoTrue(any(), any(Pageable.class));
    }
}
