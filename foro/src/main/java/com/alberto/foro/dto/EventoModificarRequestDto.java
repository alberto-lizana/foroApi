package com.alberto.foro.dto;

import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import com.alberto.foro.enums.RegionEnum;


public record EventoModificarRequestDto(

    Long eventoId,
    String titulo, 
    
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime fechaInicioEvento,

    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    LocalDateTime fechaTerminoEvento,
    Boolean isActive, 
    String ubicacion,
    RegionEnum region

) {}
