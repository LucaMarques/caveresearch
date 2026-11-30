package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Pessoa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PessoaJpaRepository extends JpaRepository<Pessoa, Long> {
    boolean existsByCpf(String cpf);

    boolean existsByCpfAndIdPessoaNot(String cpf, Long idPessoa);
}
