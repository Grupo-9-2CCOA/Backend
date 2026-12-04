package school.sptech.projeto_extensao.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.cache.CacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import school.sptech.projeto_extensao.Config.CacheTestConfig;
import school.sptech.projeto_extensao.exception.EntidadeNaoEncontradaException;
import school.sptech.projeto_extensao.model.Entrega;
import school.sptech.projeto_extensao.model.Pagamento;
import school.sptech.projeto_extensao.model.Pedido;
import school.sptech.projeto_extensao.model.Producao;
import school.sptech.projeto_extensao.repository.ClienteRepository;
import school.sptech.projeto_extensao.repository.EnderecoRepository;
import school.sptech.projeto_extensao.repository.EntregaRepository;
import school.sptech.projeto_extensao.repository.HistoricoPedidoRepository;
import school.sptech.projeto_extensao.repository.PagamentoRepository;
import school.sptech.projeto_extensao.repository.PedidoRepository;
import school.sptech.projeto_extensao.repository.ProducaoRepository;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(SpringExtension.class)
@ContextConfiguration(classes = {CacheTestConfig.class, PedidoServiceCacheEvictTest.Config.class})
class PedidoServiceCacheEvictTest {

    @TestConfiguration(proxyBeanMethods = false)
    static class Config {
        @Bean
        PedidoRepository pedidoRepository() {
            return Mockito.mock(PedidoRepository.class);
        }

        @Bean
        HistoricoPedidoRepository historicoPedidoRepository() {
            return Mockito.mock(HistoricoPedidoRepository.class);
        }

        @Bean
        PedidoProducer pedidoProducer() {
            return Mockito.mock(PedidoProducer.class);
        }

        @Bean
        PagamentoRepository pagamentoRepository() {
            return Mockito.mock(PagamentoRepository.class);
        }

        @Bean
        EntregaRepository entregaRepository() {
            return Mockito.mock(EntregaRepository.class);
        }

        @Bean
        ClienteRepository clienteRepository() {
            return Mockito.mock(ClienteRepository.class);
        }

        @Bean
        EnderecoRepository enderecoRepository() {
            return Mockito.mock(EnderecoRepository.class);
        }

        @Bean
        ProducaoRepository producaoRepository() {
            return Mockito.mock(ProducaoRepository.class);
        }

        @Bean
        PedidoService pedidoService(PedidoRepository pedidoRepository,
                                    HistoricoPedidoRepository historicoPedidoRepository,
                                    PedidoProducer pedidoProducer,
                                    PagamentoRepository pagamentoRepository,
                                    EntregaRepository entregaRepository,
                                    ClienteRepository clienteRepository,
                                    EnderecoRepository enderecoRepository,
                                    ProducaoRepository producaoRepository) {
            return new PedidoService(pedidoRepository, historicoPedidoRepository, pedidoProducer,
                    pagamentoRepository, entregaRepository, clienteRepository, enderecoRepository,
                    producaoRepository);
        }
    }

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private PagamentoRepository pagamentoRepository;

    @Autowired
    private EntregaRepository entregaRepository;

    @Autowired
    private ProducaoRepository producaoRepository;

    @Autowired
    private CacheManager cacheManager;

    @BeforeEach
    void preparar() {
        cacheManager.getCacheNames().forEach(nome -> cacheManager.getCache(nome).clear());
        Mockito.reset(pedidoRepository, pagamentoRepository, entregaRepository);
        preencherCaches();
    }

    @Test
    @DisplayName("Deve invalidar caches após cadastro")
    void deveInvalidarCachesAposCadastro() {
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        pedidoService.cadastrar(pedido(1));

        assertCachesVazios();
    }

    @Test
    @DisplayName("Deve invalidar caches após edição")
    void deveInvalidarCachesAposEdicao() {
        Pedido existente = pedido(1);
        existente.setProduto("Antigo");
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(existente));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        pedidoService.editar(pedido(1));

        assertCachesVazios();
    }

    @Test
    @DisplayName("Deve invalidar caches após deleção")
    void deveInvalidarCachesAposDelecao() {
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido(1)));
        when(pedidoRepository.desativarPedido(1)).thenReturn(1);

        assertEquals(1, pedidoService.deletar(1));

        assertCachesVazios();
    }

    @Test
    @DisplayName("Deve invalidar caches após alteração de status")
    void deveInvalidarCachesAposAlteracaoDeStatus() {
        Pedido pedido = pedido(1);
        pedido.setPagamento(status(1, "Pendente"));
        pedido.setEntrega(statusEntrega(1, "Aguardando"));
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findById(2)).thenReturn(Optional.of(status(2, "Pago")));
        when(entregaRepository.findById(2)).thenReturn(Optional.of(statusEntrega(2, "A caminho")));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        pedidoService.atualizarStatus(1, 2, 2);

        assertCachesVazios();
    }

    @Test
    @DisplayName("Deve invalidar caches após alteração do status de produção")
    void deveInvalidarCachesAposAlteracaoDeProducao() {
        Pedido pedido = pedido(1);
        pedido.setPagamento(status(1, "A pagar"));
        pedido.setEntrega(statusEntrega(1, "Aguardando"));
        when(pedidoRepository.findById(1)).thenReturn(Optional.of(pedido));
        when(pagamentoRepository.findById(1)).thenReturn(Optional.of(status(1, "A pagar")));
        when(entregaRepository.findById(1)).thenReturn(Optional.of(statusEntrega(1, "Aguardando")));
        when(producaoRepository.findById(2)).thenReturn(Optional.of(new Producao(2, "Fazendo")));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        pedidoService.atualizarStatus(1, 1, 1, 2);

        assertCachesVazios();
    }

    @Test
    @DisplayName("Não deve invalidar caches quando a escrita falha")
    void naoDeveInvalidarCachesQuandoEscritaFalha() {
        when(pedidoRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(EntidadeNaoEncontradaException.class, () -> pedidoService.deletar(99));

        assertCachesPreenchidos();
    }

    private void preencherCaches() {
        cacheManager.getCache("relatorio").put("chave", "valor");
        cacheManager.getCache("pedidos").put("chave", "valor");
    }

    private void assertCachesVazios() {
        assertNull(cacheManager.getCache("relatorio").get("chave"));
        assertNull(cacheManager.getCache("pedidos").get("chave"));
    }

    private void assertCachesPreenchidos() {
        assertNotNull(cacheManager.getCache("relatorio").get("chave"));
        assertNotNull(cacheManager.getCache("pedidos").get("chave"));
    }

    private Pedido pedido(Integer id) {
        Pedido pedido = new Pedido();
        pedido.setId(id);
        pedido.setProduto("Bolo");
        return pedido;
    }

    private Pagamento status(Integer id, String estado) {
        Pagamento pagamento = new Pagamento();
        pagamento.setId(id);
        pagamento.setEstado(estado);
        return pagamento;
    }

    private Entrega statusEntrega(Integer id, String estado) {
        Entrega entrega = new Entrega();
        entrega.setId(id);
        entrega.setEstado(estado);
        return entrega;
    }
}
