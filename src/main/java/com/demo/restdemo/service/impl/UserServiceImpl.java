package com.demo.restdemo.service.impl;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import com.demo.restdemo.dto.user.UserCreateRequest;
import com.demo.restdemo.dto.user.UserResponse;
import com.demo.restdemo.dto.user.UserUpdateRequest;
import com.demo.restdemo.entity.User;
import com.demo.restdemo.entity.UserStatus;
import com.demo.restdemo.exception.BusinessException;
import com.demo.restdemo.exception.DataPersistenceException;
import com.demo.restdemo.exception.DuplicateResourceException;
import com.demo.restdemo.exception.ErrorCode;
import com.demo.restdemo.exception.ResourceNotFoundException;
import com.demo.restdemo.mapper.UserMapper;
import com.demo.restdemo.repository.EmployeeFileRepository;
import com.demo.restdemo.repository.UserRepository;
import com.demo.restdemo.response.PageResponse;
import com.demo.restdemo.service.UserService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final EmployeeFileRepository employeeFileRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional
    public UserResponse create(UserCreateRequest request) {
        String username = request.getUsername().trim().toLowerCase(Locale.ROOT);
        String email = normalizeEmail(request.getEmail());
        String documentNumber = request.getDocumentNumber().trim().toUpperCase(Locale.ROOT);

        if (userRepository.existsByUsernameIgnoreCase(username)) {
            throw new DuplicateResourceException(ErrorCode.USER_USERNAME_DUPLICATED,
                    "Ya existe un usuario con el username '" + username + "'");
        }
        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException(ErrorCode.USER_EMAIL_DUPLICATED,
                    "Ya existe un usuario con el correo '" + email + "'");
        }
        if (userRepository.existsByDocumentNumberIgnoreCase(documentNumber)) {
            throw new DuplicateResourceException(ErrorCode.USER_DOCUMENT_DUPLICATED,
                    "Ya existe un usuario con el documento '" + documentNumber + "'");
        }

        User user = new User();
        user.setUsername(username);
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setDocumentNumber(documentNumber);
        user.setPhone(trimToNull(request.getPhone()));
        user.setStatus(UserStatus.ACTIVE);

        User saved = persist(user);
        log.info("Usuario creado id={} username={}", saved.getId(), saved.getUsername());
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        return userMapper.toResponse(getOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> search(UserStatus status, String search, int page, int size) {
        String pattern = StringUtils.hasText(search)
                ? "%" + search.trim().toLowerCase(Locale.ROOT) + "%"
                : null;
        Page<User> result = userRepository.search(status, pattern, PageRequest.of(page, size, Sort.by("id")));
        List<UserResponse> content = result.getContent().stream()
                .map(userMapper::toResponse)
                .collect(Collectors.toList());
        return PageResponse.from(result, content);
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserUpdateRequest request) {
        User user = getOrThrow(id);
        String email = normalizeEmail(request.getEmail());

        if (userRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException(ErrorCode.USER_EMAIL_DUPLICATED,
                    "Ya existe otro usuario con el correo '" + email + "'");
        }

        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setEmail(email);
        user.setPhone(trimToNull(request.getPhone()));

        User saved = persist(user);
        log.info("Usuario actualizado id={}", saved.getId());
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public UserResponse changeStatus(Long id, UserStatus status) {
        User user = getOrThrow(id);
        user.setStatus(status);
        User saved = persist(user);
        log.info("Usuario id={} cambio a estado {}", saved.getId(), status);
        return userMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public void delete(Long id) {
        User user = getOrThrow(id);

        // Regla de negocio: un usuario con expediente no se elimina, se inactiva.
        if (employeeFileRepository.existsByUserId(id)) {
            throw new BusinessException(ErrorCode.USER_HAS_EMPLOYEE_FILE,
                    "El usuario " + id + " tiene un expediente asociado y no puede eliminarse; inactivelo en su lugar");
        }

        try {
            userRepository.delete(user);
            userRepository.flush();
        } catch (DataIntegrityViolationException ex) {
            throw new DuplicateResourceException(ErrorCode.DATA_INTEGRITY_VIOLATION, ex);
        } catch (DataAccessException ex) {
            throw new DataPersistenceException(ErrorCode.USER_DELETE_ERROR, ex);
        }
        log.info("Usuario eliminado id={}", id);
    }

    // ------------------------------------------------------------------

    private User getOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(ErrorCode.USER_NOT_FOUND,
                        "No existe un usuario con id " + id));
    }

    /**
     * Graba y hace flush dentro del try para que cualquier error de base de datos salga
     * aqui (y no al cerrar la transaccion) y se pueda traducir a una excepcion catalogada.
     */
    private User persist(User user) {
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException ex) {
            // Dos peticiones simultaneas pueden pasar la validacion previa; la restriccion UNIQUE decide.
            throw new DuplicateResourceException(ErrorCode.DATA_INTEGRITY_VIOLATION, ex);
        } catch (DataAccessException ex) {
            throw new DataPersistenceException(ErrorCode.USER_SAVE_ERROR, ex);
        }
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        return StringUtils.hasText(value) ? value.trim() : null;
    }
}
