package br.com.medpro.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import br.com.medpro.infra.security.TokenService;
import br.com.medpro.model.dto.DadosAutenticacao;
import br.com.medpro.model.dto.DadosTokenJWT;
import br.com.medpro.model.entity.Usuario;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/login")
public class AutenticacaoController {

    private final AuthenticationManager manager;
    private final TokenService tokenService;

    public AutenticacaoController(AuthenticationManager manager, TokenService tokenService) {
        this.manager = manager;
        this.tokenService = tokenService;
    }

    @PostMapping
    public ResponseEntity<DadosTokenJWT> efetuarLogin(@RequestBody @Valid DadosAutenticacao dados) {
        try {
            var authToken = new UsernamePasswordAuthenticationToken(dados.login(), dados.senha());
            var autenticacao = manager.authenticate(authToken);
            return ResponseEntity.ok(new DadosTokenJWT(tokenService.gerarToken((Usuario) autenticacao.getPrincipal())));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(401).build();
        }
    }
}
