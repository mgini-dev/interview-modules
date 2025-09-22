package com.example.cbs_project.service;

import com.example.cbs_project.dto.AuthRequest;
import com.example.cbs_project.dto.AuthResponse;
import com.example.cbs_project.entity.AppUser;
import com.example.cbs_project.repository.UserRepository;
import com.example.cbs_project.security.JwtUtil;
import com.example.cbs_project.security.CustomUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private JwtUtil jwtUtil;
    
    @Autowired
    private CustomUserDetailsService userDetailsService;
    
    @Autowired
    private UserRepository userRepository;
    
    public AuthResponse authenticate(AuthRequest authRequest) {
        try {
            authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new RuntimeException("Invalid username or password", e);
        }
        
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        final String jwt = jwtUtil.generateToken(userDetails);
        
        AppUser user = userRepository.findByUsername(authRequest.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        return new AuthResponse(jwt, user.getUsername(), user.getRole().getName(), 
                               user.getCustomer() != null ? user.getCustomer().getId() : null);
    }
}