package com.carerelay.repository;

import com.carerelay.model.AppUser;
import com.carerelay.model.Role;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmailIgnoreCase(String email);
    List<AppUser> findByRoleOrderByFullName(Role role);
    List<AppUser> findAllByOrderByRoleAscFullNameAsc();
}
