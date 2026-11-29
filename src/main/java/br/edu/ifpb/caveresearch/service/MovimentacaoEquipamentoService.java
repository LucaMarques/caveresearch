package br.edu.ifpb.caveresearch.service;

import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoRequest;
import br.edu.ifpb.caveresearch.dto.movimentacaoEquipamento.MovimentacaoEquipamentoResponse;
import br.edu.ifpb.caveresearch.mapper.MovimentacaoEquipamentoMapper;
import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import br.edu.ifpb.caveresearch.model.entity.MovimentacaoEquipamento;
import br.edu.ifpb.caveresearch.model.entity.Pessoa;
import br.edu.ifpb.caveresearch.repository.spring.EquipamentoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.ExpedicaoJpaRepository;
import br.edu.ifpb.caveresearch.repository.spring.MovimentacaoEquipamentoJpaRepository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import br.edu.ifpb.caveresearch.repository.spring.PessoaJpaRepository;

@Service
public class MovimentacaoEquipamentoService {
    private final MovimentacaoEquipamentoJpaRepository repository;
    private final MovimentacaoEquipamentoMapper mapper;
    private final EquipamentoJpaRepository equipamentoRepository;
    private final ExpedicaoJpaRepository expedicaoRepository;
    private final PessoaJpaRepository pessoaRepository;

    public MovimentacaoEquipamentoService(
            MovimentacaoEquipamentoJpaRepository repository,
            MovimentacaoEquipamentoMapper mapper,
            EquipamentoJpaRepository equipamentoRepository,
            ExpedicaoJpaRepository expedicaoRepository,
            PessoaJpaRepository pessoaRepository
    ) {
        this.repository = repository;
        this.mapper = mapper;
        this.equipamentoRepository = equipamentoRepository;
        this.expedicaoRepository = expedicaoRepository;
        this.pessoaRepository = pessoaRepository;
    }

    @Transactional
    public MovimentacaoEquipamentoResponse cadastrar(MovimentacaoEquipamentoRequest dto) {
        validarDatas(dto);
        validarDevolucao(dto);
        MovimentacaoEquipamento movimentacao = mapper.toEntity(dto);
        vincularRelacionamentos(movimentacao, dto);
        return mapper.toDTO(repository.saveAndFlush(movimentacao));
    }

    @Transactional(readOnly = true)
    public Page<MovimentacaoEquipamentoResponse> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(mapper::toDTO);
    }

    @Transactional(readOnly = true)
    public MovimentacaoEquipamentoResponse findById(Long id) {
        MovimentacaoEquipamento movimentacao = buscarPorId(id);
        return mapper.toDTO(movimentacao);
    }

    private MovimentacaoEquipamento buscarPorId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Movimentação de equipamento não encontrada"));
    }

    @Transactional
    public MovimentacaoEquipamentoResponse update(Long id, MovimentacaoEquipamentoRequest dto) {
        MovimentacaoEquipamento movimentacao = buscarPorId(id);

        validarDatas(dto);
        validarDevolucao(dto);

        movimentacao.setDataHoraRetirada(dto.dataHoraRetirada());
        movimentacao.setDataHoraDevolucaoPrevista(dto.dataHoraDevolucaoPrevista());

        movimentacao.setDataHoraDevolucaoEfetiva(dto.dataHoraDevolucaoEfetiva());

        movimentacao.setEstadoSaida(dto.estadoSaida());
        movimentacao.setEstadoRetorno(dto.estadoRetorno());
        movimentacao.setCustoAvaria(dto.custoAvaria());

        vincularRelacionamentos(movimentacao, dto);

        return mapper.toDTO(repository.saveAndFlush(movimentacao));
    }

    @Transactional
    public void delete(Long id) {
        MovimentacaoEquipamento movimentacao = buscarPorId(id);
        movimentacao.getEquipamento().getMovimentacoes().remove(movimentacao);
        movimentacao.getExpedicao().getMovimentacoesEquipamento().remove(movimentacao);
        movimentacao.getPessoaResponsavel().getMovimentacoesEquipamento().remove(movimentacao);
        repository.delete(movimentacao);
        repository.flush();
    }

    private void validarDatas(MovimentacaoEquipamentoRequest dto) {
        if (dto.dataHoraDevolucaoPrevista().isBefore(dto.dataHoraRetirada())) {

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A devolução prevista não pode ser anterior à retirada");
        }

        if (dto.dataHoraDevolucaoEfetiva() != null && dto.dataHoraDevolucaoEfetiva().isBefore(dto.dataHoraRetirada())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A devolução efetiva não pode ser anterior à retirada");
        }
    }

    private void vincularRelacionamentos(
            MovimentacaoEquipamento movimentacao,
            MovimentacaoEquipamentoRequest dto) {

        Equipamento equipamento = equipamentoRepository
                .findById(dto.idEquipamento())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento não encontrado"));

        Expedicao expedicao = expedicaoRepository.findById(dto.idExpedicao())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Expedição não encontrada"));

        Pessoa pessoa = pessoaRepository.findById(dto.idPessoaResponsavel())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Pessoa responsável não encontrada"));

        if (movimentacao.getEquipamento() != equipamento) {
            if (movimentacao.getEquipamento() != null) {
                movimentacao.getEquipamento().getMovimentacoes().remove(movimentacao);
            }
            equipamento.addMovimentacao(movimentacao);
        }
        if (movimentacao.getExpedicao() != expedicao) {
            if (movimentacao.getExpedicao() != null) {
                movimentacao.getExpedicao().getMovimentacoesEquipamento().remove(movimentacao);
            }
            expedicao.addMovimentacaoEquipamento(movimentacao);
        }
        if (movimentacao.getPessoaResponsavel() != pessoa) {
            if (movimentacao.getPessoaResponsavel() != null) {
                movimentacao.getPessoaResponsavel().getMovimentacoesEquipamento().remove(movimentacao);
            }
            pessoa.addMovimentacaoEquipamento(movimentacao);
        }
    }

    private void validarDevolucao(MovimentacaoEquipamentoRequest dto) {
        if (dto.dataHoraDevolucaoEfetiva() != null && (dto.estadoRetorno() == null || dto.estadoRetorno().isBlank())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Informe o estado do equipamento na devolução");
        }

        if (dto.dataHoraDevolucaoEfetiva() == null && dto.estadoRetorno() != null && !dto.estadoRetorno().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível informar o estado de retorno sem devolução");
        }

        if (dto.dataHoraDevolucaoEfetiva() == null && dto.custoAvaria() != null && dto.custoAvaria().signum() > 0) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Não é possível registrar custo de avaria sem devolução");
        }
    }
}
