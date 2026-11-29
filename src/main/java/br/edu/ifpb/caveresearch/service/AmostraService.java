package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.amostra.AmostraRequest;
import br.edu.ifpb.caveresearch.dto.amostra.AmostraResponse;
import br.edu.ifpb.caveresearch.mapper.AmostraMapper;
import br.edu.ifpb.caveresearch.exception.ConflictException;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.exception.ResourceNotFoundException;
import br.edu.ifpb.caveresearch.model.entity.Amostra;
import br.edu.ifpb.caveresearch.model.entity.ColetaCientifica;
import br.edu.ifpb.caveresearch.repository.spring.AmostraJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ColetaCientificaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AmostraService {
    private final AmostraJpaRepository repository;
    private final ColetaCientificaJpaRepository coletaRepository;
    private final AmostraMapper mapper;

    public AmostraService(
            AmostraJpaRepository repository,
            ColetaCientificaJpaRepository coletaRepository,
            AmostraMapper mapper) {

        this.repository = repository;
        this.coletaRepository = coletaRepository;
        this.mapper = mapper;
    }

    @Transactional
    public AmostraResponse cadastrar(AmostraRequest dto) {
        validarDados(dto);

        if (repository.existsByCodigoCampo(dto.codigoCampo())) {
            throw new ConflictException("Código de campo já cadastrado");
        }

        ColetaCientifica coleta = encontrarColeta(dto.idColeta());

        Amostra amostra = mapper.toEntity(dto);

        amostra.setIdAmostra(null);
        coleta.addAmostra(amostra);

        Amostra salvo = repository.save(amostra);

        return mapper.toDTO(salvo);
    }

    @Transactional(readOnly = true)
    public Page<AmostraResponse> listar(Pageable pageable) {

        return repository.findAll(pageable)
                .map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public AmostraResponse buscarPorId(Long id) {

        Amostra amostra = encontrar(id);

        return mapper.toDTO(amostra);
    }

    @Transactional
    public AmostraResponse atualizar(Long id, AmostraRequest dto) {

        Amostra amostra = encontrar(id);

        validarDados(dto);

        if (repository.existsByCodigoCampoAndIdAmostraNot(dto.codigoCampo(), id)) {
            throw new ConflictException("Código de campo já utilizado por outra amostra");
        }

        ColetaCientifica coleta = encontrarColeta(dto.idColeta());

        if (!amostra.getColeta().getIdColeta().equals(coleta.getIdColeta())) {
            throw new ConflictException("Não é permitido alterar a coleta de uma amostra");
        }

        amostra.setCodigoCampo(dto.codigoCampo());
        amostra.setMassaOuVolume(dto.massaOuVolume());
        amostra.setUnidadeMedida(dto.unidadeMedida());
        amostra.setDataAcondicionamento(dto.dataAcondicionamento());
        amostra.setCategoria(dto.categoria());
        amostra.setCondicaoConservacao(dto.condicaoConservacao());
        amostra.setMaterialPerigoso(dto.materialPerigoso());
        amostra.setObservacoes(dto.observacoes());

        return mapper.toDTO(repository.save(amostra));
    }

    @Transactional
    public void excluir(Long id) {
        Amostra amostra = encontrar(id);
        amostra.getColeta().getAmostras().remove(amostra);
        repository.delete(amostra);
    }

    private Amostra encontrar(Long id) {

        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Amostra não encontrada: " + id
                ));
    }

    private ColetaCientifica encontrarColeta(Long id) {

        return coletaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Coleta científica não encontrada: " + id
                ));
    }

    private void validarDados(AmostraRequest dto) {

        if (dto.massaOuVolume() == null
                || dto.massaOuVolume().signum() <= 0) {

            throw new InvalidDataException(
                    "A massa ou volume deve ser maior que zero"
            );
        }

        if (dto.idColeta() == null) {
            throw new InvalidDataException(
                    "A coleta científica deve ser informada"
            );
        }
    }
}
