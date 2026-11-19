package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipamentoJpaRepository extends JpaRepository<Equipamento, Long> {
    // TODO [3]: Adicionar consultas necessarias para Equipamento.
}
