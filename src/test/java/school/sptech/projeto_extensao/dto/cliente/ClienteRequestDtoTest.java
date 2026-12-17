package school.sptech.projeto_extensao.dto.cliente;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClienteRequestDtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void criarValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void fecharValidator() {
        factory.close();
    }

    private Set<ConstraintViolation<ClienteRequestDto>> validar(String cpf, String telefone) {
        return validator.validate(new ClienteRequestDto("Ana", cpf, telefone, null));
    }

    @Test
    @DisplayName("Cliente com celular válido e sem CPF passa na validação")
    void aceitaClienteSemCpf() {
        assertTrue(validar(null, "11912345678").isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"11912345678", "1132345678"})
    @DisplayName("Celular com DDD e 10 ou 11 números é aceito")
    void aceitaCelularValido(String telefone) {
        assertTrue(validar("52998224725", telefone).isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"912345678", "119123456789", "(11)91234-5678", "abc"})
    @DisplayName("Celular sem DDD, com máscara ou com tamanho errado é recusado")
    void recusaCelularInvalido(String telefone) {
        Set<ConstraintViolation<ClienteRequestDto>> erros = validar(null, telefone);

        assertEquals(1, erros.size());
        assertEquals("telefone", erros.iterator().next().getPropertyPath().toString());
    }

    @Test
    @DisplayName("CPF com dígito verificador errado é recusado")
    void recusaCpfInvalido() {
        Set<ConstraintViolation<ClienteRequestDto>> erros = validar("52998224724", "11912345678");

        assertEquals(1, erros.size());
        assertEquals("cpf", erros.iterator().next().getPropertyPath().toString());
        assertEquals("CPF inválido.", erros.iterator().next().getMessage());
    }
}
