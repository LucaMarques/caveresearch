package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetorPesquisaJpaRepository extends JpaRepository<SetorPesquisa, Long> {
    // TODO [1]: Adicionar consultas necessarias para SetorPesquisa.
}
