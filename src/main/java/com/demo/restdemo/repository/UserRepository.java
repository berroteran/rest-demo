package com.demo.restdemo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.demo.restdemo.entity.User;
import com.demo.restdemo.entity.UserStatus;

public interface UserRepository extends JpaRepository<User, Long> {

    boolean existsByUsernameIgnoreCase(String username);

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    boolean existsByDocumentNumberIgnoreCase(String documentNumber);

    /**
     * Busqueda con filtros opcionales. {@code pattern} llega ya en minusculas y con
     * comodines (%texto%); si es null no se filtra por texto.
     */
    @Query("SELECT u FROM User u "
            + "WHERE (:status IS NULL OR u.status = :status) "
            + "AND (:pattern IS NULL "
            + "     OR LOWER(u.username) LIKE :pattern "
            + "     OR LOWER(u.firstName) LIKE :pattern "
            + "     OR LOWER(u.lastName) LIKE :pattern "
            + "     OR LOWER(u.email) LIKE :pattern "
            + "     OR LOWER(u.documentNumber) LIKE :pattern)")
    Page<User> search(@Param("status") UserStatus status, @Param("pattern") String pattern, Pageable pageable);
}
