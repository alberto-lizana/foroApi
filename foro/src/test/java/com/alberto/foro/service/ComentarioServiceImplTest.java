package com.alberto.foro.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.never;

import java.util.Collections;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;

import com.alberto.foro.dto.ComentarioCrearRequestDto;
import com.alberto.foro.dto.ComentarioModificarRequestDto;
import com.alberto.foro.dto.ComentarioResponseDto;
import com.alberto.foro.enums.RegionEnum;
import com.alberto.foro.exception.AccesoNoAutorizadoException;
import com.alberto.foro.exception.ComentarioNoEncntradoException;
import com.alberto.foro.exception.EventoNoEncontradoException;
import com.alberto.foro.exception.UsuarioNoEncontradoException;
import com.alberto.foro.model.Comentario;
import com.alberto.foro.model.Evento;
import com.alberto.foro.model.Usuario;
import com.alberto.foro.repository.ComentarioRepository;
import com.alberto.foro.repository.EventoRepository;
import com.alberto.foro.repository.UsuarioRepository;

@ExtendWith(MockitoExtension.class)
class ComentarioServiceImplTest {

    @Mock
    private ComentarioRepository comentarioRepository;

    @Mock
    private EventoRepository eventoRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private ComentarioServiceImpl comentarioService;

    private Usuario usuario;
    private Usuario otroUsuario;
    private Evento evento;
    private Comentario comentario;

    @BeforeEach
    void setUp() {

        usuario = crearUsuario(1L, "usuario");
        otroUsuario = crearUsuario(2L, "otroUsuario");

        evento = Evento
            .builder()
                .id(1L)
                .titulo("Evento de prueba")
                .autor(usuario)
                .fechaInicioEvento(LocalDateTime.of(2027, 5, 10, 18, 0))
                .fechaTerminoEvento(LocalDateTime.of(2027, 5, 10, 22, 0))
                .ubicacion("Santiago")
                .region(RegionEnum.METROPOLITANA)
                .comentarios(new ArrayList<>())
            .build();

        comentario = Comentario
            .builder()
                .id(1L)
                .contenido("Comentario de prueba")
                .escritor(usuario)
                .evento(evento)
                .fechaCreacion(LocalDateTime.now())
                .fechaModificacion(LocalDateTime.now())
            .build();

        usuario.getComentarios().add(comentario);
        evento.getComentarios().add(comentario);
    }

    private Usuario crearUsuario(Long id, String username) {
        return Usuario
            .builder()
                .id(id)
                .username(username)
                .nombre("Nombre")
                .appat("Apellido")
                .email(username + "@test.com")
                .isActive(true)
                .asignacionesRoles(new ArrayList<>())
                .eventosEscritos(new ArrayList<>())
                .comentarios(new ArrayList<>())
            .build();
    }

    private Authentication crearAuthentication(String username) {
        Authentication authentication = mock(Authentication.class);
        when(authentication.getPrincipal()).thenReturn(username);
        return authentication;
    }


    @Test
    void obtenerTodos_RetornaComentarios() {

        var pageable = PageRequest.of(0, 10);
        Page<Comentario> pagina = new PageImpl<>(List.of(comentario));

        when(comentarioRepository.obtenerTodos(pageable))
            .thenReturn(pagina);

        Page<ComentarioResponseDto> response = comentarioService.obtenerTodos(pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals(comentario.getContenido(),response.getContent().get(0).contenido());
    }


    @Test
    void obtenerPorId_ComentarioExiste_RetornaComentario() {

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        ComentarioResponseDto response =
            comentarioService.obtenerPorId(1L);

        assertEquals(comentario.getId(), response.id());
        assertEquals(comentario.getContenido(), response.contenido());
        assertEquals(evento.getId(), response.eventoId());
    }

    @Test
    void obtenerPorId_ComentarioNoExiste_LanzaExcepcion() {

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.empty());

        assertThrows(ComentarioNoEncntradoException.class,() -> 
            comentarioService.obtenerPorId(1L));
    }


    @Test
    void obtenerPorEventoId_RetornaComentariosDelEvento() {

        var pageable = PageRequest.of(0, 10);
        Page<Comentario> pagina = new PageImpl<>(List.of(comentario));

        when(comentarioRepository.obtenerTodosPorEventoId(1L, pageable))
            .thenReturn(pagina);

        Page<ComentarioResponseDto> response =comentarioService.obtenerPorEventoId(1L, pageable);

        assertEquals(1, response.getTotalElements());
        assertEquals(evento.getId(),response.getContent().get(0).eventoId());
    }


