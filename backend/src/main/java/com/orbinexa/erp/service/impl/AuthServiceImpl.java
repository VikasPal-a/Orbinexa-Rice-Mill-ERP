package com.orbinexa.erp.service.impl;
import com.orbinexa.erp.dto.ErpDtos.*;
import com.orbinexa.erp.entity.User;
import com.orbinexa.erp.repository.UserRepository;
import com.orbinexa.erp.service.*;
import com.orbinexa.erp.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtUtil jwtUtil;
    private final AuditService auditService;
    private static final List<String> ALL_PERMS = List.of("MAS", "PO", "GRN", "QC", "PI", "SO", "DC", "SI", "PRD", "VCH", "GL", "RPT", "ADM");

    @Override public AuthResponse login(LoginRequest request) {
        var auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword()));
        SecurityContextHolder.getContext().setAuthentication(auth);
        User user = userRepository.findByUsername(request.getUsername().trim()).orElseThrow();
        String rawPerms = user.getRole().getPermissions();
        List<String> perms = "*".equals(rawPerms.trim()) ? ALL_PERMS : Arrays.stream(rawPerms.split("\\s+")).filter(s -> !s.isBlank()).toList();
        String token = jwtUtil.generateToken(user.getUsername(), user.getRole().getName(), perms);
        auditService.log("Login");
        return new AuthResponse(token, user.getUsername(), user.getRole().getName(), perms);
    }
}
