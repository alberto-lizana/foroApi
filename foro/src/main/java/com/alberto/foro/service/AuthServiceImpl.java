package com.alberto.foro.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;

import static com.alberto.foro.config.ErroresConstantes.USUARIO_NO_ENCONTRADO;
import static com.alberto.foro.config.ErroresConstantes.CODIGO_INCORRECTO;
import static com.alberto.foro.config.ErroresConstantes.CODIGO_EXPIRADO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.alberto.foro.dto.CodigoRecuperarResponseDto;
import com.alberto.foro.dto.RecuperarPasswordRequestDto;
import com.alberto.foro.dto.RestablecerPasswordRequestDto;
import com.alberto.foro.exception.CodigoExpiradoException;
import com.alberto.foro.exception.CodigoInvalidoException;
import com.alberto.foro.exception.UsuarioNoEncontradoException;
import com.alberto.foro.model.PasswordResetToken;
import com.alberto.foro.model.Usuario;
import com.alberto.foro.repository.PasswordResetTokenRepository;
import com.alberto.foro.repository.UsuarioRepository;
import com.alberto.foro.security.PasswordConfig;

@Service 
public class AuthServiceImpl implements AuthService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordResetTokenRepository passwordResetTokenRepository;
    private final PasswordConfig passwordConfig;

    private final SecureRandom secureRandom = new SecureRandom();

    public AuthServiceImpl(
        UsuarioRepository usuarioRepository, PasswordResetTokenRepository passwordResetTokenRepository,
        PasswordConfig passwordConfig
    ){
        this.usuarioRepository = usuarioRepository;
        this.passwordResetTokenRepository = passwordResetTokenRepository;
        this.passwordConfig = passwordConfig;
    }

    @Transactional 
    @Override
    public CodigoRecuperarResponseDto recuperarPassword(RecuperarPasswordRequestDto request) {

        Usuario usuario = usuarioRepository.findByEmail(request.email())
            .orElseThrow(() -> new UsuarioNoEncontradoException(USUARIO_NO_ENCONTRADO));

        PasswordResetToken passwordResetToken = passwordResetTokenRepository.encontrarCodigoPorIdUsuario(usuario.getId())
            .orElse(null);

        String codigo = String.valueOf(secureRandom.nextInt(100_000, 1_000_000));

        if (passwordResetToken != null) {

            passwordResetToken.setToken(codigo);
            passwordResetToken.setExpiracion(LocalDateTime.now().plusMinutes(10));

            PasswordResetToken tokenGuardado = passwordResetTokenRepository.save(passwordResetToken);

            return CodigoRecuperarResponseDto
                .builder()
                    .codigoString(tokenGuardado.getToken())
                .build();
        } 

        PasswordResetToken resetToken = PasswordResetToken.builder()
                .token(codigo)
                .expiracion(LocalDateTime.now().plusMinutes(10))
                .usuario(usuario)
                .build();

        PasswordResetToken tokenGuardado = passwordResetTokenRepository.save(resetToken);

        return CodigoRecuperarResponseDto
            .builder()
                .codigoString(tokenGuardado.getToken())
            .build();
    }

    @Transactional
    @Override
    public void restablecerPassword(RestablecerPasswordRequestDto request) {

        PasswordResetToken resetToken = passwordResetTokenRepository.encontrarPorToken(request.codigo())
            .orElseThrow(() -> new CodigoInvalidoException(CODIGO_INCORRECTO));

        if (resetToken.getExpiracion().isBefore(LocalDateTime.now())) {
            throw new CodigoExpiradoException(CODIGO_EXPIRADO);
        }

        Usuario usuario = resetToken.getUsuario();

        if (!usuario.getEmail().equals(request.email())) {
            throw new CodigoInvalidoException(CODIGO_INCORRECTO);
        }

        usuario.setPassword(passwordConfig.passwordEncoder().encode(request.nuevaPassword()));

        usuarioRepository.save(usuario);

        passwordResetTokenRepository.delete(resetToken);
    }

}

