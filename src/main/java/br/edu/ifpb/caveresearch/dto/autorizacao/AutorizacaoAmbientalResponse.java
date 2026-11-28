package br.edu.ifpb.caveresearch.dto.autorizacao;

import java.time.LocalDate;
import br.edu.ifpb.caveresearch.model.enums.*;
public record AutorizacaoAmbientalResponse(Long idAutorizacaoAmbiental, String numero, String orgaoEmissor, LocalDate dataEmissao, LocalDate dataValidade, SituacaoAutorizacao situacao, String observacoes, Long idExpedicao, boolean possuiArquivo) { }
