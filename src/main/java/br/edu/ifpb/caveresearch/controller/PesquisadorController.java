package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorRequest;
import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorResponse;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.service.PesquisadorService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
@RequestMapping("/api/pesquisadores")
@Tag(name = "Pesquisadores", description = "Gerenciamento de pesquisadores")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente ou invalido",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissao",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
})
public class PesquisadorController {

  private final PesquisadorService service;

  public PesquisadorController(PesquisadorService service) {
    this.service = service;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Cadastrar pesquisador")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Pesquisador criado com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "CPF ou registro institucional ja cadastrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<PesquisadorResponse> cadastrar(@Valid @RequestBody PesquisadorRequest request) {
    PesquisadorResponse salvo = service.cadastrar(request);
    URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(salvo.idPessoa())
        .toUri();
    return ResponseEntity.created(uri).body(salvo);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Listar pesquisadores com paginacao e ordenacao")
  @ApiResponse(responseCode = "200", description = "Pesquisadores listados com sucesso")
  public ResponseEntity<Page<PesquisadorResponse>> listar(
      @ParameterObject @PageableDefault(size = 10, sort = "idPessoa") Pageable pageable
  ) {
    return ResponseEntity.ok(service.listar(pageable));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Buscar pesquisador por ID")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Pesquisador encontrado"),
      @ApiResponse(responseCode = "404", description = "Pesquisador nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<PesquisadorResponse> buscarPorId(
      @Parameter(description = "ID do pesquisador", example = "1") @PathVariable Long id
  ) {
    return ResponseEntity.ok(service.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Atualizar dados do pesquisador")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Pesquisador atualizado com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Pesquisador nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "CPF ou registro institucional ja utilizado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<PesquisadorResponse> atualizar(
      @Parameter(description = "ID do pesquisador", example = "1") @PathVariable Long id,
      @Valid @RequestBody PesquisadorRequest request
  ) {
    return ResponseEntity.ok(service.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Excluir pesquisador")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Pesquisador removido com sucesso", content = @Content),
      @ApiResponse(responseCode = "404", description = "Pesquisador nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Pesquisador possui participacoes, coletas ou movimentacoes vinculadas",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<Void> excluir(
      @Parameter(description = "ID do pesquisador", example = "1") @PathVariable Long id
  ) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
