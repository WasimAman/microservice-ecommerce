package com.wasim.service;

import com.wasim.jwt.JwtUtil;
import com.wasim.model.User;
import com.wasim.payload.response.AuthResponse;
import com.wasim.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    public AuthResponse signup(User user) throws  Exception {
        if(userRepository.existsByUsername(user.getUsername())){
            throw new Exception("User already exist with username: "+ user.getUsername());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        User savedUser = userRepository.save(user);
        return new AuthResponse(
                null,
                savedUser,
                "Registration successful"
        );
    }
    public AuthResponse login(String username, String password){

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(username, password)
        );

        User user = userRepository.findByUsername(username)
                .orElseThrow();

        String token = jwtUtil.generateToken(authentication);

        return new AuthResponse(token, user, "Login successful");
    }
}
