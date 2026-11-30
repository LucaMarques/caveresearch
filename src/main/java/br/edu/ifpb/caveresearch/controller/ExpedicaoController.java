package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoFiltroRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoRequest;
import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoResponse;
import br.edu.ifpb.caveresearch.exception.ErrorResponse;
import br.edu.ifpb.caveresearch.service.ExpedicaoService;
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
@RequestMapping("/api/expedicoes")
@Tag(name = "Expedicoes", description = "Gerenciamento de expedicoes cientificas e suas associacoes")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
    @ApiResponse(responseCode = "401", description = "Token ausente ou invalido",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
    @ApiResponse(responseCode = "403", description = "Perfil sem permissao",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
})
public class ExpedicaoController {

  private final ExpedicaoService service;

  public ExpedicaoController(ExpedicaoService service) {
    this.service = service;
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Cadastrar expedicao com plano de seguranca obrigatorio e setores")
  @ApiResponses({
      @ApiResponse(responseCode = "201", description = "Expedicao criada com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos ou setor fora da caverna informada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Caverna ou setor nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Codigo de expedicao ja cadastrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ExpedicaoResponse> cadastrar(@Valid @RequestBody ExpedicaoRequest request) {
    ExpedicaoResponse salvo = service.cadastrar(request);
    URI uri = ServletUriComponentsBuilder.fromCurrentRequest()
        .path("/{id}")
        .buildAndExpand(salvo.idExpedicao())
        .toUri();
    return ResponseEntity.created(uri).body(salvo);
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Listar expedicoes com paginacao e ordenacao")
  @ApiResponse(responseCode = "200", description = "Expedicoes listadas com sucesso")
  public ResponseEntity<Page<ExpedicaoResponse>> listar(
      @ParameterObject @PageableDefault(size = 10, sort = "idExpedicao") Pageable pageable
  ) {
    return ResponseEntity.ok(service.listar(pageable));
  }

  @GetMapping("/filtro")
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(
      summary = "Consultar expedicoes dinamicamente com Criteria API, 4 filtros opcionais e paginacao",
      description = "Filtra opcionalmente por titulo parcial, situacao, idCaverna e inicioAPartirDe."
  )
  @ApiResponse(responseCode = "200", description = "Consulta dinamica executada com sucesso")
  public ResponseEntity<Page<ExpedicaoResponse>> filtrar(
      @ParameterObject ExpedicaoFiltroRequest filtro,
      @ParameterObject @PageableDefault(size = 10) Pageable pageable
  ) {
    return ResponseEntity.ok(service.buscarComFiltros(filtro, pageable));
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Buscar expedicao por ID")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Expedicao encontrada"),
      @ApiResponse(responseCode = "404", description = "Expedicao nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ExpedicaoResponse> buscarPorId(
      @Parameter(description = "ID da expedicao", example = "1") @PathVariable Long id
  ) {
    return ResponseEntity.ok(service.buscarPorId(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Atualizar dados da expedicao, setores e plano de seguranca")
  @ApiResponses({
      @ApiResponse(responseCode = "200", description = "Expedicao atualizada com sucesso"),
      @ApiResponse(responseCode = "400", description = "Dados invalidos ou setor fora da caverna",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "404", description = "Expedicao, caverna ou setor nao encontrado",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Conflito de codigo, participantes ou coletas vinculadas",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<ExpedicaoResponse> atualizar(
      @Parameter(description = "ID da expedicao", example = "1") @PathVariable Long id,
      @Valid @RequestBody ExpedicaoRequest request
  ) {
    return ResponseEntity.ok(service.atualizar(id, request));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
  @Operation(summary = "Excluir expedicao e dependentes em cascata (bloqueia se houver movimentacoes)")
  @ApiResponses({
      @ApiResponse(responseCode = "204", description = "Expedicao removida com sucesso", content = @Content),
      @ApiResponse(responseCode = "404", description = "Expedicao nao encontrada",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
      @ApiResponse(responseCode = "409", description = "Expedicao possui movimentacoes de equipamentos vinculadas",
          content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
  })
  public ResponseEntity<Void> excluir(
      @Parameter(description = "ID da expedicao", example = "1") @PathVariable Long id
  ) {
    service.excluir(id);
    return ResponseEntity.noContent().build();
  }
}