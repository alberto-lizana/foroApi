package com.alberto.foro.service;

import java.util.List;

import com.alberto.foro.dto.RolNombreRequestDto;
import com.alberto.foro.dto.RolResponseDto;

public interface RolService {

    List<RolResponseDto> obtenerTodos();

    RolResponseDto obtenerPorId(Long id);

    RolResponseDto modificarNombre(RolNombreRequestDto dto);

    void eliminar(Long id);
}
