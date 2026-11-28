package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaRequest;
import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaResponse;
import br.edu.ifpb.caveresearch.service.SetorPesquisaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import org.springdoc.core.annotations.ParameterObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.Map;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/setores-pesquisa")
@Tag(name = "Setores de pesquisa", description = "Cadastro e consulta de setores de cavernas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Token ausente ou invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content)
})
public class SetorPesquisaController {
    private final SetorPesquisaService service;

    public SetorPesquisaController(SetorPesquisaService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Cadastrar setor", responses = {
            @ApiResponse(responseCode = "201", description = "Setor criado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Caverna nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public ResponseEntity<SetorPesquisaResponse> cadastrar(@Valid @RequestBody SetorPesquisaRequest request) {
        SetorPesquisaResponse resultado = service.cadastrar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(resultado.idSetor()).toUri();
        return ResponseEntity.created(uri).body(resultado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Listar setores", description = "Aceita page, size e sort para paginacao e ordenacao.")
    public Page<SetorPesquisaResponse> listar(@ParameterObject Pageable pageable) { return service.listar(pageable); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Consultar setor", responses = {
            @ApiResponse(responseCode = "200", description = "Setor encontrado"),
            @ApiResponse(responseCode = "404", description = "Setor nao encontrado")})
    public SetorPesquisaResponse buscar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) { return service.buscar(id); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Substituir dados do setor", responses = {
            @ApiResponse(responseCode = "200", description = "Setor atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Setor ou caverna nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public SetorPesquisaResponse atualizar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id, @Valid @RequestBody SetorPesquisaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Excluir setor", responses = {
            @ApiResponse(responseCode = "204", description = "Setor removido"),
            @ApiResponse(responseCode = "404", description = "Setor nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Setor possui dados vinculados")})
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // TODO [3]: Integrar ao tratamento global padronizado de conflitos de integridade.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", "Operacao viola uma restricao de integridade"));
    }
}
