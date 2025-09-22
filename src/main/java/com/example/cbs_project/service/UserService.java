package com.example.cbs_project.service;
import com.example.cbs_project.entity.AppUser;
import com.example.cbs_project.entity.Role;
import com.example.cbs_project.entity.Customer;
import com.example.cbs_project.repository.UserRepository;
import com.example.cbs_project.repository.RoleRepository;
import com.example.cbs_project.repository.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class UserService {
    @Autowired
    private UserRepository userRepository;
    
    @Autowired
    private RoleRepository roleRepository;
    
    @Autowired
    private CustomerRepository customerRepository;
    
    @Autowired
    private PasswordEncoder passwordEncoder;
    
    public AppUser createUser(AppUser user) {
        if (userRepository.existsByUsername(user.getUsername())) {
            throw new RuntimeException("Username already exists: " + user.getUsername());
        }
        
        if (user.getEmail() != null && userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already exists: " + user.getEmail());
        }
        
        // Hash password
        user.setPasswordHash(passwordEncoder.encode(user.getPasswordHash()));
        
        // Verify role exists
        Role role = roleRepository.findByName(user.getRole().getName())
            .orElseThrow(() -> new RuntimeException("Role not found: " + user.getRole().getName()));
        user.setRole(role);
        
        // Verify customer exists if provided
        if (user.getCustomer() != null && user.getCustomer().getId() != null) {
            Customer customer = customerRepository.findById(user.getCustomer().getId())
                .orElseThrow(() -> new RuntimeException("Customer not found with id: " + user.getCustomer().getId()));
            user.setCustomer(customer);
        }
        
        return userRepository.save(user);
    }
    
    public AppUser getUserById(Long id) {
        return userRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
    
    public AppUser getUserByUsername(String username) {
        return userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }
    
    public List<AppUser> getAllUsers() {
        return userRepository.findAll();
    }
    
    public void deleteUser(Long id) {
        AppUser user = getUserById(id);
        userRepository.delete(user);
    }
}