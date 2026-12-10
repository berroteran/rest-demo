package com.demo.restdemo.service.impl;

import java.time.Year;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.demo.restdemo.dto.employeefile.EmployeeFileRequest;
import com.demo.restdemo.dto.employeefile.EmployeeFileResponse;
import com.demo.restdemo.entity.EmployeeFile;
import com.demo.restdemo.entity.EmployeeFileStatus;
import com.demo.restdemo.entity.User;
import com.demo.restdemo.entity.UserStatus;
import com.demo.restdemo.exception.BusinessException;
import com.demo.restdemo.exception.DataPersistenceException;
import com.demo.restdemo.exception.DuplicateResourceException;
import com.demo.restdemo.exception.ErrorCode;
import com.demo.restdemo.exception.ResourceNotFoundException;
import com.demo.restdemo.mapper.EmployeeFileMapper;
import com.demo.restdemo.repository.EmployeeFileRepository;
import com.demo.restdemo.repository.UserRepository;
import com.demo.restdemo.service.EmployeeFileService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmployeeFileServiceImpl implements EmployeeFileService {

    private final EmployeeFileRepository employeeFileRepository;
    private final UserRepository userRepository;
    private final EmployeeFileMapper employeeFileMapper;

    @Override
    @Transactional
    public EmployeeFileResponse create(EmployeeFileRequest request) {
        Long userId = request.getUserId();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND,
                        "No existe un usuario con id " + userId));

        // Reglas de negocio
        if (user.getStatus() != UserStatus.ACTIVE) {
            throw new BusinessException(ErrorCode.USER_INACTIVE,
                    "No se puede crear un expediente para el usuario " + userId + " porque esta inactivo");
        }
        if (employeeFileRepository.existsByUserId(userId)) {
            throw new DuplicateResourceException(ErrorCode.EMPLOYEE_FILE_USER_DUPLICATED,
                    "El usuario " + userId + " ya tiene un expediente");
        }

        EmployeeFile file = new EmployeeFile();
        file.setFileNumber(resolveFileNumber(request.getFileNumber()));
        file.setUser(user);
        file.setPosition(request.getPosition().trim());
        file.setDepartment(request.getDepartment().trim());
        file.setHireDate(request.getHireDate());
        file.setSalary(request.getSalary());
        file.setContractType(request.getContractType());
        file.setStatus(EmployeeFileStatus.ACTIVE);
        file.setNotes(StringUtils.hasText(request.getNotes()) ? request.getNotes().trim() : null);

        EmployeeFile saved;
        try {
            saved = employeeFileRepository.saveAndFlush(file);
        } catch (DataIntegrityViolationException ex) {
            // Dos peticiones simultaneas pueden pasar la validacion previa; la restriccion UNIQUE decide.
            throw new DuplicateResourceException(ErrorCode.DATA_INTEGRITY_VIOLATION, ex);
        } catch (DataAccessException ex) {
            throw new DataPersistenceException(ErrorCode.EMPLOYEE_FILE_SAVE_ERROR, ex);
        }

        log.info("Expediente creado id={} numero={} usuario={}", saved.getId(), saved.getFileNumber(), userId);
        return employeeFileMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeFileResponse findById(Long id) {
        return employeeFileRepository.findWithUserById(id)
                .map(employeeFileMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMPLOYEE_FILE_NOT_FOUND,
                        "No existe un expediente con id " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeFileResponse findByFileNumber(String fileNumber) {
        return employeeFileRepository.findByFileNumberIgnoreCase(fileNumber.trim())
                .map(employeeFileMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMPLOYEE_FILE_NOT_FOUND,
                        "No existe un expediente con numero " + fileNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeFileResponse findByUserId(Long userId) {
        if (!userRepository.existsById(userId)) {
            throw new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND, "No existe un usuario con id " + userId);
        }
        return employeeFileRepository.findByUserId(userId)
                .map(employeeFileMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.EMPLOYEE_FILE_NOT_FOUND,
                        "El usuario " + userId + " no tiene expediente"));
    }

    // ------------------------------------------------------------------

    /** Usa el numero enviado (validando que no exista) o genera uno nuevo EXP-AAAA-NNNNNN. */
    private String resolveFileNumber(String requested) {
        if (StringUtils.hasText(requested)) {
            String fileNumber = requested.trim().toUpperCase(Locale.ROOT);
            if (employeeFileRepository.existsByFileNumberIgnoreCase(fileNumber)) {
                throw new DuplicateResourceException(ErrorCode.EMPLOYEE_FILE_NUMBER_DUPLICATED,
                        "Ya existe un expediente con el numero " + fileNumber);
            }
            return fileNumber;
        }
        String generated;
        do {
            generated = String.format("EXP-%d-%06d", Year.now().getValue(),
                    ThreadLocalRandom.current().nextInt(1_000_000));
        } while (employeeFileRepository.existsByFileNumberIgnoreCase(generated));
        return generated;
    }
}
