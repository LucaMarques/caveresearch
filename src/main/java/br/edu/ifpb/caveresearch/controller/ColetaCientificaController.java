package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.service.ColetaCientificaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaRequest;
import br.edu.ifpb.caveresearch.dto.coleta.ColetaCientificaResponse;

import java.net.URI;

@RestController
@RequestMapping("/api/coletas-cientificas")
@Tag(name = "Coletas cientificas", description = "Gerenciamento de coletas cientificas")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(
                responseCode = "401",
                description = "Usuário não autenticado",
                content = @Content(
                        schema = @Schema(implementation = ErrorResponse.class)
                )
        ),
        @ApiResponse(
                responseCode = "403",
                description = "Usuário sem permissão",
                content = @Content(
                        schema = @Schema(implementation = ErrorResponse.class)
                )
        ),
        @ApiResponse(
                responseCode = "500",
                description = "Erro interno do servidor",
                content = @Content(
                        schema = @Schema(implementation = ErrorResponse.class)
                )
        )
})
public class ColetaCientificaController {
    private final ColetaCientificaService service;

    public ColetaCientificaController(ColetaCientificaService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar coleta científica")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Coleta científica criada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha de validação",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Pesquisador, setor ou expedição não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito no cadastro de coleta científica",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<ColetaCientificaResponse> cadastrar(@Valid @RequestBody ColetaCientificaRequest request) {
        ColetaCientificaResponse salvo = service.cadastrar(request);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.idColeta())
                .toUri();

        return ResponseEntity.created(uri).body(salvo);
    }

    @Operation(summary = "Listar coletas científicas com paginação e ordenação")
    @ApiResponse(
            responseCode = "200",
            description = "Coletas científicas listadas com sucesso"
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Page<ColetaCientificaResponse>> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "idColeta") Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Buscar coleta científica por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Coleta científica encontrada"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Coleta científica não encontrada",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR', 'CONSULTA')")
    public ResponseEntity<ColetaCientificaResponse> buscarPorId(@PathVariable Long id) {
        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Atualizar coleta científica")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Coleta científica atualizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha de validação",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Coleta científica,pesquisador, setor ou expedição não encontrada",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na atualização da coleta científica",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<ColetaCientificaResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ColetaCientificaRequest request) {
        return ResponseEntity.ok(service.atualizar(id, request));
    }

    @Operation(summary = "Remover coleta científica")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Coleta científica removida com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "ID inválido",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Coleta científica não encontrada",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na exclusão da coleta científica",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
