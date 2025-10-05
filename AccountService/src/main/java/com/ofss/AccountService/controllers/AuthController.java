package com.ofss.AccountService.controllers;

import com.ofss.AccountService.DTO.AuthRequest;
import com.ofss.AccountService.DTO.RegisterRequest;
import com.ofss.AccountService.models.Customer;
import com.ofss.AccountService.models.Role;
import com.ofss.AccountService.repository.CustomerRepository;
import com.ofss.AccountService.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.Map;
import java.util.Optional;

/**
 * Simple auth controller:
 *  - POST /auth/register  -> create user (for testing; in production don't allow clients to create ADMIN)
 *  - POST /auth/login     -> authenticate & return JWT { "token": "..." }
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomerRepository customerRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        Optional<Customer> existing = customerRepository.findByEmail(request.getEmail());
        if (existing.isPresent()) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        Customer customer = new Customer();
        customer.setName(request.getName());
        customer.setAddress(request.getAddress());
        customer.setPhone(request.getPhone());
        customer.setEmail(request.getEmail());
        customer.setPassword(passwordEncoder.encode(request.getPassword()));
        customer.setRole(request.getRole() == null ? Role.CUSTOMER : request.getRole());
        customer.setEnabled(true);
        customerRepository.save(customer);
        return ResponseEntity.ok("User registered");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody AuthRequest request) {
        try {
            // 1) Does the user even exist?
            var opt = customerRepository.findByEmail(request.getEmail());
            if (opt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid credentials (user-not-found)"));
            }

            var customer = opt.get();

            // 2) Is the user enabled according to your data model?
            // NOTE: Lombok should generate isEnabled() for boolean `enabled`.
            // If this prints false, your account will be rejected by Spring Security.
            boolean enabledFlag = customer.isEnabled();  // this MUST be true
            if (!enabledFlag) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Account disabled"));
            }

            // 3) Does raw password match the stored bcrypt?
            boolean matches = passwordEncoder.matches(request.getPassword(), customer.getPassword());
            if (!matches) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "Invalid credentials (password-mismatch)"));
            }

            // If all good above, let Spring Security authenticate normally
            var authToken = new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword());
            var authentication = authenticationManager.authenticate(authToken);

            String token = jwtUtil.generateToken(authentication);
            return ResponseEntity.ok(Collections.singletonMap("token", token));

        } catch (Exception ex) {
            ex.printStackTrace(); // 👈 add this
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "Invalid credentials", "details", ex.getClass().getSimpleName()));
        }


    }}
