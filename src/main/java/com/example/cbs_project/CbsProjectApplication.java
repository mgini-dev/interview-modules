package com.example.cbs_project;
import com.example.cbs_project.entity.Role;
import com.example.cbs_project.repository.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class CbsProjectApplication {

	public static void main(String[] args) {
		SpringApplication.run(CbsProjectApplication.class, args);
	}

    @Bean
    public CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {
            // Create default roles if they don't exist
            if (roleRepository.findByName("ADMIN").isEmpty()) {
                Role adminRole = new Role("ADMIN");
                roleRepository.save(adminRole);
            }
            
            if (roleRepository.findByName("USER").isEmpty()) {
                Role userRole = new Role("USER");
                roleRepository.save(userRole);
            }
        };
    }
}