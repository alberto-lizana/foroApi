package com.alberto.foro.service;

import static com.alberto.foro.config.ErroresConstantes.ROL_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.USUARIO_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.CREDENCIALES_EXISTENTES;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alberto.foro.dto.UsuarioModificarRequestDto;
import com.alberto.foro.dto.UsuarioRequestDto;
import com.alberto.foro.dto.UsuarioResponseDto;
import com.alberto.foro.enums.RolEnum;
import com.alberto.foro.exception.CredencialesExistentesException;
import com.alberto.foro.exception.RolNoEncontradoException;
import com.alberto.foro.exception.UsuarioNoEncontradoException;
import com.alberto.foro.mappers.UsuarioMapper;
import com.alberto.foro.model.Rol;
import com.alberto.foro.model.Usuario;
import com.alberto.foro.model.UsuarioRol;
import com.alberto.foro.repository.RolRepository;
import com.alberto.foro.repository.UsuarioRepository;
import com.alberto.foro.repository.UsuarioRolRepository;
import com.alberto.foro.security.PasswordConfig;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final UsuarioRolRepository usuarioRolRepository;
    private final PasswordConfig passwordConfig;

    public UsuarioServiceImpl(
        UsuarioRepository usuarioRepository,
        RolRepository rolRepository,
        UsuarioRolRepository usuarioRolRepository,
        PasswordConfig passwordConfig
    ){
        this.usuarioRepository = usuarioRepository;
        this.usuarioRolRepository = usuarioRolRepository;
        this.rolRepository = rolRepository;
        this.passwordConfig = passwordConfig;
    }

    @Transactional(readOnly = true)
    @Override
    public List<UsuarioResponseDto> obtenerTodos() {
        return usuarioRepository.findAllConRoles()
            .stream()
            .map(UsuarioMapper::toDto)
            .toList();
    }

    @Transactional(readOnly = true)
    @Override
    public UsuarioResponseDto obtenerPorId(Long id) {
        return UsuarioMapper.toDto(usuarioRepository.findByIdUsuario(id)
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO)));
    }

    @Transactional
    @Override
    public UsuarioResponseDto crear(UsuarioRequestDto dto) {

        if (usuarioRepository.existenCredenciales(dto.username(), dto.email())) {
            throw new CredencialesExistentesException(CREDENCIALES_EXISTENTES);
        }

        Rol rolDefecto = rolRepository.findRolByNombre(RolEnum.ROLE_USUARIO.name())
            .orElseThrow(() -> new RolNoEncontradoException(ROL_NO_ENCONTRADO));

        Usuario nuevoUsuario = Usuario
            .builder()
                .username(dto.username())
                .password(passwordConfig.passwordEncoder().encode(dto.password()))
                .nombre(dto.nombre())
                .appat(dto.appat())
                .email(dto.email())
                .asignacionesRoles(new ArrayList<>())
            .build();

        nuevoUsuario = usuarioRepository.save(nuevoUsuario);

        UsuarioRol asignacion = UsuarioRol
            .builder()
                .usuario(nuevoUsuario)
                .rol(rolDefecto)
            .build();

        usuarioRolRepository.save(asignacion);

        nuevoUsuario.getAsignacionesRoles().add(asignacion);

        return UsuarioMapper.toDto(nuevoUsuario);
    }


    @Transactional 
    @Override
    public UsuarioResponseDto borrarLogico(Long id) {
        Usuario response = usuarioRepository.findByIdUsuario(id)
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO));
        
        response.setIsActive(false);
        
        return UsuarioMapper.toDto(response);
    }

    @Transactional
    @Override
    public void borrarPorId(Long id) {
        if (usuarioRepository.deleteByIdUsuario(id) == 0) {
            throw new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO);
        }
    }

    @Transactional(readOnly = true)
    @Override
    public UsuarioResponseDto obtenerPerfil(String username) {
        return UsuarioMapper.toDto(usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO)));
    }


    @Transactional
    @Override
    public UsuarioResponseDto modificar(UsuarioModificarRequestDto dto, String username) {
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO));

        if (dto.nombre() != null &&
            !Objects.equals(dto.nombre(), usuario.getNombre())) {
            usuario.setNombre(dto.nombre());
        }

        if (dto.appat() != null &&
            !Objects.equals(dto.appat(), usuario.getAppat())) {
            usuario.setAppat(dto.appat());
        }

        return UsuarioMapper.toDto(usuario);
    }

}
