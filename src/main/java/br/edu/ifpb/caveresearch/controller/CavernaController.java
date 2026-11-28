package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.caverna.CavernaRequest;
import br.edu.ifpb.caveresearch.dto.caverna.CavernaResponse;
import br.edu.ifpb.caveresearch.service.CavernaService;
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
@RequestMapping("/api/cavernas")
@Tag(name = "Cavernas", description = "Cadastro e consulta de cavernas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Token ausente ou invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content)
})
public class CavernaController {
    private final CavernaService service;

    public CavernaController(CavernaService service) { this.service = service; }

    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Cadastrar caverna", responses = {
            @ApiResponse(responseCode = "201", description = "Caverna criada"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public ResponseEntity<CavernaResponse> cadastrar(@Valid @RequestBody CavernaRequest request) {
        CavernaResponse resultado = service.cadastrar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(resultado.idCaverna()).toUri();
        return ResponseEntity.created(uri).body(resultado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Listar cavernas", description = "Aceita page, size e sort para paginacao e ordenacao.")
    public Page<CavernaResponse> listar(@ParameterObject Pageable pageable) { return service.listar(pageable); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Consultar caverna", responses = {
            @ApiResponse(responseCode = "200", description = "Caverna encontrada"),
            @ApiResponse(responseCode = "404", description = "Caverna nao encontrada")})
    public CavernaResponse buscar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) { return service.buscar(id); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Substituir dados da caverna", responses = {
            @ApiResponse(responseCode = "200", description = "Caverna atualizada"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Caverna nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public CavernaResponse atualizar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id, @Valid @RequestBody CavernaRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Excluir caverna", responses = {
            @ApiResponse(responseCode = "204", description = "Caverna removida"),
            @ApiResponse(responseCode = "404", description = "Caverna nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Caverna possui dados vinculados")})
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    // TODO [3]: Substituir pelo tratamento global padronizado de conflitos de integridade.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", "Operacao viola uma restricao de integridade"));
    }
}
