package com.alberto.foro.mappers;

import com.alberto.foro.dto.RolResponseDto;
import com.alberto.foro.model.Rol;

public class RolMapper {

    public static RolResponseDto toDto(Rol r){
        return RolResponseDto
            .builder()
                .idRol(r.getId())
                .nombre(r.getNombre())
            .build();
    }

}
