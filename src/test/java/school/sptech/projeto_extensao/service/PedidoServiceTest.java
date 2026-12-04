package school.sptech.projeto_extensao.service;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import school.sptech.projeto_extensao.model.*;
import school.sptech.projeto_extensao.exception.EntidadeNaoEncontradaException;
import school.sptech.projeto_extensao.exception.StatusPedidoInvalidoException;
import school.sptech.projeto_extensao.repository.ClienteRepository;
import school.sptech.projeto_extensao.repository.EnderecoRepository;
import school.sptech.projeto_extensao.repository.EntregaRepository;
import school.sptech.projeto_extensao.repository.HistoricoPedidoRepository;
import school.sptech.projeto_extensao.repository.PagamentoRepository;
import school.sptech.projeto_extensao.repository.PedidoRepository;
import school.sptech.projeto_extensao.repository.ProducaoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private HistoricoPedidoRepository historico;

    @Mock
    private PedidoRepository pedido;

    @Mock
    private PedidoProducer producer;

    @Mock
    private PagamentoRepository pagamentoRepository;

    @Mock
    private EntregaRepository entregaRepository;

    @Mock
    private ClienteRepository clienteRepository;

    @Mock
    private EnderecoRepository enderecoRepository;

    @Mock
    private ProducaoRepository producaoRepository;

    @InjectMocks
    private PedidoService service;

    @Test
    @DisplayName("Testar função listar se retorna vazio")
    void testarFuncaoListarSeRetornaVazio(){
        var listaDevolvida = Collections.EMPTY_LIST;
        Mockito.when(pedido.findAllByIsAtivoTrue(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(listaDevolvida));

        Page<Pedido> lista = service.listar(PageRequest.of(0, 10));

        Assertions.assertTrue(lista.getContent().isEmpty());
    }

    @Test
    @DisplayName("Testar função listar se retorna dados")
    void testarFuncaoListarSeRetornaDados(){
        List<Pedido> listaTeste = new ArrayList<>();
        listaTeste.add(
                new Pedido(1,
                        "Teste Produto",
                        "Teste Produto",
                        5.50,
                        true,
                        false,
                        LocalDateTime.now().plusDays(3),
                        null,
                        new Entrega(),
                        new Pagamento(),
                        new Cliente(),
                        new Endereco(),
                        null
                        )
        );
        Page listaPaginada = new PageImpl(listaTeste);

        Mockito.when(pedido.findAllByIsAtivoTrue(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(listaTeste));

        Page<Pedido> lista = service.listar(PageRequest.of(0, 10));

        Assertions.assertFalse(lista.getContent().isEmpty());
    }

    @Test
    @DisplayName("Testar funcao ListarPorData se retorna vazio")
    void testarFuncaoListarPorDataSeRetornaVazio(){
        var listaDevolvida = Collections.EMPTY_LIST;
        LocalDateTime datetimeNow = LocalDateTime.now();
        Mockito.when(pedido.findAllByIsAtivoTrueAndDataPedidoBetween(datetimeNow, datetimeNow.plusDays(3), PageRequest.of(0, 10))).thenReturn(new PageImpl<>(listaDevolvida));

        Page<Pedido> lista = service.listarPorData(datetimeNow, datetimeNow.plusDays(3), PageRequest.of(0, 10));

        Assertions.assertTrue(lista.getContent().isEmpty());
    }

    @Test
    @DisplayName("Testar funcao ListarPorData se retorna pedidos dentro da data correta")
    void testarFuncaoListarPorDataSeRetornaPedidosDentroDaDataCorreta(){
        List<Pedido> listaTeste = new ArrayList<>();
        listaTeste.add(
                new Pedido(1,
                        "Teste Produto",
                        "Teste Produto",
                        5.50,
                        true,
                        false,
                        LocalDateTime.now().plusDays(3),
                        null,
                        new Entrega(),
                        new Pagamento(),
                        new Cliente(),
                        new Endereco(),
                        null
                )
        );
        Page listaPaginada = new PageImpl(listaTeste);

        LocalDateTime dataInicio = LocalDateTime.now();

        LocalDateTime dataFim = LocalDateTime.now().plusDays(3);

        Mockito.when(pedido.findAllByIsAtivoTrueAndDataPedidoBetween(dataInicio, dataFim, PageRequest.of(0, 10))).thenReturn(new PageImpl<>(listaTeste));

        Page<Pedido> lista = service.listarPorData(dataInicio, dataFim, PageRequest.of(0, 10));

        Assertions.assertFalse(lista.getContent().isEmpty());
    }

    @Test
    @DisplayName("Testar funcao ListarPorData se não retorna pedidos fora da data correta")
    void testarFuncaoListarPorDataSeNaoRetornaPedidosForaDaDataCorreta(){
        List<Pedido> listaTeste = new ArrayList<>();
        listaTeste.add(
                new Pedido(1,
                        "Teste Produto",
                        "Teste Produto",
                        5.50,
                        true,
                        false,
                        LocalDateTime.now().plusDays(3),
                        null,
                        new Entrega(),
                        new Pagamento(),
                        new Cliente(),
                        new Endereco(),
                        null
                )
        );

        listaTeste.add(
                new Pedido(2,
                        "Teste Produto 2",
                        "Teste Produto 2",
                        7.90,
                        true,
                        false,
                        LocalDateTime.now().plusDays(20),
                        null,
                        new Entrega(),
                        new Pagamento(),
                        new Cliente(),
                        new Endereco(),
                        null
                )
        );

        listaTeste.add(
                new Pedido(3,
                        "Teste Produto 3",
                        "Teste Produto 3",
                        200.00,
                        true,
                        false,
                        LocalDateTime.now().plusDays(6),
                        null,
                        new Entrega(),
                        new Pagamento(),
                        new Cliente(),
                        new Endereco(),
                        null
                )
        );
        Page listaPaginada = new PageImpl(listaTeste);

        LocalDateTime dataInicio = LocalDateTime.now();

        LocalDateTime dataFim = LocalDateTime.now().plusDays(7);

        Mockito.when(pedido.findAllByIsAtivoTrueAndDataPedidoBetween(dataInicio, dataFim, PageRequest.of(0, 10))).thenReturn(new PageImpl<>(listaTeste.stream().filter( l ->
                l.getDataPedido().isAfter(dataInicio) &&
                        l.getDataPedido().isBefore(dataFim)).toList()));

        Page<Pedido> lista = service.listarPorData(dataInicio, dataFim, PageRequest.of(0, 10));

        Assertions.assertEquals(2, lista.getContent().size());
    }

    @Test
    @DisplayName("Testar função encontrarPorId se retorna pedido")
    void testarFuncaoEncontrarPorIdSeRetornaPedido() {

        Pedido pedidoTeste = new Pedido(
                1,
                "Teste Produto",
                "Teste Produto",
                5.50,
                true,
                false,
                LocalDateTime.now().plusDays(3),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoTeste));

        Pedido retorno = service.encontrarPorId(1);

        Assertions.assertNotNull(retorno);
        Assertions.assertEquals(1, retorno.getId());
        Assertions.assertEquals("Teste Produto", retorno.getProduto());
    }

    @Test
    @DisplayName("Testar função encontrarPorId se retorna null")
    void testarFuncaoEncontrarPorIdSeRetornaNull() {

        Mockito.when(pedido.findById(999)).thenReturn(Optional.empty());

        Pedido retorno = service.encontrarPorId(999);

        Assertions.assertNull(retorno);
    }

    @Test
    @DisplayName("Testar função cadastrar se salva pedido corretamente")
    void testarFuncaoCadastrarSeSalvaPedidoCorretamente() {

        Pedido pedidoTeste = new Pedido(
                1,
                "Produto Cadastro",
                "Descricao Cadastro",
                100.0,
                true,
                false,
                LocalDateTime.now().plusDays(5),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.save(Mockito.any(Pedido.class))).thenReturn(pedidoTeste);

        Pedido retorno = service.cadastrar(pedidoTeste);

        Assertions.assertNotNull(retorno);
        Assertions.assertEquals("Produto Cadastro", retorno.getProduto());

        Mockito.verify(pedido, Mockito.times(1))
                .save(Mockito.any(Pedido.class));

        Mockito.verify(producer, Mockito.times(1))
                .publicarCriacao(pedidoTeste);
    }

    @Test
    @DisplayName("Testar função editar se altera data de modificação")
    void testarFuncaoEditarSeAlteraDataDeModificacao() {

        Pedido pedidoTeste = new Pedido(
                1,
                "Produto Editado",
                "Descricao Editada",
                200.0,
                true,
                false,
                LocalDateTime.now().plusDays(2),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.findById(Mockito.any())).thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pedido.save(Mockito.any(Pedido.class))).thenReturn(pedidoTeste);

        Pedido retorno = service.editar(pedidoTeste);

        Assertions.assertNotNull(retorno);
        Assertions.assertNotNull(pedidoTeste.getDataModificacao());

        Mockito.verify(historico, Mockito.times(1))
                .save(Mockito.any());

        Mockito.verify(pedido, Mockito.times(1))
                .save(Mockito.any(Pedido.class));

        Mockito.verify(producer, Mockito.times(1))
                .publicarAtualizacao(pedidoTeste);
    }

    @Test
    @DisplayName("Testar função deletar se desativa pedido existente")
    void testarFuncaoDeletarSeDesativaPedidoExistente() {

        Pedido pedidoTeste = new Pedido(
                1,
                "Produto",
                "Descricao",
                50.0,
                true,
                false,
                LocalDateTime.now(),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.findById(1))
                .thenReturn(Optional.ofNullable(pedidoTeste));

        Mockito.when(pedido.desativarPedido(1))
                .thenReturn(1);

        Integer retorno = service.deletar(1);

        Assertions.assertEquals(1, retorno);

        Mockito.verify(pedido, Mockito.times(1))
                .desativarPedido(1);

        Mockito.verify(producer, Mockito.times(1))
                .publicarExclusao(pedidoTeste);
    }

    @Test
    @DisplayName("Não deve publicar comando de exclusão quando nada é desativado")
    void naoDevePublicarExclusaoQuandoNadaEDesativado() {
        Pedido pedidoTeste = new Pedido(
                1,
                "Produto",
                "Descricao",
                50.0,
                true,
                false,
                LocalDateTime.now(),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.findById(1))
                .thenReturn(Optional.ofNullable(pedidoTeste));

        Mockito.when(pedido.desativarPedido(1))
                .thenReturn(0);

        Integer retorno = service.deletar(1);

        Assertions.assertEquals(0, retorno);

        Mockito.verify(producer, Mockito.never())
                .publicarExclusao(Mockito.any(Pedido.class));
    }

    @Test
    @DisplayName("Testar função deletar se lança EntidadeNaoEncontradaException para pedido inexistente")
    void testarFuncaoDeletarSeRetornaZeroParaPedidoInexistente() {

        EntidadeNaoEncontradaException excecao = Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.deletar(999)
        );

        Assertions.assertEquals("Entidade não encontrada.", excecao.getMessage());

        Mockito.verify(pedido, Mockito.never())
                .desativarPedido(Mockito.anyInt());
    }

    @Test
    @DisplayName("Não deve alterar status de pedido com entrega já entregue")
    void naoDeveAlterarStatusDePedidoComEntregaEntregue() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setEntrega(new Entrega(3, "Entregue", null));
        pedidoTeste.setPagamento(new Pagamento(2, "Pago", null, null));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2))
                .thenReturn(Optional.of(new Pagamento(2, "Pago", null, null)));
        Mockito.when(entregaRepository.findById(2))
                .thenReturn(Optional.of(new Entrega(2, "Em trânsito", null)));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.atualizarStatus(1, 2, 2)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Não deve cadastrar pedido para endereço inativo")
    void naoDeveCadastrarPedidoComEnderecoInativo() {
        Endereco enderecoInativo = new Endereco();
        enderecoInativo.setId(10);
        enderecoInativo.setIsAtivo(false);

        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setEndereco(enderecoInativo);

        Mockito.when(enderecoRepository.findById(10)).thenReturn(Optional.of(enderecoInativo));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.cadastrar(pedidoTeste)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Testar função editar se salva histórico corretamente")
    void testarFuncaoEditarSeSalvaHistoricoCorretamente() {

        Pedido pedidoTeste = new Pedido(
                1,
                "Produto Histórico",
                "Descricao Histórico",
                75.0,
                true,
                false,
                LocalDateTime.now().plusDays(1),
                null,
                new Entrega(),
                new Pagamento(),
                new Cliente(),
                new Endereco(),
                null
        );

        Mockito.when(pedido.findById(Mockito.any()))
                .thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pedido.save(Mockito.any(Pedido.class)))
                .thenReturn(pedidoTeste);

        service.editar(pedidoTeste);

        Mockito.verify(historico, Mockito.times(1))
                .save(Mockito.any());

        Mockito.verify(pedido, Mockito.times(1))
                .save(Mockito.any(Pedido.class));
    }

    @Test
    @DisplayName("Testar se editar atualiza dataModificacao")
    void testarSeEditarAtualizaDataModificacao() {

        LocalDateTime dataAntiga = LocalDateTime.of(2025, 1, 1, 10, 0);

        Pedido pedidoTeste = new Pedido();

        pedidoTeste.setDataModificacao(dataAntiga);

        Mockito.when(pedido.findById(Mockito.any()))
                .thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pedido.save(Mockito.any(Pedido.class)))
                .thenReturn(pedidoTeste);

        service.editar(pedidoTeste);

        Assertions.assertNotEquals(
                dataAntiga,
                pedidoTeste.getDataModificacao()
        );
    }

    @Test
    @DisplayName("Testar se editar envia pedido correto para save")
    void testarSeEditarEnviaPedidoCorretoParaSave() {

        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setProduto("Produto Teste");

        Mockito.when(pedido.findById(Mockito.any()))
                .thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pedido.save(Mockito.any(Pedido.class)))
                .thenReturn(pedidoTeste);

        service.editar(pedidoTeste);

        Mockito.verify(pedido)
                .save(pedidoTeste);
    }

    @Test
    @DisplayName("Não deve marcar como reagendado quando a data permanecer igual")
    void naoDeveMarcarComoReagendadoSemAlteracaoDeData() {
        LocalDateTime dataPedido = LocalDateTime.now().plusDays(2);
        Pedido pedidoExistente = new Pedido();
        pedidoExistente.setId(1);
        pedidoExistente.setDataPedido(dataPedido);
        pedidoExistente.setIsReagendado(false);

        Pedido alteracoes = new Pedido();
        alteracoes.setId(1);
        alteracoes.setDataPedido(dataPedido);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoExistente));
        Mockito.when(pedido.save(pedidoExistente)).thenReturn(pedidoExistente);

        Pedido resultado = service.editar(alteracoes);

        Assertions.assertFalse(resultado.getIsReagendado());
    }

    @Test
    @DisplayName("Deve marcar como reagendado quando a data ou horário mudar")
    void deveMarcarComoReagendadoComAlteracaoDeData() {
        LocalDateTime dataOriginal = LocalDateTime.now().plusDays(2);
        Pedido pedidoExistente = new Pedido();
        pedidoExistente.setId(1);
        pedidoExistente.setDataPedido(dataOriginal);
        pedidoExistente.setIsReagendado(false);

        Pedido alteracoes = new Pedido();
        alteracoes.setId(1);
        alteracoes.setDataPedido(dataOriginal.plusHours(1));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoExistente));
        Mockito.when(pedido.save(pedidoExistente)).thenReturn(pedidoExistente);

        Pedido resultado = service.editar(alteracoes);

        Assertions.assertTrue(resultado.getIsReagendado());
    }

    @Test
    @DisplayName("Deve preservar a identificação de um pedido já reagendado")
    void devePreservarPedidoJaReagendado() {
        LocalDateTime dataPedido = LocalDateTime.now().plusDays(2);
        Pedido pedidoExistente = new Pedido();
        pedidoExistente.setId(1);
        pedidoExistente.setDataPedido(dataPedido);
        pedidoExistente.setIsReagendado(true);

        Pedido alteracoes = new Pedido();
        alteracoes.setId(1);
        alteracoes.setDataPedido(dataPedido);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoExistente));
        Mockito.when(pedido.save(pedidoExistente)).thenReturn(pedidoExistente);

        Pedido resultado = service.editar(alteracoes);

        Assertions.assertTrue(resultado.getIsReagendado());
    }

    @Test
    @DisplayName("Deve preservar os status e a situação ativa durante a edição")
    void devePreservarStatusDuranteEdicao() {
        LocalDateTime dataPedido = LocalDateTime.now().plusDays(2);
        Pagamento pagamentoAtual = new Pagamento(2, "Pago", null, null);
        Entrega entregaAtual = new Entrega(2, "Em trânsito", null);
        Pedido pedidoExistente = new Pedido();
        pedidoExistente.setId(1);
        pedidoExistente.setDataPedido(dataPedido);
        pedidoExistente.setIsAtivo(true);
        pedidoExistente.setPagamento(pagamentoAtual);
        pedidoExistente.setEntrega(entregaAtual);

        Pedido alteracoes = new Pedido();
        alteracoes.setId(1);
        alteracoes.setDataPedido(dataPedido);
        alteracoes.setIsAtivo(false);
        alteracoes.setPagamento(new Pagamento(1, "Pendente", null, null));
        alteracoes.setEntrega(new Entrega(1, "Pendente", null));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoExistente));
        Mockito.when(pedido.save(pedidoExistente)).thenReturn(pedidoExistente);

        Pedido resultado = service.editar(alteracoes);

        Assertions.assertTrue(resultado.getIsAtivo());
        Assertions.assertSame(pagamentoAtual, resultado.getPagamento());
        Assertions.assertSame(entregaAtual, resultado.getEntrega());
    }

    @Test
    @DisplayName("Deve atualizar os status do pedido ativo")
    void deveAtualizarStatusDoPedidoAtivo() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setIsAtivo(true);
        pedidoTeste.setIsReagendado(false);
        pedidoTeste.setPagamento(new Pagamento(1, "Pendente", null, null));
        pedidoTeste.setEntrega(new Entrega(1, "Pendente", null));

        Pagamento pagamentoPago = new Pagamento(2, "Pago", null, null);
        Entrega entregaEmTransito = new Entrega(2, "Em trânsito", null);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(pagamentoPago));
        Mockito.when(entregaRepository.findById(2)).thenReturn(Optional.of(entregaEmTransito));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 2, 2);

        Assertions.assertSame(pagamentoPago, resultado.getPagamento());
        Assertions.assertSame(entregaEmTransito, resultado.getEntrega());
        Assertions.assertNotNull(resultado.getDataModificacao());
        Assertions.assertFalse(resultado.getIsReagendado());
        Mockito.verify(historico).save(Mockito.any(HistoricoPedido.class));
        Mockito.verify(pedido).save(pedidoTeste);
        Mockito.verifyNoInteractions(producer);
    }

    @Test
    @DisplayName("Não deve criar histórico quando os status não mudarem")
    void naoDeveCriarHistoricoQuandoStatusNaoMudar() {
        Pagamento pagamentoPendente = new Pagamento(1, "Pendente", null, null);
        Entrega entregaPendente = new Entrega(1, "Pendente", null);
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(pagamentoPendente);
        pedidoTeste.setEntrega(entregaPendente);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(1)).thenReturn(Optional.of(pagamentoPendente));
        Mockito.when(entregaRepository.findById(1)).thenReturn(Optional.of(entregaPendente));

        Pedido resultado = service.atualizarStatus(1, 1, 1);

        Assertions.assertSame(pedidoTeste, resultado);
        Mockito.verifyNoInteractions(historico);
        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Deve rejeitar status cancelado na atualização rápida")
    void deveRejeitarStatusCancelado() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.ofNullable(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(3))
                .thenReturn(Optional.of(new Pagamento(3, "Cancelado", null, null)));
        Mockito.when(entregaRepository.findById(1))
                .thenReturn(Optional.of(new Entrega(1, "Pendente", null)));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.atualizarStatus(1, 3, 1)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Deve rejeitar atualização de status de pedido inativo ou inexistente")
    void deveRejeitarStatusDePedidoInexistente() {
        Mockito.when(pedido.findById(99)).thenReturn(Optional.empty());

        Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.atualizarStatus(99, 1, 1)
        );

        Mockito.verifyNoInteractions(pagamentoRepository, entregaRepository);
    }

    @Test
    @DisplayName("Deve atualizar somente o status de produção")
    void deveAtualizarSomenteStatusDeProducao() {
        Pagamento pagamentoAPagar = new Pagamento(1, "A pagar", null, null);
        Entrega entregaAguardando = new Entrega(1, "Aguardando", null);
        Producao fazendo = new Producao(2, "Fazendo");
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(pagamentoAPagar);
        pedidoTeste.setEntrega(entregaAguardando);
        pedidoTeste.setProducao(new Producao(1, "A fazer"));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(1)).thenReturn(Optional.of(pagamentoAPagar));
        Mockito.when(entregaRepository.findById(1)).thenReturn(Optional.of(entregaAguardando));
        Mockito.when(producaoRepository.findById(2)).thenReturn(Optional.of(fazendo));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 1, 1, 2);

        Assertions.assertSame(fazendo, resultado.getProducao());
        Assertions.assertSame(pagamentoAPagar, resultado.getPagamento());
        Assertions.assertSame(entregaAguardando, resultado.getEntrega());
        Mockito.verify(historico).save(Mockito.any(HistoricoPedido.class));
        Mockito.verifyNoInteractions(producer);
    }

    @Test
    @DisplayName("Sem producaoId, deve manter o status de produção atual")
    void deveManterProducaoQuandoNaoInformada() {
        Producao feito = new Producao(3, "Feito");
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(new Pagamento(1, "A pagar", null, null));
        pedidoTeste.setEntrega(new Entrega(1, "Aguardando", null));
        pedidoTeste.setProducao(feito);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(new Pagamento(2, "Pago", null, null)));
        Mockito.when(entregaRepository.findById(1)).thenReturn(Optional.of(new Entrega(1, "Aguardando", null)));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 2, 1);

        Assertions.assertSame(feito, resultado.getProducao());
        Mockito.verifyNoInteractions(producaoRepository);
    }

    @Test
    @DisplayName("Não deve alterar status de pedido já retirado")
    void naoDeveAlterarStatusDePedidoRetirado() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setEntrega(new Entrega(5, "Retirado", null));
        pedidoTeste.setPagamento(new Pagamento(2, "Pago", null, null));
        pedidoTeste.setProducao(new Producao(3, "Feito"));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(new Pagamento(2, "Pago", null, null)));
        Mockito.when(entregaRepository.findById(5)).thenReturn(Optional.of(new Entrega(5, "Retirado", null)));
        Mockito.when(producaoRepository.findById(2)).thenReturn(Optional.of(new Producao(2, "Fazendo")));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.atualizarStatus(1, 2, 5, 2)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Deve rejeitar status de produção inexistente")
    void deveRejeitarProducaoInexistente() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(1)).thenReturn(Optional.of(new Pagamento(1, "A pagar", null, null)));
        Mockito.when(entregaRepository.findById(1)).thenReturn(Optional.of(new Entrega(1, "Aguardando", null)));
        Mockito.when(producaoRepository.findById(99)).thenReturn(Optional.empty());

        Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.atualizarStatus(1, 1, 1, 99)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Deve permitir alterar só o pagamento de pedido entregue")
    void devePermitirAlterarPagamentoDePedidoEntregue() {
        Entrega entregue = new Entrega(3, "Entregue", null);
        Producao feito = new Producao(3, "Feito");
        Pagamento pago = new Pagamento(2, "Pago", null, null);
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(new Pagamento(1, "A pagar", null, null));
        pedidoTeste.setEntrega(entregue);
        pedidoTeste.setProducao(feito);

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(pago));
        Mockito.when(entregaRepository.findById(3)).thenReturn(Optional.of(entregue));
        Mockito.when(producaoRepository.findById(3)).thenReturn(Optional.of(feito));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 2, 3, 3);

        Assertions.assertSame(pago, resultado.getPagamento());
        Assertions.assertSame(entregue, resultado.getEntrega());
        Assertions.assertSame(feito, resultado.getProducao());
        Mockito.verify(historico).save(Mockito.any(HistoricoPedido.class));
        Mockito.verifyNoInteractions(producer);
    }

    @Test
    @DisplayName("Não deve alterar a produção de pedido entregue")
    void naoDeveAlterarProducaoDePedidoEntregue() {
        Entrega entregue = new Entrega(3, "Entregue", null);
        Pagamento pago = new Pagamento(2, "Pago", null, null);
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(pago);
        pedidoTeste.setEntrega(entregue);
        pedidoTeste.setProducao(new Producao(3, "Feito"));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(pago));
        Mockito.when(entregaRepository.findById(3)).thenReturn(Optional.of(entregue));
        Mockito.when(producaoRepository.findById(1)).thenReturn(Optional.of(new Producao(1, "A fazer")));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.atualizarStatus(1, 2, 3, 1)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Ao marcar Entregue, a produção deve virar Feito")
    void aoMarcarEntregueProducaoDeveVirarFeito() {
        Pagamento aPagar = new Pagamento(1, "A pagar", null, null);
        Entrega entregue = new Entrega(3, "Entregue", null);
        Producao feito = new Producao(3, "Feito");
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(aPagar);
        pedidoTeste.setEntrega(new Entrega(1, "Aguardando", null));
        pedidoTeste.setProducao(new Producao(2, "Fazendo"));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(1)).thenReturn(Optional.of(aPagar));
        Mockito.when(entregaRepository.findById(3)).thenReturn(Optional.of(entregue));
        Mockito.when(producaoRepository.findById(2)).thenReturn(Optional.of(new Producao(2, "Fazendo")));
        Mockito.when(producaoRepository.findById(3)).thenReturn(Optional.of(feito));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 1, 3, 2);

        Assertions.assertSame(entregue, resultado.getEntrega());
        Assertions.assertSame(feito, resultado.getProducao());
    }

    @Test
    @DisplayName("Ao marcar Retirado sem producaoId, a produção deve virar Feito")
    void aoMarcarRetiradoSemProducaoIdProducaoDeveVirarFeito() {
        Pagamento pago = new Pagamento(2, "Pago", null, null);
        Entrega retirado = new Entrega(5, "Retirado", null);
        Producao feito = new Producao(3, "Feito");
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(pago);
        pedidoTeste.setEntrega(new Entrega(1, "Aguardando", null));
        pedidoTeste.setProducao(new Producao(1, "A fazer"));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(pago));
        Mockito.when(entregaRepository.findById(5)).thenReturn(Optional.of(retirado));
        Mockito.when(producaoRepository.findById(3)).thenReturn(Optional.of(feito));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido resultado = service.atualizarStatus(1, 2, 5);

        Assertions.assertSame(retirado, resultado.getEntrega());
        Assertions.assertSame(feito, resultado.getProducao());
    }

    @Test
    @DisplayName("Não deve alterar nem o pagamento de pedido cancelado")
    void naoDeveAlterarPagamentoDePedidoCancelado() {
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setId(1);
        pedidoTeste.setPagamento(new Pagamento(3, "Cancelado", null, null));
        pedidoTeste.setEntrega(new Entrega(4, "Cancelado", null));

        Mockito.when(pedido.findById(1)).thenReturn(Optional.of(pedidoTeste));
        Mockito.when(pagamentoRepository.findById(2)).thenReturn(Optional.of(new Pagamento(2, "Pago", null, null)));
        Mockito.when(entregaRepository.findById(1)).thenReturn(Optional.of(new Entrega(1, "Aguardando", null)));

        Assertions.assertThrows(
                StatusPedidoInvalidoException.class,
                () -> service.atualizarStatus(1, 2, 1)
        );

        Mockito.verify(pedido, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Cadastro sem produção deve começar como A fazer")
    void cadastroSemProducaoDeveComecarComoAFazer() {
        Producao aFazer = new Producao(1, "A fazer");
        Pedido pedidoTeste = new Pedido();
        pedidoTeste.setProduto("Bolo");

        Mockito.when(producaoRepository.findById(1)).thenReturn(Optional.of(aFazer));
        Mockito.when(pedido.save(pedidoTeste)).thenReturn(pedidoTeste);

        Pedido retorno = service.cadastrar(pedidoTeste);

        Assertions.assertSame(aFazer, retorno.getProducao());
        Mockito.verify(producer).publicarCriacao(pedidoTeste);
    }
}
