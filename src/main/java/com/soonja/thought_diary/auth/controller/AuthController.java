package com.soonja.thought_diary.auth.controller;

import com.soonja.thought_diary.auth.dto.*;
import com.soonja.thought_diary.auth.service.AuthService;
import com.soonja.thought_diary.global.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/signup")
    public ResponseEntity<ApiResponse<SignupResponse>>signup(@Valid @RequestBody SignupRequest request){
        SignupResponse response=authService.signup(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(response));
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>>login(@Valid @RequestBody LoginRequest request){
        return ResponseEntity.ok(ApiResponse.ok(authService.login(request)));
    }
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>>refresh (@Valid @RequestBody RefreshTokenRequest request){
        return ResponseEntity.ok(ApiResponse.ok(authService.refresh(request)));
    }
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>>logout (@Valid @RequestBody RefreshTokenRequest request){
        authService.logout(request);
        return ResponseEntity.ok(ApiResponse.ok());
    }
}
