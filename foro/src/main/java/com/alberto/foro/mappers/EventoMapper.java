package com.alberto.foro.mappers;

import com.alberto.foro.dto.EventoResponseDto;
import com.alberto.foro.model.Evento;

public class EventoMapper {

    public static EventoResponseDto toDto(Evento e){
        return EventoResponseDto
            .builder()
                .id(e.getId())
                .titulo(e.getTitulo())
                .autorEvento(UsuarioMapper.toDto(e.getAutor()))
                .fechaInicioEvento(e.getFechaInicioEvento())
                .fechaTerminoEvento(e.getFechaTerminoEvento())
                .ubicacion(e.getUbicacion())
                .region(e.getRegion())
                .isActive(e.isActive())
                .fechaCreacion(e.getFechaCreacion())
                .fechaModificacion(e.getFechaModificacion())
            .build();
    }

}
