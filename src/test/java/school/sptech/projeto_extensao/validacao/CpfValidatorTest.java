package school.sptech.projeto_extensao.validacao;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CpfValidatorTest {

    private final CpfValidator validator = new CpfValidator();

    @ParameterizedTest
    @ValueSource(strings = {"52998224725", "529.982.247-25", " 52998224725 ", "11144477735"})
    @DisplayName("CPF com dígitos verificadores corretos é aceito")
    void aceitaCpfValido(String cpf) {
        assertTrue(validator.isValid(cpf, null));
    }

    @Test
    @DisplayName("CPF é opcional: nulo ou vazio é aceito")
    void aceitaCpfAusente() {
        assertTrue(validator.isValid(null, null));
        assertTrue(validator.isValid("", null));
        assertTrue(validator.isValid("   ", null));
    }

    @ParameterizedTest
    @ValueSource(strings = {"52998224724", "52998224715", "11111111111", "00000000000", "5299822472", "529982247250", "529.982.24725", "abc", "111-222-333-44"})
    @DisplayName("CPF com dígito errado, repetido ou formato inválido é recusado")
    void recusaCpfInvalido(String cpf) {
        assertFalse(validator.isValid(cpf, null));
    }
}
