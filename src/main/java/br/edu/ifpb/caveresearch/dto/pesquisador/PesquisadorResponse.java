package br.edu.ifpb.caveresearch.dto.pesquisador;

import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoResponse;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PesquisadorResponse(
    Long idPessoa,
    String nome,
    String cpf,
    LocalDate dataNascimento,
    String email,
    String telefone,
    boolean situacaoAtiva,
    EnderecoResponse endereco,
    Integer registroInstitucional,
    String areaPrincipalPesquisa,
    String titulacao,
    BigDecimal valorDiarioBolsa
) {
}
