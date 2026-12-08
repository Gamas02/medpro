package br.com.medpro.infra.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import br.com.medpro.model.entity.Usuario;
import br.com.medpro.repository.UsuarioRepository;

/**
 * Cria o usuário inicial a partir das variáveis ADMIN_LOGIN e ADMIN_PASSWORD, se ainda não existir.
 * Assim nenhuma senha fica versionada no código ou nas migrations.
 */
@Component
public class UsuarioInicial implements ApplicationRunner {

    private final UsuarioRepository repository;
    private final PasswordEncoder encoder;
    private final String login;
    private final String senha;

    public UsuarioInicial(UsuarioRepository repository, PasswordEncoder encoder,
            @Value("${api.security.admin.login:}") String login,
            @Value("${api.security.admin.password:}") String senha) {
        this.repository = repository;
        this.encoder = encoder;
        this.login = login;
        this.senha = senha;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (StringUtils.hasText(login) && StringUtils.hasText(senha) && repository.findByLogin(login).isEmpty()) {
            repository.save(new Usuario(login, encoder.encode(senha)));
        }
    }
}
