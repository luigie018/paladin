package com.xyz.job.paladin.authorization.repository;

import com.xyz.job.paladin.authorization.entity.AccountRole;
import com.xyz.job.paladin.authorization.entity.AccountRoleId;
import com.xyz.job.paladin.authorization.entity.Role;
import com.xyz.job.paladin.authorization.enums.RoleType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface AccountRoleRepository extends JpaRepository<AccountRole, AccountRoleId> {

    @Query("SELECT ar.role.code FROM AccountRole ar WHERE ar.account.id = :accountId")
    Set<RoleType> findRoleCodesByAccountId(@Param("accountId") UUID accountId);

    @Query("SELECT ar.role FROM AccountRole ar WHERE ar.account.id = :accountId")
    List<Role> findRolesByAccountId(@Param("accountId") UUID accountId);
}
