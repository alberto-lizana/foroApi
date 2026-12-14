package com.alberto.foro.service;

import static com.alberto.foro.config.ErroresConstantes.COMENTARIO_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.EVENTO_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.USUARIO_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.ACCESO_NO_AUTORIZADO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alberto.foro.dto.ComentarioCrearRequestDto;
import com.alberto.foro.dto.ComentarioModificarRequestDto;
import com.alberto.foro.dto.ComentarioResponseDto;
import com.alberto.foro.exception.AccesoNoAutorizadoException;
import com.alberto.foro.exception.ComentarioNoEncntradoException;
import com.alberto.foro.exception.EventoNoEncontradoException;
import com.alberto.foro.exception.UsuarioNoEncontradoException;
import com.alberto.foro.mappers.ComentarioMapper;
import com.alberto.foro.model.Comentario;
import com.alberto.foro.model.Evento;
import com.alberto.foro.model.Usuario;
import com.alberto.foro.repository.ComentarioRepository;
import com.alberto.foro.repository.EventoRepository;
import com.alberto.foro.repository.UsuarioRepository;

@Service 
public class ComentarioServiceImpl implements ComentarioService {

    private final ComentarioRepository comentarioRepository;
    private final EventoRepository eventoRepository;
    private final UsuarioRepository usuarioRepository;

    public ComentarioServiceImpl(
        ComentarioRepository comentarioRepository,
        EventoRepository eventoRepository,
        UsuarioRepository usuarioRepository
    ){
        this.comentarioRepository = comentarioRepository;
        this.eventoRepository = eventoRepository;
        this.usuarioRepository = usuarioRepository;
    }
    
    @Transactional(readOnly = true)
    @Override
    public Page<ComentarioResponseDto> obtenerTodos(Pageable pageable) {
        return comentarioRepository.obtenerTodos(pageable).map(ComentarioMapper::toDto);
    }

    @Transactional(readOnly = true)
    @Override
    public ComentarioResponseDto obtenerPorId(Long id) {
        return ComentarioMapper.toDto(comentarioRepository.obtenerPorId(id)
            .orElseThrow(() -> new ComentarioNoEncntradoException(COMENTARIO_NO_ENCONTRADO)));
    }

    @Transactional(readOnly = true)
    @Override
    public Page<ComentarioResponseDto> obtenerPorEventoId(Long eventoId, Pageable pageable) {
        return comentarioRepository.obtenerTodosPorEventoId(eventoId, pageable).map(ComentarioMapper::toDto);
    }

    @Transactional
    @Override
    public ComentarioResponseDto crear(ComentarioCrearRequestDto dto, Authentication authentication) {
        
        Usuario us = usuarioRepository.findByUsername(authentication.getPrincipal().toString())
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO));
        
        Evento ev = eventoRepository.obtenerPorId(dto.eventoId())
            .orElseThrow(() -> new EventoNoEncontradoException(EVENTO_NO_ENCONTRADO));
        
        Comentario com = Comentario
            .builder()
                .contenido(dto.contenido())
                .escritor(us)
                .evento(ev)
            .build();

        Comentario guardado = comentarioRepository.save(com);

        us.getComentarios().add(guardado);
        ev.getComentarios().add(guardado);

        return ComentarioMapper.toDto(guardado);
    }

    @Transactional
    @Override
    public ComentarioResponseDto modificar(ComentarioModificarRequestDto dto, Authentication authentication) {

        Usuario us = usuarioRepository.findByUsername(authentication.getPrincipal().toString())
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO));

        Comentario comentario = comentarioRepository.obtenerPorId(dto.comentarioId())
            .orElseThrow(() -> new ComentarioNoEncntradoException(COMENTARIO_NO_ENCONTRADO));


        if (!comentario.getEscritor().getId().equals(us.getId())) {
            throw new AccesoNoAutorizadoException(ACCESO_NO_AUTORIZADO);
        }

        comentario.setContenido(dto.contenido());

        return ComentarioMapper.toDto(comentario);
    }

    @Transactional
    @Override
    public void eliminar(Long id, Authentication authentication) {
        Comentario comentario = comentarioRepository.obtenerPorId(id)
            .orElseThrow(() -> new ComentarioNoEncntradoException(COMENTARIO_NO_ENCONTRADO));

        boolean esAutor = comentario.getEscritor().getUsername()
            .equals(authentication.getName());

        boolean esModeradorOAdmin = authentication.getAuthorities().stream()
            .anyMatch(autoridad ->
                autoridad.getAuthority().equals("ROLE_MODERADOR") ||
                autoridad.getAuthority().equals("ROLE_ADMINISTRADOR")
            );

        if (!esAutor && !esModeradorOAdmin) {
            throw new AccesoNoAutorizadoException(ACCESO_NO_AUTORIZADO);
        }

        comentarioRepository.delete(comentario);
    }

}
