package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExpedicaoJpaRepository extends JpaRepository<Expedicao, Long> {
    // TODO [2]: Criar fragmento customizado com Criteria API e filtros dinamicos.
}
