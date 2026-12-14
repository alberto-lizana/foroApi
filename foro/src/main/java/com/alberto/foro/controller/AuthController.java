package com.alberto.foro.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.alberto.foro.dto.CodigoRecuperarResponseDto;
import com.alberto.foro.dto.RecuperarPasswordRequestDto;
import com.alberto.foro.dto.RestablecerPasswordRequestDto;
import com.alberto.foro.service.AuthService;

import jakarta.validation.Valid;

@RestController 
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService){
        this.authService = authService;
    }

    @PostMapping("/recuperar")
    public ResponseEntity<CodigoRecuperarResponseDto> recuperarPassword(@Valid @RequestBody RecuperarPasswordRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.recuperarPassword(request));
    }

    @PostMapping("/restablecer")
    public ResponseEntity<Void> restablecerPassword(@Valid @RequestBody RestablecerPasswordRequestDto request) {
        authService.restablecerPassword(request);
        return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
    }
}
