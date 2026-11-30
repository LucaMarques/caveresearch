package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface ExpedicaoJpaRepository extends JpaRepository<Expedicao, Long>, ExpedicaoJpaRepositoryCustom {
  boolean existsByCodigo(String codigo);

  boolean existsByCodigoAndIdExpedicaoNot(String codigo, Long idExpedicao);

  @Lock(LockModeType.PESSIMISTIC_WRITE)
  @Query("select e from Expedicao e where e.idExpedicao = :id")
  Optional<Expedicao> findByIdForUpdate(@Param("id") Long id);

  @Override
  @EntityGraph(attributePaths = {"caverna", "planoSeguranca"})
  Page<Expedicao> findAll(Pageable pageable);

  @EntityGraph(attributePaths = {"caverna", "planoSeguranca", "setores"})
  Optional<Expedicao> findComAssociacoesByIdExpedicao(Long idExpedicao);
}
