package br.edu.ifpb.caveresearch.dto.relatorio;

import java.time.LocalDate;
import br.edu.ifpb.caveresearch.model.enums.*;
public record RelatorioFinalResponse(Long idRelatorioFinal, String titulo, String resumo, LocalDate dataSubmissao, Integer numeroTotalPaginas, SituacaoRelatorio situacao, Boolean publicacaoAutorizada, Long idExpedicao, boolean possuiArquivo) { }
