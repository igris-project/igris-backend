package com.datamonki.igris.common.setting;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.datamonki.igris.usuario.model.Usuario;
import com.datamonki.igris.usuario.repository.UsuarioRepository;

@Component
@Order(1)
public class UserPasswordUpdater implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD = "123456";

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        
        try {
            List<Usuario> allUsers = usuarioRepository.findAll();
            
            for (Usuario user : allUsers) {
                if (user.getSenha().equals("default")) {
                    user.setSenha(passwordEncoder.encode(DEFAULT_PASSWORD));
                    usuarioRepository.save(user);
                }
            }
            
        } catch (Exception e) {
            throw new RuntimeException("Error updating user passwords", e);
        }
    }
}  