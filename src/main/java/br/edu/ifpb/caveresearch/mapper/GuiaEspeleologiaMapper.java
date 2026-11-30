package br.edu.ifpb.caveresearch.mapper;

import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaRequest;
import br.edu.ifpb.caveresearch.dto.guia.GuiaEspeleologiaResponse;
import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoRequest;
import br.edu.ifpb.caveresearch.dto.pessoa.EnderecoResponse;
import br.edu.ifpb.caveresearch.model.embeddable.Endereco;
import br.edu.ifpb.caveresearch.model.entity.GuiaEspeleologia;
import org.springframework.stereotype.Component;

@Component
public class GuiaEspeleologiaMapper {

  public void atualizarEntidade(GuiaEspeleologiaRequest dto, GuiaEspeleologia entidade) {
    entidade.setNome(dto.nome());
    entidade.setCpf(dto.cpf());
    entidade.setDataNascimento(dto.dataNascimento());
    entidade.setEmail(dto.email());
    entidade.setTelefone(dto.telefone());
    entidade.setSituacaoAtiva(dto.situacaoAtiva());
    entidade.setEndereco(paraEndereco(dto.endereco()));
    entidade.setNumeroCredencial(dto.numeroCredencial());
    entidade.setNivelCertificacao(dto.nivelCertificacao());
    entidade.setDataValidadeCertificacao(dto.dataValidadeCertificacao());
    entidade.setQtdExpedicoesConcluidas(dto.qtdExpedicoesConcluidas());
  }

  public GuiaEspeleologiaResponse toDTO(GuiaEspeleologia g) {
    return new GuiaEspeleologiaResponse(
        g.getIdPessoa(),
        g.getNome(),
        g.getCpf(),
        g.getDataNascimento(),
        g.getEmail(),
        g.getTelefone(),
        g.isSituacaoAtiva(),
        paraEnderecoResponse(g.getEndereco()),
        g.getNumeroCredencial(),
        g.getNivelCertificacao(),
        g.getDataValidadeCertificacao(),
        g.getQtdExpedicoesConcluidas()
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
