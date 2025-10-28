package com.datamonki.igris.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.datamonki.igris.usuario.dto.UsuarioSecurityDto;
import com.datamonki.igris.usuario.model.PerfilEnum; // Usar enum para comparação segura
import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.model.UsuarioPerfil;
import com.datamonki.igris.usuario.repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Serviço responsável por carregar os detalhes do usuário durante o processo de autenticação (login).
 */
@Service
public class CustomUserDetailService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private static final Logger logger = LoggerFactory.getLogger(CustomUserDetailService.class);

    @Autowired
    public CustomUserDetailService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Carrega os dados do usuário pelo login (username).
     * Este método é chamado pelo Spring Security durante a autenticação via formulário (login/senha).
     * Ele busca o usuário no banco e retorna um UserDetails.
     * Define o perfil inicial como ACESSO_COMUM. Se não, usa o primeiro perfil ativo encontrado.
     * @param login O login (username) fornecido na tentativa de login.
     * @return UserDetails contendo os dados do usuário e suas authorities (perfil inicial selecionado).
     * @throws UsernameNotFoundException Se o usuário não for encontrado ou não tiver nenhum perfil associado.
     */
    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        logger.debug("Tentando carregar usuário pelo login: {}", login);
        Usuario usuario = usuarioRepository.findByLogin(login)
                .orElseThrow(() -> {
                    logger.warn("Usuário não encontrado com login: {}", login);
                    return new UsernameNotFoundException("Usuário não encontrado com login: " + login);
                });

        if (usuario.getPerfis() == null || usuario.getPerfis().isEmpty()) {
             logger.error("Usuário {} encontrado, mas não possui NENHUM perfil associado.", login);
             throw new UsernameNotFoundException("Usuário encontrado, mas sem perfil associado.");
        }

        // --- LÓGICA DE SELEÇÃO DE PERFIL INICIAL (Prioriza ACESSO_COMUM ativo) ---
        List<UsuarioPerfil> perfisAtivos = usuario.getPerfis().stream()
                                             .filter(up -> up.getAtivo() != null && up.getAtivo()) // Considera apenas perfis marcados como ativos
                                             .collect(Collectors.toList());

        UsuarioPerfil perfilInicialSelecionado = null;

        if (!perfisAtivos.isEmpty()) {
            // Tenta encontrar o perfil ACESSO_COMUM ATIVO primeiro
            Optional<UsuarioPerfil> perfilComumAtivo = perfisAtivos.stream()
                .filter(up -> PerfilEnum.ACESSO_COMUM.getNome().equals(up.getPerfil().getNome()))
                .findFirst();

            if (perfilComumAtivo.isPresent()) {
                // Usa o ACESSO_COMUM ativo como inicial
                perfilInicialSelecionado = perfilComumAtivo.get();
                logger.info("Usuário {} logando com perfil inicial padrão (ACESSO_COMUM): {} na instituição {}",
                             login, perfilInicialSelecionado.getPerfil().getNome(), perfilInicialSelecionado.getInstituicao().getNome());
            } else {
                // Se ACESSO_COMUM não está ativo , usa o PRIMEIRO perfil ATIVO encontrado
                perfilInicialSelecionado = perfisAtivos.get(0);
                 logger.info("Usuário {} logando com o primeiro perfil ativo encontrado (não é ACESSO_COMUM): {} na instituição {}",
                             login, perfilInicialSelecionado.getPerfil().getNome(), perfilInicialSelecionado.getInstituicao().getNome());
            }
        } else {
            // Se NÃO HÁ perfis ativos, pega o primeiro perfil da lista (inativo)
            // Um usuário sem perfil ativo não deveria conseguir logar, mas mantemos um fallback.
            perfilInicialSelecionado = usuario.getPerfis().stream().findFirst().get(); // Pega o primeiro perfil qualquer
             logger.warn("Usuário {} não possui perfis ativos. Logando com o primeiro perfil encontrado (inativo): {} na instituição {}",
                             login, perfilInicialSelecionado.getPerfil().getNome(), perfilInicialSelecionado.getInstituicao().getNome());
        }


        // Cria o DTO UserDetails com os dados encontrados
        return new UsuarioSecurityDto(
                usuario.getIdUsuario(),             
                usuario.getLogin(),
                usuario.getNome(),
                usuario.getSenha(),                
                perfilInicialSelecionado.getPerfil().getNome(),
                perfilInicialSelecionado.getInstituicao().getNome(),
                perfilInicialSelecionado.getInstituicao().getIdInstituicao(),
                perfilInicialSelecionado.getEmailUsuario()
        );
    }

    /**
     * Método utilitário estático para obter o UsuarioSecurityDto do usuário atualmente autenticado
     * a partir do SecurityContextHolder.
     * @return O UsuarioSecurityDto do usuário logado.
     * @throws RuntimeException Se não houver usuário autenticado no contexto atual.
     */
    public static UsuarioSecurityDto getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof UsuarioSecurityDto) {
            return (UsuarioSecurityDto) authentication.getPrincipal();
        }
        logger.warn("Tentativa de obter usuário autenticado, mas nenhum encontrado no contexto.");
        throw new RuntimeException("Usuário não autenticado ou informações indisponíveis no contexto de segurança.");
    }
}

