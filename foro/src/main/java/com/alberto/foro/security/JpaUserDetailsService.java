package com.alberto.foro.security;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alberto.foro.model.Usuario;
import com.alberto.foro.repository.UsuarioRepository;



@Service 
public class JpaUserDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public JpaUserDetailsService(UsuarioRepository usuarioRepository){
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Vemos si existe el usuario vía su username
        Usuario usuario = usuarioRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException(
                String.format( "username %s no existe en el sistema", username)
            ));

        // Convertimos los roles nuestros al formato o contexto de autoridades que Spring Security entiende
        List<GrantedAuthority> authorities =  usuario.getAsignacionesRoles()
            .stream()
            .map(r -> new SimpleGrantedAuthority(r.getRol().getNombre()))
            .collect(Collectors.toList());

        // Instanciamos la clase User de SpringSecurity y la creamos con los datos de nuestro usuario 
        return new User(
            usuario.getUsername(), 
            usuario.getPassword(), 
            usuario.getIsActive(), 
            true, 
            true, 
            true,  
            authorities
        );
    }
}
