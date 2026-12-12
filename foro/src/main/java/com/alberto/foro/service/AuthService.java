package com.alberto.foro.service;

import com.alberto.foro.dto.CodigoRecuperarResponseDto;
import com.alberto.foro.dto.RecuperarPasswordRequestDto;
import com.alberto.foro.dto.RestablecerPasswordRequestDto;

public interface AuthService {

    CodigoRecuperarResponseDto recuperarPassword(RecuperarPasswordRequestDto request);

    void restablecerPassword(RestablecerPasswordRequestDto request);
    
}

