package com.demo.restdemo.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.demo.restdemo.entity.EmailLog;
import com.demo.restdemo.entity.EmailStatus;

public interface EmailLogRepository extends JpaRepository<EmailLog, Long> {

    Page<EmailLog> findByStatus(EmailStatus status, Pageable pageable);
}
