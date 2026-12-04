package school.sptech.projeto_extensao.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import school.sptech.projeto_extensao.exception.EntidadeNaoEncontradaException;
import school.sptech.projeto_extensao.model.Cliente;
import school.sptech.projeto_extensao.repository.ClienteRepository;

@Service
public class ClienteService {
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = clienteRepository;
    }

    public Page<Cliente> listar(Pageable pageable){
        return clienteRepository.findAllByIsAtivoTrue(pageable);
    }

    public Page<Cliente> listar(String filtros, Pageable pageable) {
        if (filtros == null || filtros.isBlank()) {
            return clienteRepository.findAllByIsAtivoTrue(pageable);
        }

        if (ehBuscaPorTelefone(filtros)) {
            return clienteRepository.findByIsAtivoTrueAndTelefoneContaining(filtros.replaceAll("\\D", ""), pageable);
        } else {
            return clienteRepository.findByIsAtivoTrueAndNomeContainingIgnoreCaseOrIsAtivoTrueAndTelefoneContaining(filtros, filtros, pageable);
        }
    }

    public Page<Cliente> listarInativos(Pageable pageable) {
        return clienteRepository.findAllByIsAtivoFalse(pageable);
    }

    public Page<Cliente> listarInativos(String filtros, Pageable pageable) {
        if (filtros == null || filtros.isBlank()) {
            return clienteRepository.findAllByIsAtivoFalse(pageable);
        }

        if (ehBuscaPorTelefone(filtros)) {
            return clienteRepository.findByIsAtivoFalseAndTelefoneContaining(filtros.replaceAll("\\D", ""), pageable);
        }
        return clienteRepository.findByIsAtivoFalseAndNomeContainingIgnoreCaseOrIsAtivoFalseAndTelefoneContaining(filtros, filtros, pageable);
    }

    private boolean ehBuscaPorTelefone(String filtros) {
        return !filtros.replaceAll("\\D", "").isEmpty() && !filtros.matches(".*\\p{L}.*");
    }

    public Cliente findById(Integer id){
        return clienteRepository.findById(id)
                .orElseThrow(() -> new EntidadeNaoEncontradaException("Cliente %d não encontrado".formatted(id)));
    }

    public Cliente cadastrar(Cliente cliente){
        cliente.setIsAtivo(true);
        return clienteRepository.save(cliente);
    }

    public Boolean deletar(Integer id) {
        return ativarDesativarCliente(id, false);
    }

    public Boolean reativar(Integer id) {
        return ativarDesativarCliente(id, true);
    }

    public Boolean ativarDesativarCliente(Integer id, Boolean ativado){
        Cliente cliente = findById(id);
        if (ativado && !cliente.getIsAtivo()){
            cliente.setIsAtivo(true);
            clienteRepository.save(cliente);
            return true;
        } else if (!ativado && cliente.getIsAtivo()){
            cliente.setIsAtivo(false);
            clienteRepository.save(cliente);
            return true;
        }

        return false;
    }

    public Cliente atualizar(Integer id, Cliente cliente) {
        if (!clienteRepository.existsById(id)) {
            throw new EntidadeNaoEncontradaException("Cliente %d não encontrado".formatted(id));
        }

        Cliente clienteAtualizado = clienteRepository.findById(id).get();
        clienteAtualizado.setNome(cliente.getNome());
        clienteAtualizado.setTelefone(cliente.getTelefone());
        clienteAtualizado.setCpf(cliente.getCpf());

        return clienteRepository.save(clienteAtualizado);
    }
}
