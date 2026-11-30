package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ExpedicaoJpaRepository extends JpaRepository<Expedicao, Long> {
  boolean existsByCodigo(String codigo);

  boolean existsByCodigoAndIdExpedicaoNot(String codigo, Long idExpedicao);

  @Override
  @EntityGraph(attributePaths = {"caverna", "planoSeguranca"})
  Page<Expedicao> findAll(Pageable pageable);

  @EntityGraph(attributePaths = {"caverna", "planoSeguranca", "setores"})
  Optional<Expedicao> findComAssociacoesByIdExpedicao(Long idExpedicao);
}    // TODO [2]: Criar fragmento customizado com Criteria API e filtros dinamicos.
