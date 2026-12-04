package school.sptech.projeto_extensao.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import school.sptech.projeto_extensao.dto.pedido.VincularEventoGoogleDto;
import school.sptech.projeto_extensao.mapper.PedidoMapper;
import school.sptech.projeto_extensao.dto.pedido.PedidoRequestDto;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.dto.pedido.PedidoStatusRequestDto;
import school.sptech.projeto_extensao.dto.pedido.SituacaoPedido;
import school.sptech.projeto_extensao.model.Pedido;
import school.sptech.projeto_extensao.service.PedidoConsultaService;
import school.sptech.projeto_extensao.service.PedidoService;

import java.time.LocalDateTime;

@Tag(name = "Pedidos", description = "Gestão de pedidos do sistema")
@RestController
@RequestMapping("/pedidos")
public class PedidoController {

    public final PedidoService service;
    private final PedidoConsultaService consultaService;

    public PedidoController(PedidoService service, PedidoConsultaService consultaService) {
        this.service = service;
        this.consultaService = consultaService;
    }

    @Operation(
            summary = "Lista de Pedidos",
            description = "Retorna os pedidos ativos em aberto (sem Entregue e Retirado), paginados por data de entrega. Filtros opcionais: situacao (EM_ABERTO, FINALIZADOS, TODOS), producaoId e pagamentoId"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pedidos com conteúdo",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "204", description = "Lista de pedidos vazia", content = @Content)
    })
    @GetMapping
    public ResponseEntity<Page<PedidoResponseDto>> listar(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    page = 0,
                    direction = Sort.Direction.ASC,
                    sort = "dataPedido"
            ) Pageable pageable,
            @RequestParam(required = false) SituacaoPedido situacao,
            @RequestParam(required = false) Integer producaoId,
            @RequestParam(required = false) Integer pagamentoId
    ){
        boolean semFiltros = (situacao == null || situacao == SituacaoPedido.EM_ABERTO)
                && producaoId == null
                && pagamentoId == null;
        Page<PedidoResponseDto> pedidos;
        if (!semFiltros) {
            pedidos = consultaService.listarPedidosFiltrados(
                    situacao == null ? SituacaoPedido.EM_ABERTO : situacao,
                    producaoId, pagamentoId, null, null, pageable);
        } else if (isListagemPadrao(pageable)) {
            pedidos = consultaService.listarPedidosPadrao();
        } else {
            pedidos = consultaService.listarPedidos(pageable);
        }
        if (pedidos.isEmpty()){
            return ResponseEntity.status(204).build();
        }
        return ResponseEntity.status(200).body(pedidos);
    }

    private boolean isListagemPadrao(Pageable pageable) {
        return pageable.getPageNumber() == 0
                && pageable.getPageSize() == 10
                && pageable.getSort().equals(Sort.by(Sort.Direction.ASC, "dataPedido"));
    }

    @Operation(
            summary = "Lista de Pedidos filtrada por Data de Início e Data de Fim",
            description = "Retorna a lista de pedidos filtrados entre uma data de início e uma data de fim"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de pedidos com conteúdo",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "204", description = "Lista de pedidos vazia", content = @Content),
            @ApiResponse(responseCode = "404", description = "Período Inválido", content = @Content)
    })
    @GetMapping("/listarData")
    public ResponseEntity<Page<PedidoResponseDto>> listarPorData(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime dataFim,
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    page = 0,
                    direction = Sort.Direction.ASC,
                    sort = "dataPedido"
            ) Pageable pageable,
            @RequestParam(required = false) SituacaoPedido situacao,
            @RequestParam(required = false) Integer producaoId,
            @RequestParam(required = false) Integer pagamentoId){
        if (dataInicio.isAfter(dataFim)){
            return ResponseEntity.status(404).build();
        }
        boolean semFiltros = (situacao == null || situacao == SituacaoPedido.TODOS)
                && producaoId == null
                && pagamentoId == null;
        Page<PedidoResponseDto> pedidos = semFiltros
                ? PedidoMapper.toDto(service.listarPorData(dataInicio, dataFim, pageable))
                : consultaService.listarPedidosFiltrados(
                        situacao == null ? SituacaoPedido.TODOS : situacao,
                        producaoId, pagamentoId, dataInicio, dataFim, pageable);
        if (pedidos.isEmpty()){
            return ResponseEntity.status(204).build();
        }
        return ResponseEntity.status(200).body(pedidos);
    }

    @Operation(
            summary = "Pedido retornado por ID",
            description = "Retorna um pedido através do próprio ID"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido encontrado com sucesso",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "404", description = "ID Inválido, Pedido não encontrado", content = @Content)
    })
    @GetMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> encontrarPorId(@PathVariable Integer id){
        if (service.encontrarPorId(id) == null){
            return ResponseEntity.status(404).build();
        }
        Pedido pedido = service.encontrarPorId(id);
        return ResponseEntity.status(200).body(PedidoMapper.toDto(pedido));
    }

    @Operation(
            summary = "Cadastro de Pedido",
            description = "Cadastra um Pedido no banco de dados conforme Dto e retorna o pedido"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pedido cadastrado com sucesso",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "400", description = "Informações de Pedido inválidas", content = @Content)
    })
    @PostMapping
    public ResponseEntity<PedidoResponseDto> cadastrar(@RequestBody @Valid PedidoRequestDto dto){
        Pedido pedido = PedidoMapper.toEntity(dto);
        if (!validarPedido(pedido)) return ResponseEntity.status(400).build();

        var pedidoCadastrado = service.cadastrar(pedido);

        return ResponseEntity.status(201).body(PedidoMapper.toDto(pedidoCadastrado));
    }

    @Operation(
            summary = "Atualização de Pedido",
            description = "Atualiza um Pedido no banco de dados conforme Dto e retorna o pedido, além de cadastrar na tabela de Histórico de Pedido uma nova instância com as informações antigas do Pedido"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pedido atualizado com sucesso",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "404", description = "Informações de atualização do Pedido inválidas", content = @Content)
    })
    @PutMapping("/{id}")
    public ResponseEntity<PedidoResponseDto> atualizar(@PathVariable Integer id, @RequestBody @Valid PedidoRequestDto dto){
        Pedido pedido = PedidoMapper.toEntity(id, dto);
        if (pedido == null || !validarPedido(pedido)) return ResponseEntity.status(404).build();

        var pedidoResultado = service.editar(pedido);
        return ResponseEntity.status(200).body(PedidoMapper.toDto(pedidoResultado));
    }

    @Operation(
            summary = "Atualização dos status do Pedido",
            description = "Atualiza somente os status de pagamento, entrega e produção de um Pedido ativo"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Status atualizados com sucesso",
                    content = @Content(schema = @Schema(implementation = PedidoResponseDto.class))),
            @ApiResponse(responseCode = "400", description = "Status inválidos", content = @Content),
            @ApiResponse(responseCode = "404", description = "Pedido ou status não encontrado", content = @Content)
    })
    @PatchMapping("/{id}/status")
    public ResponseEntity<PedidoResponseDto> atualizarStatus(
            @PathVariable Integer id,
            @Valid @RequestBody PedidoStatusRequestDto dto) {
        Pedido pedido = dto.getProducaoId() == null
                ? service.atualizarStatus(id, dto.getPagamentoId(), dto.getEntregaId())
                : service.atualizarStatus(id, dto.getPagamentoId(), dto.getEntregaId(), dto.getProducaoId());
        return ResponseEntity.ok(PedidoMapper.toDto(pedido));
    }

    @Operation(
            summary = "Deleção de Pedido",
            description = "Realiza um Delete Lógico do Pedido"
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pedido deletado logicamente com sucesso",
                    content = @Content(schema = @Schema(implementation = Pedido.class))),
            @ApiResponse(responseCode = "404", description = "Pedido com id informado não encontrado", content = @Content)
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletar(@PathVariable Integer id){
        int deletar = service.deletar(id);
        if (deletar > 0) return ResponseEntity.status(204).build();
        else return ResponseEntity.status(404).build();
    }

    @PatchMapping("/calendar-event/{id}")
    public ResponseEntity<Void> vincularEventoGoogle(@PathVariable Integer id, @RequestBody VincularEventoGoogleDto dto) {
        service.vincularEventoGoogle(id, dto.getEventoGoogleCalendarId());
        return ResponseEntity.ok().build();
    }

    @Operation(
            summary = "Validação de Pedido",
            description = "Realiza uma validação das informações recebidas no Dto do Pedido"
    )
    public Boolean validarPedido(Pedido pedido){
        return pedido.getDataPedido() != null &&
                pedido.getDataPedido().isAfter(LocalDateTime.now()) &&
                pedido.getCliente() != null && pedido.getCliente().getId() != null &&
                pedido.getEndereco() != null && pedido.getEndereco().getId() != null &&
                pedido.getPagamento() != null && pedido.getPagamento().getId() != null &&
                pedido.getEntrega() != null && pedido.getEntrega().getId() != null &&
                pedido.getValor() != null &&
                pedido.getValor() > 0 &&
                pedido.getProduto() != null;
    }
}
