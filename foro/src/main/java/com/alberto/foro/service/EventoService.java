package com.alberto.foro.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;

import com.alberto.foro.dto.EventoCrearRequestDto;
import com.alberto.foro.dto.EventoModificarRequestDto;
import com.alberto.foro.dto.EventoResponseDto;
import com.alberto.foro.dto.RegionesResponseDto;

public interface EventoService {

    List<RegionesResponseDto> obtenerRegiones();

    Page<EventoResponseDto> obtenerTodos(Pageable pageable);

    Page<EventoResponseDto> obtenerTodosActivos(Pageable pageable);

    EventoResponseDto obtenerPorId(Long id);

    EventoResponseDto obtenerActivoPorId(Long id);

    EventoResponseDto crear(EventoCrearRequestDto dto, Authentication authentication);

    EventoResponseDto modificar(EventoModificarRequestDto dto);

    void borrarLogico(Long id);

    void borrarFisico(Long id);

}
