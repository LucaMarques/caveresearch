package br.edu.ifpb.caveresearch.repository.spring;

import br.edu.ifpb.caveresearch.dto.expedicao.ExpedicaoFiltroRequest;
import br.edu.ifpb.caveresearch.exception.InvalidDataException;
import br.edu.ifpb.caveresearch.model.entity.Expedicao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.query.QueryUtils;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Repository
public class ExpedicaoJpaRepositoryImpl implements ExpedicaoJpaRepositoryCustom {

  @PersistenceContext
  private EntityManager entityManager;

  @Override
  public Page<Expedicao> buscarComFiltros(ExpedicaoFiltroRequest filtro, Pageable pageable) {
    CriteriaBuilder cb = entityManager.getCriteriaBuilder();

    // 1. Consulta principal paginada (com fetch de caverna e planoSeguranca para evitar N+1)
    CriteriaQuery<Expedicao> query = cb.createQuery(Expedicao.class);
    Root<Expedicao> expedicao = query.from(Expedicao.class);
    expedicao.fetch("caverna", JoinType.INNER);
    expedicao.fetch("planoSeguranca", JoinType.LEFT);

    List<Predicate> filtrosPrincipais = criarPredicados(filtro, cb, expedicao);
    query.where(filtrosPrincipais.toArray(new Predicate[0]));
    Set<String> ordenaveis = Set.of("idExpedicao", "codigo", "titulo", "inicioPrevisto", "terminoPrevisto", "situacao", "orcamentoAprovado");
    pageable.getSort().forEach(order -> {
      if (!ordenaveis.contains(order.getProperty())) {
        throw new InvalidDataException("Campo de ordenacao invalido: " + order.getProperty());
      }
    });
    query.orderBy(pageable.getSort().isSorted()
        ? QueryUtils.toOrders(pageable.getSort(), expedicao, cb)
        : List.of(cb.asc(expedicao.get("inicioPrevisto")), cb.asc(expedicao.get("idExpedicao"))));

    TypedQuery<Expedicao> typedQuery = entityManager.createQuery(query);
    typedQuery.setFirstResult((int) pageable.getOffset());
    typedQuery.setMaxResults(pageable.getPageSize());
    List<Expedicao> conteudo = typedQuery.getResultList();

    // 2. Consulta de contagem total (COUNT) para a paginacao
    CriteriaQuery<Long> countQuery = cb.createQuery(Long.class);
    Root<Expedicao> countRoot = countQuery.from(Expedicao.class);
    countQuery.select(cb.count(countRoot));

    List<Predicate> filtrosContagem = criarPredicados(filtro, cb, countRoot);
    countQuery.where(filtrosContagem.toArray(new Predicate[0]));

    Long total = entityManager.createQuery(countQuery).getSingleResult();

    return new PageImpl<>(conteudo, pageable, total);
  }

  private List<Predicate> criarPredicados(
      ExpedicaoFiltroRequest filtro,
      CriteriaBuilder cb,
      Root<Expedicao> expedicao
  ) {
    List<Predicate> predicates = new ArrayList<>();

    if (filtro == null) {
      return predicates;
    }

    // Filtro 1: Titulo parcial (LIKE ignorando maiusculas/minusculas)
    if (filtro.titulo() != null && !filtro.titulo().isBlank()) {
      String padrao = "%" + filtro.titulo().trim().toLowerCase() + "%";
      predicates.add(cb.like(cb.lower(expedicao.get("titulo")), padrao));
    }

    // Filtro 2: Situacao da expedicao (igualdade com Enum)
    if (filtro.situacao() != null) {
      predicates.add(cb.equal(expedicao.get("situacao"), filtro.situacao()));
    }

    // Filtro 3: ID da Caverna (navegacao pelo relacionamento ManyToOne)
    if (filtro.idCaverna() != null) {
      predicates.add(cb.equal(expedicao.get("caverna").get("idCaverna"), filtro.idCaverna()));
    }

    // Filtro 4: Data/hora de inicio previsto a partir de (>=)
    if (filtro.inicioAPartirDe() != null) {
      predicates.add(cb.greaterThanOrEqualTo(expedicao.get("inicioPrevisto"), filtro.inicioAPartirDe()));
    }

    return predicates;
  }
}
