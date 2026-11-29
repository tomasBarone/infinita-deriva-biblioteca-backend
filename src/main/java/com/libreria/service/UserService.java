package com.libreria.service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.libreria.dto.UserResponseDTO;
import com.libreria.model.RoleEntity;
import com.libreria.model.UserEntity;
import com.libreria.repository.RoleRepository;
import com.libreria.repository.UserRepository;

@Service
public class UserService {
	
	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	
	public UserService(UserRepository userRepository, RoleRepository roleRepository) {
		this.userRepository = userRepository;
		this.roleRepository = roleRepository;
		
		
	}

	
	public List<UserResponseDTO> usuarios() {
		
		List<UserEntity> users = userRepository.findAll();
		List<UserResponseDTO> usersDTO = new ArrayList<>();
		
		
		for(UserEntity u : users) {
			
			UserResponseDTO usuario = new UserResponseDTO();
			Set<RoleEntity> roles = new HashSet<>();
			Set<String> rolesDTO = new HashSet<>();
			roles.addAll(u.getRoles());
			rolesDTO.add(roles.toString());
			
			usuario.setEmail(u.getEmail());
			usuario.setId(u.getId());
			usuario.setUsername(u.getUsername());
			usuario.setRoles(rolesDTO);
			
			usersDTO.add(usuario);
			
			
		}
		
		
		return usersDTO;
	}

}
