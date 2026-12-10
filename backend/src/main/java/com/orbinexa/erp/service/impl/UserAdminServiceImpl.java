package com.orbinexa.erp.service.impl;

import com.orbinexa.erp.dto.ErpDtos.CreateUserRequest;
import com.orbinexa.erp.dto.ErpDtos.RolePermissionRequest;
import com.orbinexa.erp.entity.Role;
import com.orbinexa.erp.entity.User;
import com.orbinexa.erp.exceptions.BusinessRuleException;
import com.orbinexa.erp.repository.RoleRepository;
import com.orbinexa.erp.repository.UserRepository;
import com.orbinexa.erp.service.UserAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserAdminServiceImpl implements UserAdminService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepo.findAll();
    }

    @Override
    @Transactional
    public User createUser(CreateUserRequest req) {
        if (userRepo.existsByUsername(req.getUsername().trim())) {
            throw new BusinessRuleException("Username exists");
        }
        Role role = roleRepo.findByName(req.getRoleName()).orElseThrow();
        return userRepo.save(User.builder()
                .username(req.getUsername().trim())
                .password(passwordEncoder.encode(req.getPassword()))
                .role(role)
                .active(true)
                .build());
    }

    @Override
    @Transactional
    public void toggleUser(Long id) {
        User u = userRepo.findById(id).orElseThrow();
        if ("admin".equalsIgnoreCase(u.getUsername())) {
            throw new BusinessRuleException("Cannot disable admin");
        }
        u.setActive(!Boolean.TRUE.equals(u.getActive()));
        userRepo.save(u);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> getAllRoles() {
        return roleRepo.findAll();
    }

    @Override
    @Transactional
    public Role createRole(String roleName) {
        return roleRepo.save(Role.builder().name(roleName.trim()).permissions("").build());
    }

    @Override
    @Transactional
    public void updateRolePermissions(RolePermissionRequest req) {
        Role role = roleRepo.findByName(req.getRoleName()).orElseThrow();
        role.setPermissions(String.join(" ", req.getPermissions()));
        roleRepo.save(role);
    }
}

