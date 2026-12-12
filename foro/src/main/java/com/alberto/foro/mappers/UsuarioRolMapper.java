package com.alberto.foro.mappers;

import com.alberto.foro.dto.UsuarioRolResponseDto;
import com.alberto.foro.model.UsuarioRol;

public class UsuarioRolMapper {

    public static UsuarioRolResponseDto toDto(UsuarioRol ur){
        return UsuarioRolResponseDto
            .builder()
                .rol(RolMapper.toDto(ur.getRol()))
            .build();
    }
}
