package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlanoSegurancaJpaRepository extends JpaRepository<PlanoSeguranca, Long> {
    // TODO [1]: Adicionar consultas necessarias para PlanoSeguranca.
}
