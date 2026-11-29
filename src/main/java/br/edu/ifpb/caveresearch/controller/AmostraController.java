package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.amostra.AmostraRequest;
import br.edu.ifpb.caveresearch.dto.amostra.AmostraResponse;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.service.AmostraService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/amostras")
@Tag(name = "Amostras", description = "Gerenciamento de amostras")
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
                responseCode = "404",
                description = "Coleta científica não encontrada",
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
public class AmostraController {
    private final AmostraService service;

    public AmostraController(AmostraService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar Amostra")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Amostra cadastrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha de validacao",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito no cadastro do Amostra",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<AmostraResponse> cadastrar(@Valid @RequestBody AmostraRequest dto) {
        AmostraResponse salvo = service.cadastrar(dto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.idAmostra())
                .toUri();

        return ResponseEntity.created(uri).body(salvo);
    }

    @Operation(summary = "Listar Amostras com paginação e ordenação")
    @ApiResponse(
            responseCode = "200",
            description = "Amostras listados com sucesso"
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Page<AmostraResponse>> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "idAmostra")
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Buscar Amostra por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Amostra encontrado"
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
                    description = "Amostra não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR', 'CONSULTA')")
    public ResponseEntity<AmostraResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Atualizar Amostra")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Amostra atualizado com sucesso"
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
                    description = "Amostra não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na atualização do Amostra",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<AmostraResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AmostraRequest dto) {

        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @Operation(summary = "Excluir Amostra")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Amostra excluído com sucesso",
                    content = @Content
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
                    description = "Amostra não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na exclusão do Amostra",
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
