package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Caverna;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CavernaJpaRepository extends JpaRepository<Caverna, Long> {
    // TODO [1]: Adicionar consultas necessarias para Caverna.
}
