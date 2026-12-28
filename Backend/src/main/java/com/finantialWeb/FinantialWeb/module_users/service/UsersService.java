package com.finantialWeb.FinantialWeb.module_users.service;

import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.finantialWeb.FinantialWeb.module_users.controller.model.ChangePasswordDto;
import com.finantialWeb.FinantialWeb.module_users.controller.model.RegisterUserDto;
import com.finantialWeb.FinantialWeb.module_users.controller.model.UpdateUserDto;
import com.finantialWeb.FinantialWeb.module_users.controller.model.UserDto;
import com.finantialWeb.FinantialWeb.module_users.data.UserJpaRepository;
import com.finantialWeb.FinantialWeb.module_users.data.model.User;
import com.finantialWeb.FinantialWeb.module_users.utils.exceptions.*;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class UsersService {

    private final UserJpaRepository useRepository;
    private final PasswordEncoder passwordEncoder;

    public Optional<User> findByUsernameOrMail(String login) {
        return useRepository.findByUsernameOrMail(login, login);
    }

    public Optional<User> findByUsername(String username) {
        return useRepository.findByUsername(username);
    }

    public User findById(Long userId) {
        return useRepository.findById(userId).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND + userId));
    }

    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication.getName();

        return findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));
    }

    public Long getTokenVersion(Long userId) {
        User user = findById(userId);

        return user.getTokenVersion();
    }

    public UserSecurityData findSecurityDataById(Long userId) {
        User user = findById(userId);

        return new UserSecurityData(user.getUsername(), user.getTokenVersion());
    }

    public UserDto register(RegisterUserDto registerDto) {
        if (useRepository.existsByUsername(registerDto.getUsername()) || (useRepository.existsByMail(registerDto.getMail()))) {
            throw new UserAlreadyExistsException(ExceptionsUsers.USER_ALREADY_EXISTS);
        }

        if (!isPasswordLengthValid(registerDto.getPassword())) {
            throw new InvalidPasswordException(ExceptionsUsers.INVALID_PASSWORD);
        }

        User user = User.builder()
                            .username(registerDto.getUsername())
                            .password(passwordEncoder.encode(registerDto.getPassword()))
                            .mail(registerDto.getMail())
                            .name(registerDto.getName())
                            .surname(registerDto.getSurname())
                            .birthday(registerDto.getBirthday())
                            .build();

        User savedUser = useRepository.save(user);

        return UserDto.from(savedUser);
    }

    public UserDto login(String login, String password) {
        User user = findByUsernameOrMail(login).orElseThrow(() -> new InvalidCredentialsException(ExceptionsUsers.USER_INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED));

        if (!isPasswordLengthValid(password) || !passwordEncoder.matches(password, user.getPassword())) {
            throw new InvalidCredentialsException(ExceptionsUsers.USER_INVALID_CREDENTIALS, HttpStatus.UNAUTHORIZED);
        }

        return UserDto.from(user);
    }

    public UserDto update(String username, UpdateUserDto updateUserDto) {
        User user = findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));

        if ((!user.getUsername().equals(updateUserDto.getUsername()) && useRepository.existsByUsername(updateUserDto.getUsername()))
                || (!user.getMail().equals(updateUserDto.getMail()) && useRepository.existsByMail(updateUserDto.getMail()))) {
            throw new UserAlreadyExistsException(ExceptionsUsers.USER_ALREADY_EXISTS);
        }

        user.update(updateUserDto);
        User updatedUser = useRepository.save(user);

        return UserDto.from(updatedUser);
    }

    public void delete(String username) {
        User user = findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));

        useRepository.delete(user);
    }

    public void changePassword(String username, ChangePasswordDto changePwdDto) {
        User user = findByUsername(username).orElseThrow(() -> new UserNotFoundException(ExceptionsUsers.USER_NOT_FOUND));

        if (!isPasswordLengthValid(changePwdDto.getCurrentPassword()) || !isPasswordLengthValid(changePwdDto.getNewPassword())) {
            throw new InvalidPasswordException(ExceptionsUsers.INVALID_PASSWORD);
        }

        if (!passwordEncoder.matches(changePwdDto.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException(ExceptionsUsers.INVALID_PASSWORD);
        }

        if (!changePwdDto.getNewPassword().equals(changePwdDto.getConfirmationPassword())) {
            throw new InvalidPasswordException(ExceptionsUsers.PASSWORDS_DO_NOT_MATCH);
        }

        if (passwordEncoder.matches(changePwdDto.getNewPassword(), user.getPassword())) {
            throw new InvalidPasswordException(ExceptionsUsers.INVALID_PASSWORD);
        }

        user.setPassword(passwordEncoder.encode(changePwdDto.getNewPassword()));
        user.setTokenVersion(user.getTokenVersion() + 1);

        useRepository.save(user);
    }

    private boolean isPasswordLengthValid(String password) {
        return (password.getBytes(StandardCharsets.UTF_8).length <= 72);
    }
}
