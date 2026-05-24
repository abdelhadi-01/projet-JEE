package org.example.transportapp.service;

import org.example.transportapp.config.JwtUtil;
import org.example.transportapp.dto.LoginRequest;
import org.example.transportapp.dto.LoginResponse;
import org.example.transportapp.dto.RegisterRequest;
import org.example.transportapp.entity.User;
import org.example.transportapp.entity.Role;
import org.example.transportapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    // ========== LOGIN ==========
    public LoginResponse login(LoginRequest request) {
        LoginResponse response = new LoginResponse();

        User user = userRepository.findByEmail(request.getEmail()).orElse(null);

        if (user == null) {
            response.setMessage("Email ou mot de passe incorrect");
            return response;
        }

        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            response.setMessage("Email ou mot de passe incorrect");
            return response;
        }

        if (!user.getIsActive()) {
            response.setMessage("Compte désactivé");
            return response;
        }

        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        response.setSuccess(true);
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole().name());
        response.setToken(token);
        response.setMessage("Connexion réussie");

        return response;
    }

    // ========== REGISTER ==========
    public LoginResponse register(RegisterRequest request) {
        LoginResponse response = new LoginResponse();

        System.out.println("=== INSCRIPTION ===");
        System.out.println("Email: " + request.getEmail());
        System.out.println("Nom: " + request.getFullName());
        System.out.println("Téléphone: " + request.getPhone());
        System.out.println("Rôle: " + request.getRole());

        // Vérifier si l'email existe déjà
        if (userRepository.existsByEmail(request.getEmail())) {
            response.setMessage("Cet email est déjà utilisé");
            return response;
        }

        // Vérifier si le téléphone existe déjà
        if (userRepository.existsByPhone(request.getPhone())) {
            response.setMessage("Ce numéro de téléphone est déjà utilisé");
            return response;
        }

        // Créer le nouvel utilisateur
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());
        user.setFullName(request.getFullName());
        user.setPassword(passwordEncoder.encode(request.getPassword()));

        // Gestion du rôle
        Role userRole;
        try {
            userRole = Role.valueOf(request.getRole());
        } catch (Exception e) {
            userRole = Role.CLIENT;
        }
        user.setRole(userRole);

        user.setIsActive(true);
        user.setRating(0.0);
        user.setTotalTrips(0);

        userRepository.save(user);
        System.out.println("✅ Utilisateur créé avec ID: " + user.getId());

        // Générer le token
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());

        response.setSuccess(true);
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFullName(user.getFullName());
        response.setRole(user.getRole().name());
        response.setToken(token);
        response.setMessage("Inscription réussie");

        return response;
    }
}