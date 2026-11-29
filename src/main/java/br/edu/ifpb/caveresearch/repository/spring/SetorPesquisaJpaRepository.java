package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.SetorPesquisa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SetorPesquisaJpaRepository extends JpaRepository<SetorPesquisa, Long> {
    boolean existsByIdSetorAndExpedicoesIsNotEmpty(Long idSetor);
    boolean existsByIdSetorAndColetasIsNotEmpty(Long idSetor);
}
