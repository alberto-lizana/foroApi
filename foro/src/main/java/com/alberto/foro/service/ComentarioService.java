package com.alberto.foro.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import com.alberto.foro.dto.ComentarioCrearRequestDto;
import com.alberto.foro.dto.ComentarioModificarRequestDto;
import com.alberto.foro.dto.ComentarioResponseDto;

public interface ComentarioService {

    Page<ComentarioResponseDto> obtenerTodos(Pageable pageable);

    ComentarioResponseDto obtenerPorId(Long id);

    Page<ComentarioResponseDto> obtenerPorEventoId(Long eventoId, Pageable pageable);

    ComentarioResponseDto crear(ComentarioCrearRequestDto dto, Authentication authentication);

    ComentarioResponseDto modificar(ComentarioModificarRequestDto dto, Authentication authentication);
    
    void eliminar(Long id, Authentication authentication);
}
