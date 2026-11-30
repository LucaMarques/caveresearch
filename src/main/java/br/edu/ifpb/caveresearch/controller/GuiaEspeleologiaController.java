package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaRequest;
import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaResponse;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.service.GuiaEspeleologiaService;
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
@RequestMapping("/api/guias-espeleologia")
@Tag(name = "Guias de espeleologia", description = "Gerenciamento de guias de espeleologia")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente ou invalido",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissao",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
})
public class GuiaEspeleologiaController {

  private final GuiaEspeleologiaService service;

  public GuiaEspeleologiaController(GuiaEspeleologiaService service) {
    this.service = service;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Cadastrar guia de espeleologia")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Guia de espeleologia criado com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "CPF ou numero de credencial ja cadastrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<GuiaEspeleologiaResponse> cadastrar(@Valid @RequestBody GuiaEspeleologiaRequest request) {
    GuiaEspeleologiaResponse salvo = service.cadastrar(request);
    URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(salvo.idPessoa())
        .toUri();
    return ResponseEntity.created(uri).body(salvo);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Listar guias de espeleologia com paginacao e ordenacao")
  @ApiResponse(responseCode = "200", description = "Guias de espeleologia listados com sucesso")
  public ResponseEntity<Page<GuiaEspeleologiaResponse>> listar(
      @ParameterObject @PageableDefault(size = 10, sort = "idPessoa") Pageable pageable
  ) {
    return ResponseEntity.ok(service.listar(pageable));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Buscar guia de espeleologia por ID")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Guia de espeleologia encontrado"),
      @ApiResponse(responseCode = "404", description = "Guia de espeleologia nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<GuiaEspeleologiaResponse> buscarPorId(
      @Parameter(description = "ID do guia de espeleologia", example = "1") @PathVariable Long id
  ) {
    return ResponseEntity.ok(service.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Atualizar dados do guia de espeleologia")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Guia de espeleologia atualizado com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Guia de espeleologia nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "CPF ou numero de credencial ja utilizado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<GuiaEspeleologiaResponse> atualizar(
      @Parameter(description = "ID do guia de espeleologia", example = "1") @PathVariable Long id,
      @Valid @RequestBody GuiaEspeleologiaRequest request
  ) {
    return ResponseEntity.ok(service.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Excluir guia de espeleologia")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Guia de espeleologia removido com sucesso", content = @Content),
      @ApiResponse(responseCode = "404", description = "Guia de espeleologia nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Guia possui participacoes ou movimentacoes vinculadas",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<Void> excluir(
      @Parameter(description = "ID do guia de espeleologia", example = "1") @PathVariable Long id
  ) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}
