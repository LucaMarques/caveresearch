package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.MovimentacaoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEquipamentoJpaRepository extends JpaRepository<MovimentacaoEquipamento, Long> {
    // TODO [3]: Adicionar consultas necessarias para MovimentacaoEquipamento.
}
