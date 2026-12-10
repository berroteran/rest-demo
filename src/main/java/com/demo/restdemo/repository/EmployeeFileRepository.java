package com.demo.restdemo.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.restdemo.entity.EmployeeFile;

public interface EmployeeFileRepository extends JpaRepository<EmployeeFile, Long> {

    boolean existsByUserId(Long userId);

    boolean existsByFileNumberIgnoreCase(String fileNumber);

    @EntityGraph(attributePaths = "user")
    Optional<EmployeeFile> findWithUserById(Long id);

    @EntityGraph(attributePaths = "user")
    Optional<EmployeeFile> findByFileNumberIgnoreCase(String fileNumber);

    @EntityGraph(attributePaths = "user")
    Optional<EmployeeFile> findByUserId(Long userId);
}
