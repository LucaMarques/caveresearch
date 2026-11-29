package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaRequest;
import br.edu.ifpb.caveresearch.dto.setor.SetorPesquisaResponse;
import br.edu.ifpb.caveresearch.mapper.SetorPesquisaMapper;
import br.edu.ifpb.caveresearch.model.entity.Caverna;
import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import br.edu.ifpb.caveresearch.repository.spring.CavernaJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.SetorPesquisaJpaRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class SetorPesquisaService {
    private final SetorPesquisaJpaRepository setores;
    private final CavernaJpaRepository cavernas;
    private final SetorPesquisaMapper mapper;

    public SetorPesquisaService(SetorPesquisaJpaRepository setores, CavernaJpaRepository cavernas,
            SetorPesquisaMapper mapper) {
        this.setores = setores;
        this.cavernas = cavernas;
        this.mapper = mapper;
    }

    @Transactional
    public SetorPesquisaResponse cadastrar(SetorPesquisaRequest request) {
        Caverna caverna = encontrarCaverna(request.getIdCaverna());
        SetorPesquisa setor = new SetorPesquisa();
        mapper.atualizar(request, setor);
        caverna.addSetor(setor);
        return mapper.paraResponse(setores.saveAndFlush(setor));
    }

    @Transactional(readOnly = true)
    public Page<SetorPesquisaResponse> listar(Pageable pageable) {
        return setores.findAll(pageable).map(mapper::paraResponse);
    }

    @Transactional(readOnly = true)
    public SetorPesquisaResponse buscar(Long id) {
        return mapper.paraResponse(encontrar(id));
    }

    @Transactional
    public SetorPesquisaResponse atualizar(Long id, SetorPesquisaRequest request) {
        SetorPesquisa setor = encontrar(id);
        Caverna novaCaverna = encontrarCaverna(request.getIdCaverna());
        if (!setor.getCaverna().getIdCaverna().equals(novaCaverna.getIdCaverna())
                && (setores.existsByIdSetorAndExpedicoesIsNotEmpty(id)
                || setores.existsByIdSetorAndColetasIsNotEmpty(id))) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Nao e possivel trocar a caverna de um setor vinculado a expedicoes ou coletas");
        }
        mapper.atualizar(request, setor);
        if (!setor.getCaverna().getIdCaverna().equals(novaCaverna.getIdCaverna())) {
            setor.getCaverna().getSetores().remove(setor);
            novaCaverna.addSetor(setor);
        }
        return mapper.paraResponse(setores.saveAndFlush(setor));
    }

    @Transactional
    public void excluir(Long id) {
        SetorPesquisa setor = encontrar(id);
        setor.getCaverna().getSetores().remove(setor);
        setores.delete(setor);
        setores.flush();
    }

    private SetorPesquisa encontrar(Long id) {
        return setores.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Setor de pesquisa nao encontrado"));
    }

    private Caverna encontrarCaverna(Long id) {
        return cavernas.findById(id).orElseThrow(() ->
                new ResponseStatusException(HttpStatus.NOT_FOUND, "Caverna nao encontrada"));
    }
}
