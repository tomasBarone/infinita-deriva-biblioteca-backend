package com.infinitaderiva.service;

import java.util.HashSet;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.infinitaderiva.dto.UserResponseDTO;
import com.infinitaderiva.model.RoleEntity;
import com.infinitaderiva.model.UserEntity;
import com.infinitaderiva.repository.RoleRepository;
import com.infinitaderiva.repository.UserRepository;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;

    public UserService(UserRepository userRepository, RoleRepository roleRepository) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
    }

    @Transactional(readOnly = true)
    public Page<UserResponseDTO> usuarios(Pageable pageable) {

        Page<UserEntity> usersPage = userRepository.findAll(pageable);

        return usersPage.map(u -> {
            UserResponseDTO usuario = new UserResponseDTO();
            Set<RoleEntity> roles = new HashSet<>();
            Set<String> rolesDTO = new HashSet<>();
            roles.addAll(u.getRoles());
            rolesDTO.add(roles.toString());

            usuario.setEmail(u.getEmail());
            usuario.setId(u.getId());
            usuario.setUsername(u.getUsername());
            usuario.setRoles(rolesDTO);

            return usuario;
        });
    }
}