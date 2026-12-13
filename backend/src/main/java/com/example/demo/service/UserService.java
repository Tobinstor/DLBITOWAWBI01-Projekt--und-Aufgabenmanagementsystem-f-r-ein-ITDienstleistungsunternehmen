package com.example.demo.service;

import java.util.Comparator;
import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.ApiDtos.CreateUserRequest;
import com.example.demo.dto.ApiDtos.UserDto;
import com.example.demo.exception.ConflictException;
import com.example.demo.exception.NotFoundException;
import com.example.demo.model.AppUser;
import com.example.demo.model.Role;
import com.example.demo.repository.UserRepository;

@Service
@Transactional
public class UserService {

    private final UserRepository users;
    private final PasswordEncoder encoder;
    private final CurrentUserService currentUser;

    public UserService(UserRepository users, PasswordEncoder encoder, CurrentUserService currentUser) {
        this.users = users;
        this.encoder = encoder;
        this.currentUser = currentUser;
    }

    @Transactional(readOnly = true)
    public List<UserDto> list() {
        AppUser me = currentUser.get();
        return users.findByOrganization(me.getOrganization()).stream()
                .sorted(Comparator.comparing(AppUser::getUsername))
                .map(this::toDto)
                .toList();
    }

    public UserDto create(CreateUserRequest req) {
        AppUser me = currentUser.get();
        String username = req.username().trim();
        if (users.findByUsername(username).isPresent()) {
            throw new ConflictException("Benutzername ist bereits vergeben");
        }
        AppUser u = new AppUser(username, req.fullName().trim(),
                encoder.encode(req.password()), req.role(), me.getOrganization());
        return toDto(users.save(u));
    }

    public UserDto changeRole(Long id, Role role) {
        AppUser me = currentUser.get();
        AppUser u = users.findById(id).orElseThrow(() -> new NotFoundException("Benutzer nicht gefunden"));
        if (!u.getOrganization().getId().equals(me.getOrganization().getId())) {
            throw new NotFoundException("Benutzer nicht gefunden");
        }
        if (u.getId().equals(me.getId())) {
            throw new IllegalArgumentException("Die eigene Rolle kann nicht geändert werden");
        }
        u.setRole(role);
        return toDto(u);
    }

    private UserDto toDto(AppUser u) {
        return new UserDto(u.getId(), u.getUsername(), u.getFullName(), u.getRole());
    }
}