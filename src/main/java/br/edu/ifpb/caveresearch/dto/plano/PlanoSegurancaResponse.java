package br.edu.ifpb.caveresearch.dto.plano;

public record PlanoSegurancaResponse(Long idPlanoSeguranca, String procedimentosEvacuacao, String pontoExternoEncontro, Integer tempoMaximoSemComunicacaoHoras, String telefoneEmergencia, Boolean necessitaEquipeMedica, Long idExpedicao, boolean possuiArquivo) { }
