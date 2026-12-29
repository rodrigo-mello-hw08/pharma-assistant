package api.catalog.service;

import api.catalog.domain.User;
import api.catalog.exception.RegistroNaoEncontradoException;
import api.catalog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {
    private final UserRepository users;

    public User requireUser(Long id) {
        return users.findById(id).orElseThrow(() -> new RegistroNaoEncontradoException("Usuário não encontrado."));
    }

    public User login(User credentials) {
        return users.findByUsernameAndPassword(credentials.getUsername(), credentials.getPassword())
                .orElseThrow(() -> new IllegalStateException("Falha no login."));
    }

    public User register(User user) {
        return users.saveAndFlush(user);
    }
}
