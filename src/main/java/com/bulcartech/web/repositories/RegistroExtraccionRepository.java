package com.bulcartech.web.repositories;
import com.bulcartech.web.entities.extraccion.RegistroExtraccion; import org.springframework.data.domain.*; import org.springframework.data.jpa.repository.*; import org.springframework.data.repository.query.Param; import java.time.LocalDate;
public interface RegistroExtraccionRepository extends JpaRepository<RegistroExtraccion,Long>{
 @EntityGraph(attributePaths={"cantera","producto","producto.unidadMedida","almacenDestino","operador","operador.persona","maquina","usuario"})
 @Query("select r from RegistroExtraccion r where (:desde is null or r.fecha>=:desde) and (:hasta is null or r.fecha<=:hasta) and (:canteraId is null or r.cantera.id=:canteraId) and (:almacenId is null or r.almacenDestino.id=:almacenId)")
 Page<RegistroExtraccion> search(@Param("desde") LocalDate desde,@Param("hasta") LocalDate hasta,@Param("canteraId") Long canteraId,@Param("almacenId") Long almacenId,Pageable pageable);
}
