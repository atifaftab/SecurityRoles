//package com.atif.SecurityRoles.data;
//
//import com.atif.SecurityRoles.entity.Role;
//import com.atif.SecurityRoles.entity.User;
//import com.atif.SecurityRoles.repository.RoleRepository;
//import com.atif.SecurityRoles.repository.UserRepository;
//import org.springframework.boot.CommandLineRunner;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Component;
//
//import java.util.Set;
//
//@Component
//public class DataInitializer implements CommandLineRunner {
//    private final UserRepository userRepository;
//    private final RoleRepository roleRepository;
//    private final PasswordEncoder passwordEncoder;
//
//    public DataInitializer(UserRepository userRepository, RoleRepository roleRepository, PasswordEncoder passwordEncoder) {
//        this.userRepository = userRepository;
//        this.roleRepository = roleRepository;
//        this.passwordEncoder = passwordEncoder;
//    }
//
//    @Override
//    public void run(String... args) {
////        if (userRepository.count() == 0) {
//        Role adminRole = roleRepository.findByName("ROLE_ADMIN")
//                .orElseThrow(() -> new IllegalStateException("ADMIN role missing"));
//
//        User admin = User.builder()
//                .email("admin@example.com")
//                .username("admin")
//                .fullName("System Admin")
//                .passwordHash(passwordEncoder.encode("Admin@123"))
//                .roles(Set.of(adminRole))
//                .enabled(true)
//                .accountNonLocked(true)
//                .build();
//
//        userRepository.save(admin);
//        System.out.println("Seeded default ADMIN: admin@example.com / Admin@123");
////        }
//    }
//}
