package br.edu.ifpb.caveresearch.dto.guia;

import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoResponse;

import java.time.LocalDate;

public record GuiaEspeleologiaResponse(
    Long idPessoa,
    String nome,
    String cpf,
    LocalDate dataNascimento,
    String email,
    String telefone,
    boolean situacaoAtiva,
    EnderecoResponse endereco,
    Integer numeroCredencial,
    String nivelCertificacao,
    LocalDate dataValidadeCertificacao,
    int qtdExpedicoesConcluidas
) {
}
