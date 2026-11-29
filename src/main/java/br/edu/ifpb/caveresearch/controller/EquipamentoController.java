package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.equipamento.EquipamentoRequest;
import br.edu.ifpb.caveresearch.dto.equipamento.EquipamentoResponse;
import br.edu.ifpb.caveresearch.service.EquipamentoService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springdoc.core.annotations.ParameterObject;

import java.net.URI;

@RestController
@RequestMapping("/api/equipamentos")
@Tag(name = "Equipamentos", description = "Gerenciamento de equipamentos")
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
public class EquipamentoController {
    private final EquipamentoService service;

    public EquipamentoController(EquipamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar equipamento")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Equipamento cadastrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou falha de validação",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito no cadastro do equipamento",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<EquipamentoResponse> cadastrar(@Valid @RequestBody EquipamentoRequest dto) {
        EquipamentoResponse salvo = service.cadastrar(dto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.idEquipamento())
                .toUri();

        return ResponseEntity.created(uri).body(salvo);
    }

    @Operation(summary = "Listar equipamentos com paginação e ordenação")
    @ApiResponse(
            responseCode = "200",
            description = "Equipamentos listados com sucesso"
    )
    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Page<EquipamentoResponse>> listar(
            @ParameterObject @PageableDefault(size = 10, sort = "idEquipamento")
            Pageable pageable) {
        return ResponseEntity.ok(service.listar(pageable));
    }

    @Operation(summary = "Buscar equipamento por ID")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Equipamento encontrado"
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
                    description = "Equipamento não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR', 'CONSULTA')")
    public ResponseEntity<EquipamentoResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @Operation(summary = "Atualizar equipamento")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Equipamento atualizado com sucesso"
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
                    description = "Equipamento não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na atualização do equipamento",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            )
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<EquipamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoRequest dto) {

        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @Operation(summary = "Excluir equipamento")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "204",
                    description = "Equipamento excluído com sucesso",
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
                    description = "Equipamento não encontrado",
                    content = @Content(
                            schema = @Schema(implementation = ErrorResponse.class)
                    )
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito na exclusão do equipamento",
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
