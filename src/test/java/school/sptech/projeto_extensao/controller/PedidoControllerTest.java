package school.sptech.projeto_extensao.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableHandlerMethodArgumentResolver;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import school.sptech.projeto_extensao.exception.EntidadeNaoEncontradaException;
import school.sptech.projeto_extensao.exception.RestExceptionHandler;
import school.sptech.projeto_extensao.exception.StatusPedidoInvalidoException;
import school.sptech.projeto_extensao.dto.pedido.PedidoResponseDto;
import school.sptech.projeto_extensao.dto.pedido.SituacaoPedido;
import school.sptech.projeto_extensao.model.Pedido;
import school.sptech.projeto_extensao.service.PedidoConsultaService;
import school.sptech.projeto_extensao.service.PedidoService;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.setup.MockMvcBuilders.standaloneSetup;

@ExtendWith(MockitoExtension.class)
class PedidoControllerTest {

    @Mock
    private PedidoService pedidoService;

    @Mock
    private PedidoConsultaService pedidoConsultaService;

    private MockMvc mockMvc;

    @BeforeEach
    void configurar() {
        PedidoController controller = new PedidoController(pedidoService, pedidoConsultaService);
        mockMvc = standaloneSetup(controller)
                .setCustomArgumentResolvers(new PageableHandlerMethodArgumentResolver())
                .setControllerAdvice(new RestExceptionHandler())
                .build();
    }

