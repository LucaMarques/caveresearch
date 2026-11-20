package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.mapper.EquipamentoMapper;
import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import br.edu.ifpb.caveresearch.repository.EquipamentoRepository;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoRequestDTO;
import br.edu.ifpb.caveresearch.repository.spring.EquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class EquipamentoService {
    private final EquipamentoJpaRepository repository;
    private final EquipamentoMapper mapper;

    public EquipamentoService(EquipamentoJpaRepository repository, EquipamentoMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public EquipamentoResponseDTO cadastrar(EquipamentoRequestDTO dto) {
        Equipamento equipamento = mapper.toEntity(dto);
        equipamento.setIdEquipamento(null);

        Equipamento salvo = repository.save(equipamento);
        return mapper.toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public List<EquipamentoResponseDTO> listar() {
        return repository.findAll()
                .stream()
                .map(mapper::toDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    public EquipamentoResponseDTO buscarPorId(Long id) {
        Equipamento equipamento = encontrar(id);
        return mapper.toDTO(equipamento);
    }

    @Transactional
    public EquipamentoResponseDTO atualizar(
            Long id, EquipamentoRequestDTO dto) {

        Equipamento equipamento = encontrar(id);

        equipamento.setCodigoPatrimonial(dto.codigoPatrimonial());
        equipamento.setNomeEquipamento(dto.nomeEquipamento());
        equipamento.setTipoEquipamento(dto.tipoEquipamento());
        equipamento.setFabricante(dto.fabricante());
        equipamento.setValorAquisicao(dto.valorAquisicao());
        equipamento.setDataCompra(dto.dataCompra());
        equipamento.setDataUltimaManutencao(dto.dataUltimaManutencao());
        equipamento.setSituacaoEquipamento(dto.situacaoEquipamento());
        equipamento.setExigeCalibracao(dto.exigeCalibracao());

        return mapper.toDTO(repository.save(equipamento));
    }

    @Transactional
    public void excluir(Long id) {
        Equipamento equipamento = encontrar(id);
        repository.delete(equipamento);
    }

    private Equipamento encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipamento não encontrado: " + id
                ));
    }
}
