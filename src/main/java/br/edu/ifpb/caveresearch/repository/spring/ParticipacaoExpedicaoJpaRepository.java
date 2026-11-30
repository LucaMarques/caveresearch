package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.ParticipacaoExpedicao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ParticipacaoExpedicaoJpaRepository extends JpaRepository<ParticipacaoExpedicao, Long> {

  boolean existsByExpedicaoIdExpedicaoAndPessoaIdPessoa(Long idExpedicao, Long idPessoa);

  long countByExpedicaoIdExpedicao(Long idExpedicao);

  boolean existsByPessoaIdPessoa(Long idPessoa);

  @Override
  @EntityGraph(attributePaths = {"expedicao", "pessoa"})
  Page<ParticipacaoExpedicao> findAll(Pageable pageable);

  @EntityGraph(attributePaths = {"expedicao", "pessoa"})
  Optional<ParticipacaoExpedicao> findComAssociacoesByIdParticipacaoExpedicao(Long id);
}