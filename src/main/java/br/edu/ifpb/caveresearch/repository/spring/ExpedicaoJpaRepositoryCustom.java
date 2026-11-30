package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoFiltroRequest;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ExpedicaoJpaRepositoryCustom {
  Page<Expedicao> buscarComFiltros(ExpedicaoFiltroRequest filtro, Pageable pageable);
}
