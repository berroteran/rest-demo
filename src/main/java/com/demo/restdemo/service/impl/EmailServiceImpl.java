package com.demo.restdemo.service.impl;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.demo.restdemo.dto.email.EmailRequest;
import com.demo.restdemo.dto.email.EmailResponse;
import com.demo.restdemo.entity.EmailLog;
import com.demo.restdemo.entity.EmailStatus;
import com.demo.restdemo.exception.CommunicationException;
import com.demo.restdemo.exception.DataPersistenceException;
import com.demo.restdemo.exception.ErrorCode;
import com.demo.restdemo.exception.ResourceNotFoundException;
import com.demo.restdemo.mail.EmailMessage;
import com.demo.restdemo.mail.EmailSender;
import com.demo.restdemo.mapper.EmailMapper;
import com.demo.restdemo.repository.EmailLogRepository;
import com.demo.restdemo.response.PageResponse;
import com.demo.restdemo.service.EmailService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private static final int MAX_ERROR_LENGTH = 500;

    private final EmailLogRepository emailLogRepository;
    private final EmailSender emailSender;
    private final EmailMapper emailMapper;

    /**
     * A proposito NO es @Transactional: el registro del intento debe quedar grabado
     * aunque el envio falle (cada save confirma por separado), y no se mantiene una
     * transaccion de base de datos abierta mientras se espera al servidor de correo.
     */
    @Override
    public EmailResponse send(EmailRequest request) {
        EmailLog emailLog = new EmailLog();
        emailLog.setRecipients(emailMapper.join(request.getTo()));
        emailLog.setCcRecipients(emailMapper.join(request.getCc()));
        emailLog.setSubject(request.getSubject().trim());
        emailLog.setBody(request.getBody());
        emailLog.setHtml(request.isHtml());
        emailLog.setStatus(EmailStatus.PENDING);
        emailLog = saveLog(emailLog);

        EmailMessage message = EmailMessage.builder()
                .to(request.getTo())
                .cc(request.getCc())
                .subject(emailLog.getSubject())
                .body(request.getBody())
                .html(request.isHtml())
                .build();

        try {
            emailSender.send(message);
        } catch (CommunicationException ex) {
            emailLog.setStatus(EmailStatus.FAILED);
            emailLog.setErrorMessage(rootMessage(ex));
            emailLog = saveLog(emailLog);
            log.error("Fallo el envio del correo id={}: {}", emailLog.getId(), emailLog.getErrorMessage());

            // Este mensaje es detalle interno: va al log. El consumidor recibe BE-300 y un mensaje generico.
            throw new CommunicationException(ErrorCode.EMAIL_SEND_ERROR,
                    "No fue posible enviar el correo; el intento quedo registrado con id " + emailLog.getId()
                            + " y estado FAILED", ex);
        }

        emailLog.setStatus(EmailStatus.SENT);
        emailLog.setSentAt(LocalDateTime.now());
        emailLog = saveLog(emailLog);
        log.info("Correo enviado id={} destinatarios={}", emailLog.getId(), request.getTo().size());
        return emailMapper.toResponse(emailLog);
    }

    @Override
    @Transactional(readOnly = true)
    public EmailResponse findById(Long id) {
        return emailLogRepository.findById(id)
                .map(emailMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMAIL_NOT_FOUND,
                        "No existe un registro de correo con id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<EmailResponse> search(EmailStatus status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"));
        Page<EmailLog> result = status != null
                ? emailLogRepository.findByStatus(status, pageable)
                : emailLogRepository.findAll(pageable);
        List<EmailResponse> content = result.getContent().stream()
                .map(emailMapper::toResponse)
                .collect(Collectors.toList());
        return PageResponse.from(result, content);
    }

    // ------------------------------------------------------------------

    private EmailLog saveLog(EmailLog emailLog) {
        try {
            return emailLogRepository.saveAndFlush(emailLog);
        } catch (DataAccessException ex) {
            throw new DataPersistenceException(ErrorCode.EMAIL_LOG_SAVE_ERROR, ex);
        }
    }

    private String rootMessage(Throwable ex) {
        Throwable root = ex;
        while (root.getCause() != null && root.getCause() != root) {
            root = root.getCause();
        }
        String message = root.getClass().getSimpleName() + ": " + root.getMessage();
        return message.length() > MAX_ERROR_LENGTH ? message.substring(0, MAX_ERROR_LENGTH) : message;
    }
}
