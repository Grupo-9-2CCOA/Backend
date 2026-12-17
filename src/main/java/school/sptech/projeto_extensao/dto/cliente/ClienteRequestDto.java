package school.sptech.projeto_extensao.dto.cliente;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import school.sptech.projeto_extensao.dto.EnderecoRequestDto;
import school.sptech.projeto_extensao.validacao.Cpf;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ClienteRequestDto {
    @NotBlank
    @Schema(example = "Mônica Alencar", description = "Nome do cliente")
    private String nome;

    @Cpf
    @Schema(example = "52998224725", description = "CPF do cliente (opcional, 11 dígitos)")
    private String cpf;

    @NotBlank(message = "O celular não pode estar em branco.")
    @Pattern(regexp = "\\d{10,11}", message = "O celular deve ter DDD e conter 10 ou 11 números.")
    @Schema(example = "11912345678", description = "Celular com DDD, apenas números")
    private String telefone;

    private EnderecoRequestDto endereco;
}
