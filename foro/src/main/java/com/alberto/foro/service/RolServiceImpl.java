package com.alberto.foro.service;

import static com.alberto.foro.config.ErroresConstantes.ROL_NO_ENCONTRADO;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alberto.foro.dto.RolNombreRequestDto;
import com.alberto.foro.dto.RolResponseDto;
import com.alberto.foro.exception.RolNoEncontradoException;
import com.alberto.foro.mappers.RolMapper;
import com.alberto.foro.model.Rol;
import com.alberto.foro.repository.RolRepository;

@Service 
public class RolServiceImpl implements RolService {

    private final RolRepository rolRepository;

    public RolServiceImpl(RolRepository rolRepository){
        this.rolRepository = rolRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public List<RolResponseDto> obtenerTodos() {
        return rolRepository.findAll()
            .stream()
            .map(RolMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public RolResponseDto obtenerPorId(Long id) {
        return RolMapper.toDto(rolRepository.findById(id)
            .orElseThrow(() -> new RolNoEncontradoException(ROL_NO_ENCONTRADO))
        );
    }

    @Transactional
    @Override
    public RolResponseDto modificarNombre(RolNombreRequestDto dto) {
        Rol rol = rolRepository.findRolById(dto.idRol())
            .orElseThrow(() -> new RolNoEncontradoException(ROL_NO_ENCONTRADO));

        rol.setNombre(dto.nombre());

        return RolMapper.toDto(rol);
    }


    @Transactional 
    @Override
    public void eliminar(Long id) {
        if(rolRepository.deleteByIdRol(id) == 0){
            throw new RolNoEncontradoException(ROL_NO_ENCONTRADO);
        }
    }
}


