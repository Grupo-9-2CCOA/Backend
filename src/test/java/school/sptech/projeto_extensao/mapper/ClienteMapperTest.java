package school.sptech.projeto_extensao.mapper;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.projeto_extensao.dto.cliente.ClienteRequestDto;
import school.sptech.projeto_extensao.model.Cliente;

class ClienteMapperTest {

    @Test
    @DisplayName("CPF nulo continua nulo")
    void testaToEntityComCpfNulo() {
        Cliente cliente = ClienteMapper.toEntity(new ClienteRequestDto("Ana", null, "11999990001", null));

        Assertions.assertNull(cliente.getCpf());
        Assertions.assertEquals("Ana", cliente.getNome());
    }

    @Test
    @DisplayName("CPF vazio ou só com espaços vira nulo")
    void testaToEntityComCpfVazio() {
        Assertions.assertNull(ClienteMapper.toEntity(new ClienteRequestDto("Ana", "", "11999990001", null)).getCpf());
        Assertions.assertNull(ClienteMapper.toEntity(new ClienteRequestDto("Ana", "   ", "11999990001", null)).getCpf());
    }

    @Test
    @DisplayName("CPF preenchido é mantido sem espaços nas pontas")
    void testaToEntityComCpfPreenchido() {
        Cliente cliente = ClienteMapper.toEntity(new ClienteRequestDto("Ana", " 11122233344 ", "11999990001", null));

        Assertions.assertEquals("11122233344", cliente.getCpf());
    }

    @Test
    @DisplayName("CPF com máscara é salvo só com os números")
    void testaToEntityComCpfFormatado() {
        Cliente cliente = ClienteMapper.toEntity(new ClienteRequestDto("Ana", "529.982.247-25", "11999990001", null));

        Assertions.assertEquals("52998224725", cliente.getCpf());
    }
}
