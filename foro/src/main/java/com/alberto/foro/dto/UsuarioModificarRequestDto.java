package com.alberto.foro.dto;

import jakarta.validation.constraints.Size;

public record UsuarioModificarRequestDto(

    @Size(min = 3, max = 50, message = "El nombre personal debe tener entre 3 y 50 caracteres")
    String nombre,

    @Size(min = 3, max = 50, message = "...")
    String appat

) {}
