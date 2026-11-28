package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.RelatorioFinal;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RelatorioFinalJpaRepository extends JpaRepository<RelatorioFinal, Long> {
    boolean existsByExpedicaoIdExpedicao(Long idExpedicao);
}
