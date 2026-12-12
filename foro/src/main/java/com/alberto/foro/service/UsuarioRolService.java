package com.alberto.foro.service;

import com.alberto.foro.dto.AsignarRolRequestDto;
import com.alberto.foro.dto.UsuarioResponseDto;

public interface UsuarioRolService {

    void quitarTodosLosRoles(Long usuarioId);

    void quitarRol(Long usuarioId, Long rolId);

    void desasignarRolDeTodosLosUsuarios(Long rolId);

    UsuarioResponseDto asignarRol(AsignarRolRequestDto dto);

}
