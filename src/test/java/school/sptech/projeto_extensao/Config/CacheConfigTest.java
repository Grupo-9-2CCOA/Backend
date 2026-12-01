package school.sptech.projeto_extensao.Config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.dto.pedido.PedidosPadraoCacheDto;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class CacheConfigTest {

    @Test
    @DisplayName("Deve serializar e desserializar DTO com data")
    void deveSerializarEDesserializarDtoComData() {
        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(CacheConfig.criarObjectMapperCache());
        PedidoResponseDto esperado = new PedidoResponseDto(
                1, "Bolo", "Grande", 80.0, true,
                LocalDateTime.of(2026, 10, 1, 15, 38, 13),
                null, null, null, null, null
        );

        Object atual = serializer.deserialize(serializer.serialize(esperado));

        PedidoResponseDto dto = assertInstanceOf(PedidoResponseDto.class, atual);
        assertEquals(esperado.getDataPedido(), dto.getDataPedido());
    }

    @Test
    @DisplayName("Deve serializar e desserializar DTO de cache da listagem")
    void deveSerializarEDesserializarCacheDtoDeListagem() {
        GenericJackson2JsonRedisSerializer serializer =
                new GenericJackson2JsonRedisSerializer(CacheConfig.criarObjectMapperCache());
        PedidoResponseDto pedido = new PedidoResponseDto(
                1, "Bolo", "Grande", 80.0, true,
                LocalDateTime.of(2026, 10, 1, 15, 38, 13),
                null, null, null, null, null
        );
        PedidosPadraoCacheDto esperado = new PedidosPadraoCacheDto(List.of(pedido), 1);

        Object atual = serializer.deserialize(serializer.serialize(esperado));

        PedidosPadraoCacheDto cacheDto = assertInstanceOf(PedidosPadraoCacheDto.class, atual);
        assertEquals(1, cacheDto.getTotalElements());
        assertInstanceOf(PedidoResponseDto.class, cacheDto.getPedidos().get(0));
    }
}
