package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.ParticipacaoExpedicao;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipacaoExpedicaoJpaRepository extends JpaRepository<ParticipacaoExpedicao, Long> {
    // TODO [2]: Adicionar consultas necessarias para ParticipacaoExpedicao.
}
