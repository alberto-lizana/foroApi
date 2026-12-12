package com.alberto.foro.mappers;

import com.alberto.foro.dto.UsuarioResponseDto;
import com.alberto.foro.model.Usuario;

public class UsuarioMapper {

    public static UsuarioResponseDto toDto(Usuario us){
        return UsuarioResponseDto
            .builder()
                .id(us.getId())
                .username(us.getUsername())
                .nombre(us.getNombre())
                .appat(us.getAppat())
                .email(us.getEmail())
                .isActive(us.getIsActive())
                .asignacionesRoles(us.getAsignacionesRoles().stream().map(UsuarioRolMapper::toDto).toList())
            .build();
    }

}
