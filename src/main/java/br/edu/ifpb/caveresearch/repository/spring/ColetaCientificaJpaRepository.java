package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.ColetaCientifica;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ColetaCientificaJpaRepository extends JpaRepository<ColetaCientifica, Long> {
    // TODO [3]: Adicionar consultas necessarias para ColetaCientifica.
}
