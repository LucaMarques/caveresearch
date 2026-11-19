package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.AutorizacaoAmbiental;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AutorizacaoAmbientalJpaRepository extends JpaRepository<AutorizacaoAmbiental, Long> {
    // TODO [1]: Adicionar consultas necessarias para AutorizacaoAmbiental.
}
