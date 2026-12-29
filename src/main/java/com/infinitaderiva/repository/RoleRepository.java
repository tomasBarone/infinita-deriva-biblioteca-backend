package com.infinitaderiva.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.infinitaderiva.model.RoleEntity;
import com.infinitaderiva.model.RoleEnum;
import com.infinitaderiva.model.UserEntity;

public interface RoleRepository extends JpaRepository<RoleEntity, Long> {
	
	Optional<RoleEntity> findByRoleName(RoleEnum roleName);

}
