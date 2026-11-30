package br.edu.ifpb.caveresearch.dto.pessoa;

public record EnderecoResponse(
    String logradouro,
    String numero,
    String complemento,
    String bairro,
    String cidade,
    String unidadeFederativa,
    String cep
) {
}
