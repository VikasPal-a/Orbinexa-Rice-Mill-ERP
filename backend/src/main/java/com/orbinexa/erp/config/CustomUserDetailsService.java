package com.orbinexa.erp.config;
import com.orbinexa.erp.entity.User;
import com.orbinexa.erp.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import java.util.*;

@Service @RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final UserRepository userRepository;
    private static final List<String> ALL_PERMS = List.of("MAS", "PO", "GRN", "QC", "PI", "SO", "DC", "SI", "PRD", "VCH", "GL", "RPT", "ADM");

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        if (!Boolean.TRUE.equals(user.getActive())) throw new UsernameNotFoundException("User disabled");
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority("ROLE_" + user.getRole().getName().toUpperCase().replace(" ", "_")));
        String perms = user.getRole().getPermissions();
        if ("*".equals(perms.trim())) ALL_PERMS.forEach(p -> authorities.add(new SimpleGrantedAuthority("PERM_" + p)));
        else Arrays.stream(perms.split("\\s+")).filter(s -> !s.isBlank()).forEach(p -> authorities.add(new SimpleGrantedAuthority("PERM_" + p)));
        return new org.springframework.security.core.userdetails.User(user.getUsername(), user.getPassword(), authorities);
    }
}
