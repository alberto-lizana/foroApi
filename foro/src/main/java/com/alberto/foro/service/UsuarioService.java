package com.alberto.foro.service;

import java.util.List;

import com.alberto.foro.dto.UsuarioModificarRequestDto;
import com.alberto.foro.dto.UsuarioRequestDto;
import com.alberto.foro.dto.UsuarioResponseDto;

public interface UsuarioService {

    UsuarioResponseDto obtenerPerfil(String username);

    List<UsuarioResponseDto> obtenerTodos();

    UsuarioResponseDto obtenerPorId(Long id);

    UsuarioResponseDto crear(UsuarioRequestDto dto);

    UsuarioResponseDto modificar(UsuarioModificarRequestDto dto, String username);

    UsuarioResponseDto borrarLogico(Long id);

    void borrarPorId(Long id);

}