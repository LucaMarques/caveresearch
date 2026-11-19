package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PesquisadorJpaRepository extends JpaRepository<Pesquisador, Long> {
    // TODO [2]: Adicionar consultas necessarias para Pesquisador.
}
