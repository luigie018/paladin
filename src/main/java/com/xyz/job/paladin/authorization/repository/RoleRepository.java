package com.xyz.job.paladin.authorization.repository;

import com.xyz.job.paladin.authorization.entity.Role;
import com.xyz.job.paladin.authorization.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface RoleRepository extends JpaRepository<Role, UUID> {

    Optional<Role> findByCode(RoleType code);
}
