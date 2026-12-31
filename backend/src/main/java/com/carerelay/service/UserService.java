package com.carerelay.service;

import com.carerelay.model.AppUser;
import com.carerelay.model.Role;
import com.carerelay.repository.UserRepository;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

/** Loads staff for Spring Security. The login name is the email address. */
@Service
public class UserService implements UserDetailsService {

    private final UserRepository users;
    private final LoginAttempts attempts;

    public UserService(UserRepository users, LoginAttempts attempts) {
        this.users = users;
        this.attempts = attempts;
    }

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        AppUser u = users.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new UsernameNotFoundException("No staff member with this email"));
        return User.withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + u.getRole().name())))
                .disabled(!u.isActive())
                .accountLocked(attempts.isLocked(u.getEmail()))
                .build();
    }

    public AppUser byEmail(String email) {
        return users.findByEmailIgnoreCase(email).orElseThrow(() -> new NotFoundException("Staff member not found"));
    }

    public List<AppUser> nurses() {
        return users.findByRoleOrderByFullName(Role.NURSE);
    }

    public List<AppUser> all() {
        return users.findAllByOrderByRoleAscFullNameAsc();
    }
}
