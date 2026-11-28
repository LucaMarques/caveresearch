package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.mapper.EquipamentoMapper;
import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoRequestDTO;
import br.edu.ifpb.caveresearch.repository.spring.EquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.dto.equipamento.EquipamentoResponseDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
        validarDados(dto);

        if (repository.existsByCodigoPatrimonial(dto.codigoPatrimonial())) {
            throw new ConflictException(
                    "Código patrimonial já cadastrado"
            );
        }

        Equipamento equipamento = mapper.toEntity(dto);
        equipamento.setIdEquipamento(null);

        Equipamento salvo = repository.save(equipamento);
        return mapper.toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public Page<EquipamentoResponseDTO> listar(Pageable pageable) {
        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public EquipamentoResponseDTO buscarPorId(Long id) {
        Equipamento equipamento = encontrar(id);
        return mapper.toDTO(equipamento);
    }

    @Transactional
    public EquipamentoResponseDTO atualizar(Long id, EquipamentoRequestDTO dto) {
        Equipamento equipamento = encontrar(id);

        validarDados(dto);

        if (repository.existsByCodigoPatrimonialAndIdEquipamentoNot(dto.codigoPatrimonial(), id)) {
            throw new ConflictException("Código patrimonial já utilizado por outro equipamento");
        }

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

        if (!equipamento.getMovimentacoes().isEmpty()) {
            throw new ConflictException("Equipamento possui movimentações associadas");
        }

        repository.delete(equipamento);
    }

    private Equipamento encontrar(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Equipamento não encontrado: " + id
                ));
    }

    private void validarDados(EquipamentoRequestDTO dto) {
        if (dto.dataUltimaManutencao() != null && dto.dataUltimaManutencao().isBefore(dto.dataCompra())) {
            throw new InvalidDataException("A data da manutenção não pode ser anterior à compra");
        }
    }
}
