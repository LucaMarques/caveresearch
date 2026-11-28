package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.PlanoSeguranca;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaResponse;

public interface PlanoSegurancaJpaRepository extends JpaRepository<PlanoSeguranca, Long> {
    @Query("select new br.edu.ifpb.caveresearch.dto.plano.PlanoSegurancaResponse(e.idPlanoSeguranca, e.procedimentosEvacuacao, e.pontoExternoEncontro, e.tempoMaximoSemComunicacaoHoras, e.telefoneEmergencia, e.necessitaEquipeMedica, e.expedicao.idExpedicao, case when e.mapaRota is null then false else true end) from PlanoSeguranca e")
    Page<PlanoSegurancaResponse> listarResumos(Pageable pageable);

    boolean existsByExpedicaoIdExpedicao(Long idExpedicao);
}
