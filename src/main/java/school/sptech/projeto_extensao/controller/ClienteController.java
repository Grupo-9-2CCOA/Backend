package school.sptech.projeto_extensao.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import school.sptech.projeto_extensao.mapper.ClienteMapper;
import school.sptech.projeto_extensao.dto.cliente.ClienteRequestDto;
import school.sptech.projeto_extensao.dto.cliente.ClienteResponseDto;
import school.sptech.projeto_extensao.model.Cliente;
import school.sptech.projeto_extensao.service.ClienteService;

@Tag(name = "Clientes", description = "Gestão de clientes do sistema")
@RestController
@RequestMapping("/clientes")
public class ClienteController {
    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @Operation(summary = "Lista todos os clientes", description = "Retorna os clientes ativos. O parâmetro opcional busca filtra por nome ou celular")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "204", description = "Nenhum cliente encontrado")
    })
    @GetMapping
    public ResponseEntity<Page<ClienteResponseDto>> listar(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    page = 0,
                    direction = Sort.Direction.ASC,
                    sort = "nome"
            ) Pageable pageable,
            @RequestParam(required = false) String busca){
        Page<Cliente> clientes = busca == null || busca.isBlank()
                ? clienteService.listar(pageable)
                : clienteService.listar(busca.trim(), pageable);
        if(clientes.isEmpty()){
            return ResponseEntity.status(204).build();
        }
        Page<ClienteResponseDto> responseDto = ClienteMapper.toDto(clientes);
        return ResponseEntity.status(200).body(responseDto);
    }

    @Operation(summary = "Lista clientes inativos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista retornada com sucesso"),
            @ApiResponse(responseCode = "204", description = "Nenhum cliente inativo encontrado")
    })
    @GetMapping("/inativos")
    public ResponseEntity<Page<ClienteResponseDto>> listarInativos(
            @ParameterObject
            @PageableDefault(
                    size = 10,
                    page = 0,
                    direction = Sort.Direction.ASC,
                    sort = "nome"
            ) Pageable pageable,
            @RequestParam(required = false) String busca) {
        Page<Cliente> clientes = busca == null || busca.isBlank()
                ? clienteService.listarInativos(pageable)
                : clienteService.listarInativos(busca.trim(), pageable);
        if (clientes.isEmpty()) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.ok(ClienteMapper.toDto(clientes));
    }

    @Operation(summary = "Busca um cliente por ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente encontrado"),
            @ApiResponse(responseCode = "404", description = "ID não encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> buscarPorId(@PathVariable Integer id){
        Cliente cliente = clienteService.findById(id);
        ClienteResponseDto responseDto = ClienteMapper.toDto(cliente);
        return ResponseEntity.status(200).body(responseDto);
    }

    @Operation(summary = "Cadastra um novo cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Cliente cadastrado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados de requisição inválidos")
    })
    @PostMapping
    public ResponseEntity<ClienteResponseDto> cadastrar(@Valid @RequestBody ClienteRequestDto dto){
        Cliente entidade = ClienteMapper.toEntity(dto);
        Cliente clienteCadastrado = clienteService.cadastrar(entidade);
        ClienteResponseDto resposta = ClienteMapper.toDto(clienteCadastrado);
        return ResponseEntity.status(201).body(resposta);
    }

    @Operation(summary = "Inativa um cliente (Exclusão lógica)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente inativado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Erro ao processar a inativação"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado"),
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Void> inativarCliente(@PathVariable Integer id){
        Boolean resposta = clienteService.deletar(id);
        if(!resposta){
            return ResponseEntity.status(400).build();
        }
        return ResponseEntity.status(200).build();
    }

    @Operation(summary = "Reativa um cliente inativo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente reativado com sucesso"),
            @ApiResponse(responseCode = "400", description = "Erro ao processar a inativação"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    @PatchMapping("/{id}/reativar")
    public ResponseEntity<Void> reativarCliente(@PathVariable Integer id) {
        Boolean resposta = clienteService.reativar(id);
        if(!resposta){
            return ResponseEntity.status(400).build();
        }
        return ResponseEntity.status(200).build();
    }

    @Operation(summary = "Atualiza os dados de um cliente")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Cliente atualizado com sucesso"),
            @ApiResponse(responseCode = "404", description = "Cliente não encontrado")
    })
    @PutMapping("/{id}")
    public ResponseEntity<ClienteResponseDto> atualizar(
            @RequestBody @Valid ClienteRequestDto cliente,
            @PathVariable Integer id
    ){
        ClienteResponseDto resposta = ClienteMapper.toDto(clienteService.atualizar(id, ClienteMapper.toEntity(cliente)));
        return ResponseEntity.status(200).body(resposta);
    }
}
