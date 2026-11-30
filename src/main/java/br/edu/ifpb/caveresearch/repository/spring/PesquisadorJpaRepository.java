package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PesquisadorJpaRepository extends JpaRepository<Pesquisador, Long> {
    boolean existsByRegistroInstitucional(Integer registroInstitucional);

    boolean existsByRegistroInstitucionalAndIdPessoaNot(Integer registroInstitucional, Long idPessoa);
}
