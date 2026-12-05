package school.sptech.projeto_extensao.mapper;

import org.springframework.data.domain.Page;
import school.sptech.projeto_extensao.dto.pedido.PedidoRequestDto;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.model.*;

import java.time.LocalDateTime;

public class PedidoMapper {
    public static Pedido toEntity(Integer id, PedidoRequestDto dto){
        if (dto == null){
            return null;
        }
        Pedido pedido = new Pedido(
                id,
                dto.getProduto(),
                dto.getDescricao(),
                dto.getValor(),
                dto.getIsAtivo() != null ? dto.getIsAtivo() : true,
                dto.getIsReagendado() != null ? dto.getIsReagendado() : false,
                dto.getDataPedido(),
                LocalDateTime.now(),
                dto.getEntrega(),
                dto.getPagamento(),
                dto.getCliente(),
                dto.getEndereco(),
                dto.getEventoGoogleCalendarId()
        );
        pedido.setProducao(dto.getProducao());
        return pedido;
    }

    public static Pedido toEntity(PedidoRequestDto dto){
        if (dto == null){
            return null;
        }
        Pedido pedido = new Pedido(
                dto.getProduto(),
                dto.getDescricao(),
                dto.getValor(),
                dto.getIsAtivo() != null ? dto.getIsAtivo() : true,
                dto.getDataPedido(),
                LocalDateTime.now(),
                dto.getEntrega(),
                dto.getPagamento(),
                dto.getCliente(),
                dto.getEndereco(),
                dto.getEventoGoogleCalendarId()
        );
        pedido.setProducao(dto.getProducao());
        return pedido;
    }

    public static PedidoResponseDto toDto(Pedido pedido){
        if (pedido == null){
            return null;
        }
        PedidoResponseDto dto = new PedidoResponseDto(
                pedido.getId(),
                pedido.getProduto(),
                pedido.getDescricao(),
                pedido.getValor(),
                pedido.getIsAtivo(),
                pedido.getDataPedido(),
                pedido.getEntrega(),
                pedido.getPagamento(),
                pedido.getCliente(),
                pedido.getEndereco()
        );
        dto.setProducao(pedido.getProducao());
        return dto;
    }

    public static Page<PedidoResponseDto> toDto(Page<Pedido> pedidos){
        if (pedidos == null){
            return null;
        }

        return pedidos.map(PedidoMapper::toDto);
    }

    public static HistoricoPedido toHistorico(Pedido pedido){
        if (pedido == null){
            return null;
        }
        HistoricoPedido historicoPedido = new HistoricoPedido(
                null,
                pedido,
                pedido.getCliente(),
                pedido.getEntrega(),
                pedido.getPagamento(),
                LocalDateTime.now()
        );
        historicoPedido.setStatusProducao(pedido.getProducao());
        return historicoPedido;
    }

}