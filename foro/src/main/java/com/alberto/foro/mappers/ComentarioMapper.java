package com.alberto.foro.mappers;

import com.alberto.foro.dto.ComentarioResponseDto;
import com.alberto.foro.model.Comentario;

public class ComentarioMapper {

    public static ComentarioResponseDto toDto(Comentario c){
        return ComentarioResponseDto.builder()
                .id(c.getId())
                .contenido(c.getContenido())
                .escritorComentario(UsuarioMapper.toDto(c.getEscritor()))
                .fechaCreacion(c.getFechaCreacion())
                .fechaModificacion(c.getFechaModificacion())
                .eventoId(c.getEvento().getId())
            .build();
    }

}
