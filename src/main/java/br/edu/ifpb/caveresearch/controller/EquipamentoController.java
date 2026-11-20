package br.edu.ifpb.caveresearch.controller;

import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoRequestDTO;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoResponseDTO;
import br.edu.ifpb.caveresearch.service.EquipamentoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/equipamentos")
public class EquipamentoController {
    // TODO [3]: Implementar CRUD de Equipamento com DTOs, validacao e @PreAuthorize em todas as operacoes.
    private final EquipamentoService service;

    public EquipamentoController(EquipamentoService service) {
        this.service = service;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<EquipamentoResponseDTO> cadastrar(@Valid @RequestBody EquipamentoRequestDTO dto) {
        EquipamentoResponseDTO salvo = service.cadastrar(dto);

        URI uri = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(salvo.idEquipamento())
                .toUri();

        return ResponseEntity.created(uri).body(salvo);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('CONSULTA', 'PESQUISADOR', 'ADMINISTRADOR')")
    public ResponseEntity<List<EquipamentoResponseDTO>> listar() {
        return ResponseEntity.ok(service.listar());
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR', 'CONSULTA')")
    public ResponseEntity<EquipamentoResponseDTO> buscarPorId(
            @PathVariable Long id) {

        return ResponseEntity.ok(service.buscarPorId(id));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<EquipamentoResponseDTO> atualizar(
            @PathVariable Long id,
            @Valid @RequestBody EquipamentoRequestDTO dto) {

        return ResponseEntity.ok(service.atualizar(id, dto));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMINISTRADOR', 'PESQUISADOR')")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {

        service.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
