package com.orbinexa.erp.service;

import com.orbinexa.erp.dto.ErpDtos.CreateUserRequest;
import com.orbinexa.erp.dto.ErpDtos.RolePermissionRequest;
import com.orbinexa.erp.entity.Role;
import com.orbinexa.erp.entity.User;

import java.util.List;

/**
 * ISP-segregated service contract for User & Role RBAC Administration.
 */
public interface UserAdminService {
    List<User> getAllUsers();
    User createUser(CreateUserRequest req);
    void toggleUser(Long id);
    List<Role> getAllRoles();
    Role createRole(String roleName);
    void updateRolePermissions(RolePermissionRequest req);
}

