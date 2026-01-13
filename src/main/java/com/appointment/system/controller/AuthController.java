package com.appointment.system.controller;

import com.appointment.system.dto.request.LoginRequest;
import com.appointment.system.dto.request.RegisterRequest;
import com.appointment.system.dto.response.ApiResponse;
import com.appointment.system.dto.response.LoginResponse;
import com.appointment.system.dto.response.UserResponse;
import com.appointment.system.entity.User;
import com.appointment.system.repository.UserRepository;
import com.appointment.system.security.JwtUtil;
import com.appointment.system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserRepository userRepository;
    private final UserService userService;
    
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        try {
            Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                    request.getUsername(),
                    request.getPassword()
                )
            );
            
            String token = jwtUtil.generateToken(request.getUsername());
            
            User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("المستخدم غير موجود"));
            
            UserResponse userResponse = UserResponse.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .createdAt(user.getCreatedAt())
                .build();
            
            LoginResponse loginResponse = LoginResponse.builder()
                .token(token)
                .user(userResponse)
                .build();
            
            return ResponseEntity.ok(
                ApiResponse.success("تم تسجيل الدخول بنجاح", loginResponse)
            );
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في اسم المستخدم أو كلمة المرور"));
        }
    }
    
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@RequestBody RegisterRequest request) {
        try {
            UserResponse userResponse = userService.registerUser(request);
            
            return ResponseEntity.ok(
                ApiResponse.success("تم إنشاء الحساب بنجاح", userResponse)
            );
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error(e.getMessage()));
        }
    }
    
    @GetMapping("/verify")
    public ResponseEntity<ApiResponse<String>> verifyToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                String token = authHeader.substring(7);
                String username = jwtUtil.extractUsername(token);
                
                return ResponseEntity.ok(
                    ApiResponse.success("التوكن صالح", username)
                );
            }
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("التوكن غير صالح"));
            
        } catch (Exception e) {
            return ResponseEntity.badRequest()
                .body(ApiResponse.error("خطأ في التوكن"));
        }
    }
}