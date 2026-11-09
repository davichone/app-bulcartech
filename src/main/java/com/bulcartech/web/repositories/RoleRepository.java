package com.bulcartech.web.repositories;

import com.bulcartech.web.entities.seguridad.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Optional<Role> findFirstByNombreIgnoreCase(String nombre);
    List<Role> findAllByOrderByNombreAsc();
    @org.springframework.data.jpa.repository.Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
    @org.springframework.data.jpa.repository.Query("select r from Role r where upper(r.nombre) = 'ADMIN'")
    Optional<Role> lockAdministrator();
}
