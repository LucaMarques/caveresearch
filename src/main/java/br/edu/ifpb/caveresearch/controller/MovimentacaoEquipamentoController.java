package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoRequest;
import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoResponse;
import br.edu.ifpb.caveresearch.service.MovimentacaoEquipamentoService;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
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
@RequestMapping("/api/movimentacoes-equipamento")
@Tag(name = "Movimentações de equipamentos")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(
                responseCode = "401",
                description = "Usuário não autenticado",
                content = @Content(schema = @Schema(
                        implementation = ErrorResponse.class))
        ),
        @ApiResponse(
                responseCode = "403",
                description = "Usuário sem permissão",
                content = @Content(schema = @Schema(
                        implementation = ErrorResponse.class))
        )
})
public class MovimentacaoEquipamentoController {
    private final MovimentacaoEquipamentoService service;

    public MovimentacaoEquipamentoController(MovimentacaoEquipamentoService service) {
        this.service = service;
    }

    @Operation(summary = "Cadastrar movimentação de equipamento")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Movimentação cadastrada"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Relacionamento não encontrado"
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "Conflito de integridade"
            )
    })
    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<MovimentacaoEquipamentoResponse> cadastrar(
            @Valid @RequestBody MovimentacaoEquipamentoRequest dto) {

        MovimentacaoEquipamentoResponse response = service.cadastrar(dto);

        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(response.idMovimentacao())
                .toUri();

        return ResponseEntity.created(location).body(response);
    }

    @Operation(summary = "Listar movimentações de equipamentos")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "Movimentações encontradas"
            ),
    })
    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Page<MovimentacaoEquipamentoResponse>> listar(@ParameterObject
            @PageableDefault(size = 10, sort = "idMovimentacao") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @Operation(summary = "Buscar movimentação por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Movimentação encontrada"),
            @ApiResponse(responseCode = "404",
                    description = "Movimentação não encontrada")
    })
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<MovimentacaoEquipamentoResponse> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.findById(id));
    }

    @Operation(summary = "Atualizar movimentação de equipamento")
    @ApiResponses({
            @ApiResponse(responseCode = "200",
                    description = "Movimentação atualizada"),
            @ApiResponse(responseCode = "400",
                    description = "Dados inválidos"),
            @ApiResponse(responseCode = "404",
                    description = "Recurso não encontrado"),
            @ApiResponse(responseCode = "409",
                    description = "Conflito de integridade")
    })
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<MovimentacaoEquipamentoResponse> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MovimentacaoEquipamentoRequest dto) {

        return ResponseEntity.ok(service.update(id, dto));
    }

    @Operation(summary = "Excluir movimentação de equipamento")
    @ApiResponses({
            @ApiResponse(responseCode = "204",
                    description = "Movimentação excluída"),
            @ApiResponse(responseCode = "404",
                    description = "Movimentação não encontrada"),
            @ApiResponse(responseCode = "409",
                    description = "Conflito de integridade")
    })
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
