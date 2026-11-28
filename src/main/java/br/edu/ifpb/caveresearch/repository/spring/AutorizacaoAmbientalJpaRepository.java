package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.AutorizacaoAmbiental;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalResponse;

public interface AutorizacaoAmbientalJpaRepository extends JpaRepository<AutorizacaoAmbiental, Long> {
    @Query("select new br.edu.ifpb.caveresearch.dto.autorizacao.AutorizacaoAmbientalResponse(e.idAutorizacaoAmbiental, e.numero, e.orgaoEmissor, e.dataEmissao, e.dataValidade, e.situacao, e.observacoes, e.expedicao.idExpedicao, case when e.arquivoPdfAssinado is null then false else true end) from AutorizacaoAmbiental e")
    Page<AutorizacaoAmbientalResponse> listarResumos(Pageable pageable);

    boolean existsByExpedicaoIdExpedicao(Long idExpedicao);
}
