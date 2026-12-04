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
import school.sptech.projeto_extensao.exception.EntidadeNaoEncontradaException;
import school.sptech.projeto_extensao.model.Cliente;
import school.sptech.projeto_extensao.repository.ClienteRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ExtendWith(MockitoExtension.class)
class ClienteServiceTest {

    @Mock
    private ClienteRepository repository;

    @InjectMocks
    private ClienteService service;

    @Test
    @DisplayName("Retorna lista vazia quando não há clientes")
    void testaListarRetornaVazia() {
        Mockito.when(repository.findAllByIsAtivoTrue(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of()));

        Page<Cliente> lista = service.listar(PageRequest.of(0, 10));

        Assertions.assertTrue(lista.getContent().isEmpty());
        Mockito.verify(repository, Mockito.times(1)).findAllByIsAtivoTrue(PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Retorna lista com clientes quando há registros")
    void testaListarRetornaDados() {
        List<Cliente> listaMock = new ArrayList<>();
        listaMock.add(new Cliente(1, "Sabrina", "29458394801", "11994827483", true));
        Page pageMock = new PageImpl<>(listaMock);
        Mockito.when(repository.findAllByIsAtivoTrue(PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar(PageRequest.of(0, 10));

        Assertions.assertFalse(lista.isEmpty());
        Assertions.assertEquals(1, lista.getContent().size());
        Assertions.assertEquals("Sabrina", lista.getContent().get(0).getNome());
        Mockito.verify(repository, Mockito.times(1)).findAllByIsAtivoTrue(PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Retorna todos os clientes corretamente")
    void testaListarRetornaTodosOsClientes() {
        List<Cliente> listaMock = new ArrayList<>();
        listaMock.add(new Cliente(1, "Sabrina", "29458394801", "11994827483", true));
        listaMock.add(new Cliente(2, "Carlos",  "12345678900", "11987654321", true));
        listaMock.add(new Cliente(3, "Mariana", "98765432100", "11911223344", true));
        Page pageMock = new PageImpl<>(listaMock);

        Mockito.when(repository.findAllByIsAtivoTrue(PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar(PageRequest.of(0, 10));

        Assertions.assertEquals(3, lista.getContent().size());
        Mockito.verify(repository, Mockito.times(1)).findAllByIsAtivoTrue(PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Retorna cliente quando ID existe")
    void testaFindByIdRetornaClienteExistente() {
        Cliente clienteMock = new Cliente(1, "Sabrina", "29458394801", "11994827483", true);
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(clienteMock));

        Cliente resultado = service.findById(1);

        Assertions.assertNotNull(resultado);
        Assertions.assertEquals(1, resultado.getId());
        Assertions.assertEquals("Sabrina", resultado.getNome());
        Mockito.verify(repository, Mockito.times(1)).findById(1);
    }

    @Test
    @DisplayName("Lança exceção quando ID não existe")
    void testaFindByIdLancaExcecaoQuandoNaoEncontrado() {
        Mockito.when(repository.findById(99)).thenReturn(Optional.empty());

        Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.findById(99)
        );

        Mockito.verify(repository, Mockito.times(1)).findById(99);
    }

    @Test
    @DisplayName("Salva e retorna o cliente cadastrado")
    void testaCadastrarClienteComSucesso() {
        Cliente clienteEntrada = new Cliente(null, "João", "11122233344", "11999998888", true);
        Cliente clienteSalvo   = new Cliente(1,    "João", "11122233344", "11999998888", true);

        Mockito.when(repository.save(clienteEntrada)).thenReturn(clienteSalvo);

        Cliente resultado = service.cadastrar(clienteEntrada);

        Assertions.assertNotNull(resultado);
        Assertions.assertEquals(1, resultado.getId());
        Assertions.assertEquals("João", resultado.getNome());
        Mockito.verify(repository, Mockito.times(1)).save(clienteEntrada);
    }

    @Test
    @DisplayName("Persiste os dados do cliente corretamente")
    void testaCadastrarClientePersisteDados() {
        Cliente clienteEntrada = new Cliente(null, "Ana", "55566677788", "11933334444", true);
        Cliente clienteSalvo   = new Cliente(2,    "Ana", "55566677788", "11933334444", true);

        Mockito.when(repository.save(clienteEntrada)).thenReturn(clienteSalvo);

        Cliente resultado = service.cadastrar(clienteEntrada);

        Assertions.assertEquals("Ana",         resultado.getNome());
        Assertions.assertEquals("55566677788", resultado.getCpf());
        Assertions.assertEquals("11933334444", resultado.getTelefone());
        Assertions.assertTrue(resultado.getIsAtivo());
    }

    @Test
    @DisplayName("Inativa cliente existente e retorna true")
    void testaDeletarClienteExistenteRetornaTrue() {
        Cliente clienteMock = new Cliente(1, "Sabrina", "29458394801", "11994827483", true);

        Mockito.when(repository.findById(1)).thenReturn(Optional.of(clienteMock));

        Boolean resultado = service.deletar(1);

        Assertions.assertTrue(resultado);
        Assertions.assertFalse(clienteMock.getIsAtivo());
    }

    @Test
    @DisplayName("Lança exceção quando cliente não encontrado ao deletar")
    void testaDeletarClienteInexistenteLancaExcecao() {
        Mockito.when(repository.findById(99)).thenReturn(Optional.empty());

        Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.deletar(99)
        );

        Mockito.verify(repository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Lista somente clientes inativos")
    void testaListarClientesInativos() {
        List<Cliente> inativos = List.of(new Cliente(1, "Sabrina", "29458394801", "11994827483", false));
        Page inativosPage = new PageImpl<>(inativos);
        Mockito.when(repository.findAllByIsAtivoFalse(PageRequest.of(0, 10))).thenReturn(inativosPage);

        Page<Cliente> resultado = service.listarInativos(PageRequest.of(0, 10));

        Assertions.assertEquals(inativosPage.getContent(), resultado.getContent());
        Mockito.verify(repository).findAllByIsAtivoFalse(PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Reativa cliente existente")
    void testaReativarClienteExistente() {
        Cliente cliente = new Cliente(1, "Sabrina", "29458394801", "11994827483", false);
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(cliente));

        Boolean resultado = service.reativar(1);

        Assertions.assertTrue(resultado);
        Assertions.assertTrue(cliente.getIsAtivo());
        Mockito.verify(repository).save(cliente);
    }

    @Test
    @DisplayName("Lança exceção ao reativar cliente inexistente")
    void testaReativarClienteInexistente() {
        Mockito.when(repository.findById(99)).thenReturn(Optional.empty());

        Assertions.assertThrows(EntidadeNaoEncontradaException.class, () -> service.reativar(99));
        Mockito.verify(repository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Atualiza e retorna cliente existente")
    void testaAtualizarClienteComSucesso() {
        Cliente clienteExistente  = new Cliente(1, "Sabrina", "29458394801", "11994827483", true);
        Cliente clienteAtualizado = new Cliente(1, "Sabrina Silva", "29458394801", "11900001111", true);

        Mockito.when(repository.existsById(1)).thenReturn(true);
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(clienteExistente));
        Mockito.when(repository.save(clienteExistente)).thenReturn(clienteAtualizado);

        Cliente resultado = service.atualizar(1, clienteAtualizado);

        Assertions.assertNotNull(resultado);
        Assertions.assertEquals("Sabrina Silva", resultado.getNome());
        Assertions.assertEquals("11900001111",   resultado.getTelefone());
        Mockito.verify(repository, Mockito.times(1)).save(clienteExistente);
    }

    @Test
    @DisplayName("Lança exceção quando cliente não existe ao atualizar")
    void testaAtualizarClienteInexistenteLancaExcecao() {
        Cliente clienteAtualizado = new Cliente(99, "Fantasma", "00000000000", "11900000000", true);

        Mockito.when(repository.existsById(99)).thenReturn(false);

        Assertions.assertThrows(
                EntidadeNaoEncontradaException.class,
                () -> service.atualizar(99, clienteAtualizado)
        );

        Mockito.verify(repository, Mockito.never()).save(Mockito.any());
    }

    @Test
    @DisplayName("Persiste dados cadastrais e mantém cliente ativo")
    void testaAtualizarPersisteTodosOsCampos() {
        Cliente clienteExistente = new Cliente(1, "Nome Antigo", "11111111111", "11900000000", true);
        Cliente dadosNovos       = new Cliente(1, "Nome Novo",   "22222222222", "11911111111", false);
        Cliente clienteSalvo     = new Cliente(1, "Nome Novo",   "22222222222", "11911111111", true);

        Mockito.when(repository.existsById(1)).thenReturn(true);
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(clienteExistente));
        Mockito.when(repository.save(clienteExistente)).thenReturn(clienteSalvo);

        Cliente resultado = service.atualizar(1, dadosNovos);

        Assertions.assertEquals("Nome Novo",   resultado.getNome());
        Assertions.assertEquals("22222222222", resultado.getCpf());
        Assertions.assertEquals("11911111111", resultado.getTelefone());
        Assertions.assertTrue(resultado.getIsAtivo());
    }

    @Test
    @DisplayName("Preserva cliente inativo durante atualização de dados")
    void testaAtualizarPreservaClienteInativo() {
        Cliente clienteExistente = new Cliente(1, "Nome Antigo", "11111111111", "11900000000", false);
        Cliente dadosNovos = new Cliente(1, "Nome Novo", "22222222222", "11911111111", true);

        Mockito.when(repository.existsById(1)).thenReturn(true);
        Mockito.when(repository.findById(1)).thenReturn(Optional.of(clienteExistente));
        Mockito.when(repository.save(clienteExistente)).thenReturn(clienteExistente);

        Cliente resultado = service.atualizar(1, dadosNovos);

        Assertions.assertFalse(resultado.getIsAtivo());
        Mockito.verify(repository).save(clienteExistente);
    }

    @Test
    @DisplayName("Busca por telefone quando filtros contém apenas dígitos")
    void testaListarPorTelefoneQuandoSomenteDigitos() {
        List<Cliente> listaMock = new ArrayList<>();
        listaMock.add(new Cliente(1, "Sabrina", "29458394801", "11994827483", true));
        Page pageMock = new PageImpl<>(listaMock);

        Mockito.when(repository.findByIsAtivoTrueAndTelefoneContaining("11994827483", PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar("11994827483", PageRequest.of(0, 10));

        Assertions.assertEquals(1, lista.getContent().size());
        Mockito.verify(repository, Mockito.times(1)).findByIsAtivoTrueAndTelefoneContaining("11994827483", PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Busca por nome ou telefone quando filtros contém texto")
    void testaListarPorNomeOuTelefoneQuandoTexto() {
        List<Cliente> listaMock = new ArrayList<>();
        listaMock.add(new Cliente(2, "Carlos", "12345678900", "11987654321", true));
        Page pageMock = new PageImpl<>(listaMock);

        Mockito.when(repository.findByIsAtivoTrueAndNomeContainingIgnoreCaseOrIsAtivoTrueAndTelefoneContaining("Carlos", "Carlos", PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar("Carlos", PageRequest.of(0, 10));

        Assertions.assertEquals(1, lista.getContent().size());
        Mockito.verify(repository, Mockito.times(1)).findByIsAtivoTrueAndNomeContainingIgnoreCaseOrIsAtivoTrueAndTelefoneContaining("Carlos", "Carlos", PageRequest.of(0, 10));
    }

    @Test
    @DisplayName("Busca com letras e números deve procurar pelo nome")
    void buscaComLetrasENumerosDeveProcurarPeloNome() {
        Page pageMock = new PageImpl<>(List.of(new Cliente(3, "Cliente Editado 1", null, "11988887777", true)));
        Mockito.when(repository.findByIsAtivoTrueAndNomeContainingIgnoreCaseOrIsAtivoTrueAndTelefoneContaining("Editado 1", "Editado 1", PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar("Editado 1", PageRequest.of(0, 10));

        Assertions.assertEquals(1, lista.getContent().size());
        Mockito.verify(repository, Mockito.never()).findByIsAtivoTrueAndTelefoneContaining(Mockito.any(), Mockito.any());
    }

    @Test
    @DisplayName("Celular formatado deve buscar só pelos dígitos")
    void celularFormatadoDeveBuscarPelosDigitos() {
        Page pageMock = new PageImpl<>(List.of(new Cliente(4, "Ana", null, "11999990001", true)));
        Mockito.when(repository.findByIsAtivoTrueAndTelefoneContaining("1199999", PageRequest.of(0, 10))).thenReturn(pageMock);

        Page<Cliente> lista = service.listar("(11) 99999", PageRequest.of(0, 10));

        Assertions.assertEquals(1, lista.getContent().size());
    }

    @Test
    @DisplayName("Busca de inativos deve usar as consultas de inativos")
    void buscaDeInativosDeveUsarConsultasDeInativos() {
        Page pageMock = new PageImpl<>(List.of(new Cliente(5, "Bruno", null, "11999990002", false)));
        Mockito.when(repository.findByIsAtivoFalseAndNomeContainingIgnoreCaseOrIsAtivoFalseAndTelefoneContaining("Bruno", "Bruno", PageRequest.of(0, 10))).thenReturn(pageMock);
        Mockito.when(repository.findByIsAtivoFalseAndTelefoneContaining("1199999", PageRequest.of(0, 10))).thenReturn(pageMock);

        Assertions.assertEquals(1, service.listarInativos("Bruno", PageRequest.of(0, 10)).getContent().size());
        Assertions.assertEquals(1, service.listarInativos("11 99999", PageRequest.of(0, 10)).getContent().size());
        Mockito.verify(repository, Mockito.never()).findAllByIsAtivoTrue(Mockito.any());
    }

    @Test
    @DisplayName("Busca de inativos vazia deve listar todos os inativos")
    void buscaDeInativosVaziaDeveListarTodos() {
        Mockito.when(repository.findAllByIsAtivoFalse(PageRequest.of(0, 10))).thenReturn(new PageImpl<>(List.of()));

        service.listarInativos("  ", PageRequest.of(0, 10));

        Mockito.verify(repository).findAllByIsAtivoFalse(PageRequest.of(0, 10));
    }
}
