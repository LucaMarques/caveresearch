package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.model.entity.Amostra;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AmostraJpaRepository extends JpaRepository<Amostra, Long> {
    boolean existsByCodigoCampo(String codigoCampo);
    boolean existsByCodigoCampoAndIdAmostraNot(String codigoCampo, Long idAmostra);
}
