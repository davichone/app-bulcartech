package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.comercial.Pagos;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.TypedQuery;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Fetch;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PagosRepositoryCustomImpl implements PagosRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public Page<Pagos> buscarHistorial(String estado, String texto, LocalDateTime desde,
                                       LocalDateTime hastaExclusivo, Pageable pageable) {
        CriteriaBuilder criteria = entityManager.getCriteriaBuilder();

        CriteriaQuery<Pagos> query = criteria.createQuery(Pagos.class);
        Root<Pagos> pago = query.from(Pagos.class);
        pago.fetch("venta", JoinType.INNER);
        pago.fetch("cuentaFinanciera", JoinType.INNER);
        query.select(pago).where(predicados(criteria, pago, estado, texto, desde, hastaExclusivo)
                .toArray(Predicate[]::new));
        query.orderBy(criteria.desc(pago.get("createdAt")), criteria.desc(pago.get("id")));

        TypedQuery<Pagos> typedQuery = entityManager.createQuery(query);
        typedQuery.setFirstResult(Math.toIntExact(pageable.getOffset()));
        typedQuery.setMaxResults(pageable.getPageSize());
        List<Pagos> resultados = typedQuery.getResultList();

        CriteriaQuery<Long> countQuery = criteria.createQuery(Long.class);
        Root<Pagos> countRoot = countQuery.from(Pagos.class);
        countQuery.select(criteria.count(countRoot)).where(predicados(criteria, countRoot, estado, texto, desde,
                hastaExclusivo).toArray(Predicate[]::new));
        long total = entityManager.createQuery(countQuery).getSingleResult();

        return new PageImpl<>(resultados, pageable, total);
    }

    private List<Predicate> predicados(CriteriaBuilder criteria, Root<Pagos> pago, String estado,
                                       String texto, LocalDateTime desde, LocalDateTime hastaExclusivo) {
        List<Predicate> predicados = new ArrayList<>();
        if (estado != null && !estado.isBlank())
            predicados.add(criteria.equal(pago.get("statusMp"), estado));
        if (desde != null)
            predicados.add(criteria.greaterThanOrEqualTo(pago.get("createdAt"), desde));
        if (hastaExclusivo != null)
            predicados.add(criteria.lessThan(pago.get("createdAt"), hastaExclusivo));
        if (texto != null && !texto.isBlank()) {
            String patron = "%" + texto.trim().toLowerCase(java.util.Locale.ROOT) + "%";
            predicados.add(criteria.or(
                    criteria.like(criteria.lower(pago.get("venta").get("codigo")), patron),
                    criteria.like(criteria.lower(pago.get("paymentId")), patron),
                    criteria.like(criteria.lower(pago.get("preferenceId")), patron),
                    criteria.like(criteria.lower(pago.get("externalReference")), patron)
            ));
        }
        return predicados;
    }
}
