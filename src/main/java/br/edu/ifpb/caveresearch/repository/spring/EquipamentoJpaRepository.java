package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Equipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EquipamentoJpaRepository extends JpaRepository<Equipamento, Long> {
    boolean existsByCodigoPatrimonial(String codigoPatrimonial);
    boolean existsByCodigoPatrimonialAndIdEquipamentoNot(String codigoPatrimonial, Long idEquipamento);
}
