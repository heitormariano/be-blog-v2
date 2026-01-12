package br.com.blog.auth.service;

import br.com.blog.auth.dto.LoginRequest;
import br.com.blog.auth.dto.LoginResponse;
import br.com.blog.auth.dto.RegisterRequest;
import br.com.blog.auth.dto.RegisterResponse;
import br.com.blog.security.jwt.JwtService;
import br.com.blog.user.entity.User;
import br.com.blog.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Realiza o login do usuário e gera o JWT
     */
    public LoginResponse login(LoginRequest request) {

        // Cria o token de autenticação com as credenciais informadas
        UsernamePasswordAuthenticationToken authToken =
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                );

        // Spring Security autentica o usuário
        Authentication authentication =
                authenticationManager.authenticate(authToken);

        // Gera o JWT usando os dados do usuário autenticado
        String token = jwtService.generateToken(authentication);

        // Retorna o token ao cliente
        return new LoginResponse(token, request.getUsername());
    }

    /**
     * Registra novos usuários no banco H2
     */
    public RegisterResponse register(RegisterRequest request) {

        // Verifica se usuário já existe
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Usuário já existe");
        }

        // Cria entidade User
        User user = new User();
        user.setUsername(request.getUsername());

        // Criptografa senha
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Salva no banco
        User savedUser = userRepository.save(user);

        // Retorna resposta
        return new RegisterResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                "Usuário cadastrado com sucesso"
        );
    }

}