    @Test
    void crear_UsuarioNoExiste_LanzaExcepcion() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.empty());

        ComentarioCrearRequestDto dto = new ComentarioCrearRequestDto(1L, "Nuevo comentario");

        assertThrows(UsuarioNoEncontradoException.class, () -> 
            comentarioService.crear(dto, authentication));
    }


    @Test
    void crear_EventoNoExiste_LanzaExcepcion() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.of(usuario));

        when(eventoRepository.obtenerPorId(1L))
            .thenReturn(Optional.empty());

        ComentarioCrearRequestDto dto =
            new ComentarioCrearRequestDto(1L, "Nuevo comentario");

        assertThrows(EventoNoEncontradoException.class, () -> 
            comentarioService.crear(dto, authentication));
    }

    @Test
    void crear_UsuarioYEventoExisten_CreaComentario() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.of(usuario));

        when(eventoRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(evento));

        when(comentarioRepository.save(any(Comentario.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        ComentarioCrearRequestDto dto = new ComentarioCrearRequestDto(1L, "Nuevo comentario");

        ComentarioResponseDto response = comentarioService.crear(dto, authentication);

        assertEquals("Nuevo comentario", response.contenido());
        assertEquals(evento.getId(), response.eventoId());

        assertEquals(2, usuario.getComentarios().size());
        assertEquals(2, evento.getComentarios().size());

        Comentario comentarioGuardado = usuario.getComentarios().get(1);

        assertEquals(usuario, comentarioGuardado.getEscritor());
        assertEquals(evento, comentarioGuardado.getEvento());
        assertTrue(evento.getComentarios().contains(comentarioGuardado));

        verify(comentarioRepository).save(any(Comentario.class));
    }


    @Test
    void modificar_UsuarioNoExiste_LanzaExcepcion() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.empty());

        ComentarioModificarRequestDto dto = new ComentarioModificarRequestDto(1L, "Contenido modificado");

        assertThrows(UsuarioNoEncontradoException.class, () -> 
                comentarioService.modificar(dto, authentication));
    }


    @Test
    void modificar_ComentarioNoExiste_LanzaExcepcion() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.of(usuario));

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.empty());

        ComentarioModificarRequestDto dto = new ComentarioModificarRequestDto(1L, "Contenido modificado");

        assertThrows(ComentarioNoEncntradoException.class, () -> 
            comentarioService.modificar(dto, authentication));
    }

    @Test
    void modificar_UsuarioNoEsAutor_LanzaExcepcion() {

        Authentication authentication = crearAuthentication("otroUsuario");

        when(usuarioRepository.findByUsername("otroUsuario"))
            .thenReturn(Optional.of(otroUsuario));

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        ComentarioModificarRequestDto dto = new ComentarioModificarRequestDto(1L, "Contenido modificado");

        assertThrows(AccesoNoAutorizadoException.class, () -> 
            comentarioService.modificar(dto, authentication));
    }


    @Test
    void modificar_UsuarioEsAutor_ActualizaContenido() {

        Authentication authentication = crearAuthentication("usuario");

        when(usuarioRepository.findByUsername("usuario"))
            .thenReturn(Optional.of(usuario));

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        ComentarioModificarRequestDto dto = new ComentarioModificarRequestDto(1L, "Contenido modificado");

        ComentarioResponseDto response = comentarioService.modificar(dto, authentication);

        assertEquals("Contenido modificado", response.contenido());
        assertEquals("Contenido modificado", comentario.getContenido());
    }



    @Test
    void eliminar_ComentarioNoExiste_LanzaExcepcion() {

        Authentication authentication = mock(Authentication.class);

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.empty());

        assertThrows(ComentarioNoEncntradoException.class, () ->
            comentarioService.eliminar(1L, authentication));

        verify(comentarioRepository, never()).delete(any(Comentario.class));
    }


    @Test
    void eliminar_UsuarioEsAutor_EliminaComentario() {

        Authentication authentication = crearAuthenticationParaEliminar("usuario");

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        comentarioService.eliminar(1L, authentication);

        assertFalse(usuario.getComentarios().contains(comentario));
        assertFalse(evento.getComentarios().contains(comentario));

        verify(comentarioRepository).delete(comentario);
    }


    @Test
    void eliminar_UsuarioNoEsAutorNiModeradorNiAdmin_LanzaExcepcion() {

        Authentication authentication = crearAuthenticationParaEliminar("otroUsuario");

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        assertThrows(AccesoNoAutorizadoException.class, () ->
            comentarioService.eliminar(1L, authentication));

        verify(comentarioRepository, never()).delete(any(Comentario.class));
    }


    @Test
    void eliminar_UsuarioEsModerador_EliminaComentario() {

        Authentication authentication = crearAuthenticationConRol(
            "moderador",
            "ROLE_MODERADOR"
        );

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        comentarioService.eliminar(1L, authentication);

        verify(comentarioRepository).delete(comentario);
    }


    @Test
    void eliminar_UsuarioEsAdministrador_EliminaComentario() {

        Authentication authentication = crearAuthenticationConRol(
            "administrador",
            "ROLE_ADMINISTRADOR"
        );

        when(comentarioRepository.obtenerPorId(1L))
            .thenReturn(Optional.of(comentario));

        comentarioService.eliminar(1L, authentication);

        verify(comentarioRepository).delete(comentario);
    }


    private Authentication crearAuthenticationParaEliminar(String username) {
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn(username);
        when(authentication.getAuthorities()).thenReturn(List.of());

        return authentication;
    }


    private Authentication crearAuthenticationConRol(String username, String rol) {
        Authentication authentication = mock(Authentication.class);

        when(authentication.getName()).thenReturn(username);

        doReturn(Collections.singletonList(new SimpleGrantedAuthority(rol)))
            .when(authentication).getAuthorities();

        return authentication;
    }

}