    @Test
    @DisplayName("Deve cadastrar o pedido sem linkEvento na resposta")
    void deveCadastrarPedidoSemLinkEvento() throws Exception {
        Mockito.when(pedidoService.cadastrar(Mockito.any(Pedido.class))).thenAnswer(invocacao -> {
            Pedido salvo = invocacao.getArgument(0);
            salvo.setId(1);
            return salvo;
        });

        mockMvc.perform(post("/pedidos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "produto": "Bolo de Chocolate",
                                  "descricao": "Bolo com cobertura",
                                  "valor": 89.9,
                                  "dataPedido": "2030-01-15T10:00:00",
                                  "cliente": {"id": 1},
                                  "endereco": {"id": 1},
                                  "pagamento": {"id": 1},
                                  "entrega": {"id": 1}
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.linkEvento").value(org.hamcrest.Matchers.nullValue()));
    }

    @Test
    @DisplayName("Deve retornar 404 ao deletar pedido que não foi desativado")
    void deveRetornar404AoDeletarPedidoNaoDesativado() throws Exception {
        Mockito.when(pedidoService.deletar(99)).thenReturn(0);

        mockMvc.perform(delete("/pedidos/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Deve retornar 204 ao deletar pedido desativado")
    void deveRetornar204AoDeletarPedido() throws Exception {
        Mockito.when(pedidoService.deletar(1)).thenReturn(1);

        mockMvc.perform(delete("/pedidos/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Deve atualizar os status e retornar o pedido")
    void deveAtualizarStatus() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setId(1);
        Mockito.when(pedidoService.atualizarStatus(1, 2, 2)).thenReturn(pedido);

        mockMvc.perform(patch("/pedidos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pagamentoId": 2,
                                  "entregaId": 2
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Deve repassar o status de produção quando informado")
    void deveAtualizarStatusComProducao() throws Exception {
        Pedido pedido = new Pedido();
        pedido.setId(1);
        Mockito.when(pedidoService.atualizarStatus(1, 2, 2, 3)).thenReturn(pedido);

        mockMvc.perform(patch("/pedidos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pagamentoId": 2,
                                  "entregaId": 2,
                                  "producaoId": 3
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1));
    }

    @Test
    @DisplayName("Deve retornar 400 quando os status não forem informados")
    void deveRejeitarStatusNaoInformados() throws Exception {
        mockMvc.perform(patch("/pedidos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.pagamentoId").exists())
                .andExpect(jsonPath("$.entregaId").exists());
    }

    @Test
    @DisplayName("Deve retornar 400 quando o corpo for inválido")
    void deveRejeitarCorpoInvalido() throws Exception {
        mockMvc.perform(patch("/pedidos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Corpo da requisição inválido."));
    }

    @Test
    @DisplayName("Deve retornar 400 quando o status cancelado for solicitado")
    void deveRejeitarStatusCancelado() throws Exception {
        Mockito.when(pedidoService.atualizarStatus(1, 3, 1))
                .thenThrow(new StatusPedidoInvalidoException("Utilize o cancelamento do pedido."));

        mockMvc.perform(patch("/pedidos/1/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pagamentoId": 3,
                                  "entregaId": 1
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem").value("Utilize o cancelamento do pedido."));
    }

    @Test
    @DisplayName("Deve retornar 404 quando o pedido não for encontrado")
    void deveRejeitarPedidoInexistente() throws Exception {
        Mockito.when(pedidoService.atualizarStatus(99, 1, 1))
                .thenThrow(new EntidadeNaoEncontradaException("Pedido não encontrado."));

        mockMvc.perform(patch("/pedidos/99/status")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "pagamentoId": 1,
                                  "entregaId": 1
                                }
                                """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem").value("Pedido não encontrado."));
    }

    @Test
    @DisplayName("Deve usar a listagem cacheada na paginação padrão")
    void deveUsarListagemCacheadaNaPaginacaoPadrao() throws Exception {
        PedidoResponseDto dto = new PedidoResponseDto(1, "Bolo", "Descrição", 10.0, true, null, null, null, null, null);
        Mockito.when(pedidoConsultaService.listarPedidosPadrao())
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/pedidos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].produto").value("Bolo"));

        Mockito.verify(pedidoConsultaService).listarPedidosPadrao();
        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidos(any(Pageable.class));
    }

    @Test
    @DisplayName("Deve consultar o banco em paginação diferente da padrão")
    void deveConsultarBancoEmPaginacaoDiferente() throws Exception {
        Mockito.when(pedidoConsultaService.listarPedidos(any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(1, 5), 0));

        mockMvc.perform(get("/pedidos").param("page", "1").param("size", "5"))
                .andExpect(status().isNoContent());

        Mockito.verify(pedidoConsultaService).listarPedidos(any(Pageable.class));
        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidosPadrao();
    }

    @Test
    @DisplayName("Deve consultar com filtros quando produção ou pagamento forem informados")
    void deveConsultarComFiltrosNaListagem() throws Exception {
        PedidoResponseDto dto = new PedidoResponseDto(1, "Bolo", "Descrição", 10.0, true, null, null, null, null, null);
        Mockito.when(pedidoConsultaService.listarPedidosFiltrados(
                        eq(SituacaoPedido.EM_ABERTO), eq(1), eq(2), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(dto), PageRequest.of(0, 10), 1));

        mockMvc.perform(get("/pedidos").param("producaoId", "1").param("pagamentoId", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].produto").value("Bolo"));

        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidosPadrao();
        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidos(any(Pageable.class));
    }

    @Test
    @DisplayName("Situação EM_ABERTO sem outros filtros deve manter a listagem cacheada")
    void situacaoEmAbertoDeveManterListagemCacheada() throws Exception {
        Mockito.when(pedidoConsultaService.listarPedidosPadrao())
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/pedidos").param("situacao", "EM_ABERTO"))
                .andExpect(status().isNoContent());

        Mockito.verify(pedidoConsultaService).listarPedidosPadrao();
        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidosFiltrados(
                any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Deve listar finalizados quando a situação for FINALIZADOS")
    void deveListarFinalizados() throws Exception {
        Mockito.when(pedidoConsultaService.listarPedidosFiltrados(
                        eq(SituacaoPedido.FINALIZADOS), isNull(), isNull(), isNull(), isNull(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/pedidos").param("situacao", "FINALIZADOS"))
                .andExpect(status().isNoContent());

        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidosPadrao();
    }

    @Test
    @DisplayName("Listagem por data sem filtros deve manter o comportamento atual")
    void listagemPorDataSemFiltrosDeveManterComportamento() throws Exception {
        Mockito.when(pedidoService.listarPorData(any(), any(), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/pedidos/listarData")
                        .param("dataInicio", "2026-12-10T00:00:00")
                        .param("dataFim", "2026-12-10T23:59:59"))
                .andExpect(status().isNoContent());

        Mockito.verify(pedidoService).listarPorData(any(), any(), any(Pageable.class));
        Mockito.verify(pedidoConsultaService, Mockito.never()).listarPedidosFiltrados(
                any(), any(), any(), any(), any(), any(Pageable.class));
    }

    @Test
    @DisplayName("Listagem por data com filtros deve repassar o período")
    void listagemPorDataComFiltrosDeveRepassarPeriodo() throws Exception {
        LocalDateTime inicio = LocalDateTime.of(2026, 12, 10, 0, 0);
        LocalDateTime fim = LocalDateTime.of(2026, 12, 10, 23, 59, 59);
        Mockito.when(pedidoConsultaService.listarPedidosFiltrados(
                        eq(SituacaoPedido.EM_ABERTO), eq(2), isNull(), eq(inicio), eq(fim), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 10), 0));

        mockMvc.perform(get("/pedidos/listarData")
                        .param("dataInicio", "2026-12-10T00:00:00")
                        .param("dataFim", "2026-12-10T23:59:59")
                        .param("situacao", "EM_ABERTO")
                        .param("producaoId", "2"))
                .andExpect(status().isNoContent());

        Mockito.verify(pedidoService, Mockito.never()).listarPorData(any(), any(), any(Pageable.class));
    }
}
