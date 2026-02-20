package com.example.usermanagement.controller;

import com.example.usermanagement.dtos.requestDto.LoginRequestDto;
import com.example.usermanagement.dtos.responseDto.LoginResponseDto;
import com.example.usermanagement.dtos.requestDto.RegisterRequestDto;
import com.example.usermanagement.model.User;
import com.example.usermanagement.model.Role;
import com.example.usermanagement.repository.UserRepository;
import com.example.usermanagement.repository.RoleRepository;
import com.example.usermanagement.security.JwtUtil;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

@CrossOrigin(
        origins = {
                "http://localhost:3000",
                "http://localhost:3004",
                "http://localhost:5174",
                "http://localhost:3004"
        }
)
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final JwtUtil jwtUtil;
    private final PasswordEncoder passwordEncoder;

    public AuthController(UserRepository userRepository,
                          RoleRepository roleRepository,
                          JwtUtil jwtUtil,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.jwtUtil = jwtUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // ================= LOGIN =================
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDto dto) {

        // 1️⃣ User find
        User user = userRepository.findByEmail(dto.getEmail())
                .orElse(null);

        if (user == null) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        // 2️⃣ Password check
        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            return ResponseEntity
                    .status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid email or password");
        }

        // 3️⃣ Role check (IMPORTANT FIX)
        if (user.getRole() == null) {
            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("User role is not assigned in database");
        }

        // 4️⃣ JWT generate
        String token = jwtUtil.generateToken(
                user.getEmail(),
                user.getRole().getName()
        );

        return ResponseEntity.ok(new LoginResponseDto(token));
    }

    // ================= REGISTER =================
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequestDto dto) {

        if (userRepository.existsByEmail(dto.getEmail())) {
            return ResponseEntity
                    .badRequest()
                    .body("Email already exists");
        }

        Role role = roleRepository.findByName(dto.getRoleName())
                .orElse(null);

        if (role == null) {
            return ResponseEntity
                    .badRequest()
                    .body("Role not found");
        }

        User user = new User();
        user.setName(dto.getName());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        user.setRole(role);

        userRepository.save(user);

        return ResponseEntity.ok("User registered successfully");
    }
}
