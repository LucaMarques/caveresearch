package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.GuiaEspeleologia;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GuiaEspeleologiaJpaRepository extends JpaRepository<GuiaEspeleologia, Long> {
    boolean existsByNumeroCredencial(Integer numeroCredencial);

    boolean existsByNumeroCredencialAndIdPessoaNot(Integer numeroCredencial, Long idPessoa);
}
