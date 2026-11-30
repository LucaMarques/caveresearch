package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.MovimentacaoEquipamento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimentacaoEquipamentoJpaRepository extends JpaRepository<MovimentacaoEquipamento, Long> {
  boolean existsByExpedicaoIdExpedicao(Long idExpedicao);

  boolean existsByPessoaResponsavelIdPessoa(Long idPessoa);
}