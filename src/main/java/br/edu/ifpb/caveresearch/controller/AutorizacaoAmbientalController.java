package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalRequest;
import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalResponse;
import br.edu.ifpb.caveresearch.service.AutorizacaoAmbientalService;
import br.edu.ifpb.caveresearch.service.ArquivoPdfService;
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
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/autorizacoes-ambientais")
@Tag(name = "Autorizacao ambiental")
@SecurityRequirement(name = "bearerAuth")
@ApiResponses({
        @ApiResponse(responseCode = "401", description = "Token ausente ou invalido", content = @Content),
        @ApiResponse(responseCode = "403", description = "Perfil sem permissao", content = @Content)
})
public class AutorizacaoAmbientalController {
    private final AutorizacaoAmbientalService service;
    private final ArquivoPdfService arquivos;

    public AutorizacaoAmbientalController(AutorizacaoAmbientalService service, ArquivoPdfService arquivos) {
        this.service = service;
        this.arquivos = arquivos;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Cadastrar autorizacao ambiental", responses = {
            @ApiResponse(responseCode = "201", description = "Criado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Expedicao nao encontrada"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public ResponseEntity<AutorizacaoAmbientalResponse> cadastrar(@Valid @RequestBody AutorizacaoAmbientalRequest request) {
        AutorizacaoAmbientalResponse resultado = service.cadastrar(request);
        URI uri = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(resultado.idAutorizacaoAmbiental()).toUri();
        return ResponseEntity.created(uri).body(resultado);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Listar autorizacao ambiental", description = "Aceita page, size e sort.")
    public Page<AutorizacaoAmbientalResponse> listar(@ParameterObject Pageable pageable) { return service.listar(pageable); }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Consultar por identificador", responses = {
            @ApiResponse(responseCode = "200", description = "Encontrado"),
            @ApiResponse(responseCode = "404", description = "Nao encontrado")})
    public AutorizacaoAmbientalResponse buscar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) { return service.buscar(id); }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Atualizar dados", description = "A expedicao vinculada nao pode ser alterada.", responses = {
            @ApiResponse(responseCode = "200", description = "Atualizado"),
            @ApiResponse(responseCode = "400", description = "Dados invalidos"),
            @ApiResponse(responseCode = "404", description = "Nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public AutorizacaoAmbientalResponse atualizar(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id, @Valid @RequestBody AutorizacaoAmbientalRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Excluir", responses = {
            @ApiResponse(responseCode = "204", description = "Removido"),
            @ApiResponse(responseCode = "404", description = "Nao encontrado"),
            @ApiResponse(responseCode = "409", description = "Conflito de integridade")})
    public ResponseEntity<Void> excluir(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) {
        service.excluir(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping(value = "/{id}/arquivo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Enviar ou substituir arquivo PDF de ate 5 MB", responses = {
            @ApiResponse(responseCode = "204", description = "Arquivo salvo"),
            @ApiResponse(responseCode = "400", description = "Arquivo invalido"),
            @ApiResponse(responseCode = "404", description = "Recurso nao encontrado"),
            @ApiResponse(responseCode = "413", description = "Arquivo excede 5 MB")})
    public ResponseEntity<Void> enviarArquivo(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id, @Parameter(description = "Arquivo PDF de ate 5 MB") @RequestPart("arquivo") MultipartFile arquivo) {
        service.salvarArquivo(id, arquivos.ler(arquivo));
        return ResponseEntity.noContent().build();
    }

    @GetMapping(value = "/{id}/arquivo", produces = MediaType.APPLICATION_PDF_VALUE)
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    @Operation(summary = "Baixar arquivo PDF", responses = {
            @ApiResponse(responseCode = "200", description = "Arquivo encontrado"),
            @ApiResponse(responseCode = "404", description = "Recurso ou arquivo nao encontrado")})
    public ResponseEntity<byte[]> baixarArquivo(@Parameter(description = "Identificador do recurso", example = "1") @PathVariable Long id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"autorizacoes-ambientais.pdf\"")
                .body(service.buscarArquivo(id));
    }

    // TODO [3]: Integrar ao tratamento global padronizado de conflitos de integridade.
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> conflito() {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("mensagem", "Operacao viola uma restricao de integridade"));
    }
}
