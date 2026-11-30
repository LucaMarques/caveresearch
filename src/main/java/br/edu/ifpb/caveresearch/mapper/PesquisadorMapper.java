package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorRequest;
import br.edu.ifpb.caveresearch.dto.pesquisador.PesquisadorResponse;
import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoRequest;
import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoResponse;
import br.edu.ifpb.caveresearch.model.embeddable.Endereco;
import br.edu.ifpb.caveresearch.model.entity.Pesquisador;
import org.springframework.stereotype.Component;

@Component
public class PesquisadorMapper {

  public void atualizarEntidade(PesquisadorRequest dto, Pesquisador entidade) {
    entidade.setNome(dto.nome());
    entidade.setCpf(dto.cpf());
    entidade.setDataNascimento(dto.dataNascimento());
    entidade.setEmail(dto.email());
    entidade.setTelefone(dto.telefone());
    entidade.setSituacaoAtiva(dto.situacaoAtiva());
    entidade.setEndereco(paraEndereco(dto.endereco()));
    entidade.setRegistroInstitucional(dto.registroInstitucional());
    entidade.setAreaPrincipalPesquisa(dto.areaPrincipalPesquisa());
    entidade.setTitulacao(dto.titulacao());
    entidade.setValorDiarioBolsa(dto.valorDiarioBolsa());
  }

  public PesquisadorResponse toDTO(Pesquisador p) {
    return new PesquisadorResponse(
        p.getIdPessoa(),
        p.getNome(),
        p.getCpf(),
        p.getDataNascimento(),
        p.getEmail(),
        p.getTelefone(),
        p.isSituacaoAtiva(),
        paraEnderecoResponse(p.getEndereco()),
        p.getRegistroInstitucional(),
        p.getAreaPrincipalPesquisa(),
        p.getTitulacao(),
        p.getValorDiarioBolsa()
    );
  }

  private Endereco paraEndereco(EnderecoRequest dto) {
    if (dto == null) {
      return null;
    }
    return Endereco.builder()
        .logradouro(dto.logradouro())
        .numero(dto.numero())
        .complemento(dto.complemento())
        .bairro(dto.bairro())
        .cidade(dto.cidade())
        .unidadeFederativa(dto.unidadeFederativa())
        .cep(dto.cep())
        .build();
  }

  private EnderecoResponse paraEnderecoResponse(Endereco e) {
    if (e == null) {
      return null;
    }
    return new EnderecoResponse(
        e.getLogradouro(),
        e.getNumero(),
        e.getComplemento(),
        e.getBairro(),
        e.getCidade(),
        e.getUnidadeFederativa(),
        e.getCep()
    );
  }
}
