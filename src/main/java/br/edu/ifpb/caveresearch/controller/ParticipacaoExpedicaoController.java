package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.participacao.ParticipacaoExpedicaoResponse;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.service.ParticipacaoExpedicaoService;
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
@RequestMapping("/api/participacoes-expedicao")
@Tag(name = "Participacoes em expedicao", description = "Gerenciamento de participantes vinculados as expedicoes")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente ou invalido",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissao",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
})
public class ParticipacaoExpedicaoController {

  private final ParticipacaoExpedicaoService service;

  public ParticipacaoExpedicaoController(ParticipacaoExpedicaoService service) {
    this.service = service;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Cadastrar participacao em expedicao")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Participacao criada com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos ou pessoa inativa",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Expedicao ou pessoa nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Pessoa ja inscrita na expedicao ou limite maximo atingido",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ParticipacaoExpedicaoResponse> cadastrar(
      @Valid @RequestBody ParticipacaoExpedicaoRequest request
  ) {
    ParticipacaoExpedicaoResponse salvo = service.cadastrar(request);
    URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(salvo.idParticipacaoExpedicao())
        .toUri();
    return ResponseEntity.created(uri).body(salvo);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Listar participacoes em expedicao com paginacao e ordenacao")
  @ApiResponse(responseCode = "200", description = "Participacoes listadas com sucesso")
  public ResponseEntity<Page<ParticipacaoExpedicaoResponse>> listar(
      @ParameterObject @PageableDefault(size = 10, sort = "idParticipacaoExpedicao") Pageable pageable
  ) {
    return ResponseEntity.ok(service.listar(pageable));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Buscar participacao em expedicao por ID")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participacao encontrada"),
      @ApiResponse(responseCode = "404", description = "Participacao nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ParticipacaoExpedicaoResponse> buscarPorId(
      @Parameter(description = "ID da participacao", example = "1") @PathVariable Long id
  ) {
    return ResponseEntity.ok(service.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Atualizar dados da participacao em expedicao")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Participacao atualizada com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Participacao, expedicao ou pessoa nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Tentativa de alterar expedicao ou pessoa vinculada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ParticipacaoExpedicaoResponse> atualizar(
      @Parameter(description = "ID da participacao", example = "1") @PathVariable Long id,
      @Valid @RequestBody ParticipacaoExpedicaoRequest request
  ) {
    return ResponseEntity.ok(service.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Excluir participacao em expedicao")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Participacao removida com sucesso", content = @Content),
      @ApiResponse(responseCode = "404", description = "Participacao nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<Void> excluir(
      @Parameter(description = "ID da participacao", example = "1") @PathVariable Long id
  ) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}