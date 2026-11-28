package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.RelatorioFinal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalResponse;

public interface RelatorioFinalJpaRepository extends JpaRepository<RelatorioFinal, Long> {
    @Query("select new br.edu.ifpb.caveresearch.dto.relatorio.RelatorioFinalResponse(e.idRelatorioFinal, e.titulo, e.resumo, e.dataSubmissao, e.numeroTotalPaginas, e.situacao, e.publicacaoAutorizada, e.expedicao.idExpedicao, case when e.arquivoCompleto is null then false else true end) from RelatorioFinal e")
    Page<RelatorioFinalResponse> listarResumos(Pageable pageable);

    boolean existsByExpedicaoIdExpedicao(Long idExpedicao);
}
