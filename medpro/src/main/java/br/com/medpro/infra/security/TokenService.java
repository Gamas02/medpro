package br.com.medpro.infra.security;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;

import br.com.medpro.model.entity.Usuario;

@Service
public class TokenService {

    private static final String ISSUER = "API medpro";
    private static final Duration VALIDADE = Duration.ofHours(2);

    private final Algorithm algoritmo;

    public TokenService(@Value("${api.security.token.secret}") String secret) {
        this.algoritmo = Algorithm.HMAC256(secret);
    }

    public String gerarToken(Usuario usuario) {
        return JWT.create()
                .withIssuer(ISSUER)
                .withSubject(usuario.getLogin())
                .withExpiresAt(Instant.now().plus(VALIDADE))
                .sign(algoritmo);
    }

    /** Retorna o login do token, ou vazio se o token for inválido ou estiver expirado. */
    public Optional<String> getSubject(String token) {
        try {
            return Optional.ofNullable(JWT.require(algoritmo).withIssuer(ISSUER).build().verify(token).getSubject());
        } catch (JWTVerificationException e) {
            return Optional.empty();
        }
    }
}
