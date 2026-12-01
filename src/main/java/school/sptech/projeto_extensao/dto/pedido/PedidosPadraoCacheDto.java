package school.sptech.projeto_extensao.dto.pedido;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PedidosPadraoCacheDto {

    private List<PedidoResponseDto> pedidos;
    private long totalElements;
}
