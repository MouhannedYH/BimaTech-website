package com.example.bimatech.controllers;

import com.example.bimatech.entities.LoginRequest;
import com.example.bimatech.entities.User;
import com.example.bimatech.repository.UserRepository;
import com.example.bimatech.security.JwtTokenUtil;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.GeneralSecurityException;
import java.util.*;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentication", description = "Admin & Candidate Authentication")
public class AuthController {

    private final UserRepository userRepository;
    private final JwtTokenUtil jwtTokenUtil;
    private final PasswordEncoder passwordEncoder;

    private static final String GOOGLE_CLIENT_ID = "608183994693-ob6sqdevp1mao4jm84f1i9gs9i6voe4a.apps.googleusercontent.com";

    public AuthController(UserRepository userRepository,
                          JwtTokenUtil jwtTokenUtil,
                          PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.jwtTokenUtil = jwtTokenUtil;
        this.passwordEncoder = passwordEncoder;
    }

    // 🔹 REGISTER (User normal)
    @PostMapping("/register")
    public Map<String, String> register(@RequestBody User newUser) {
        if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));
        newUser.setApproved(false);
        newUser.setRole(User.Role.CANDIDAT);
        userRepository.save(newUser);

        return Map.of("message", "Registration successful. Awaiting admin approval.");
    }

    // 🔹 LOGIN (ADMIN uniquement)
    @PostMapping("/login")
    public Map<String, Object> login(@RequestBody LoginRequest loginRequest) {
        User user = userRepository.findByEmail(loginRequest.getEmail())
                .orElseThrow(() -> new RuntimeException("User not found"));

        if (!user.isApproved())
            throw new RuntimeException("Your account is not yet approved.");

        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword()))
            throw new RuntimeException("Invalid credentials");

        if (user.getRole() != User.Role.ADMIN)
            throw new RuntimeException("Access denied: Not an admin");

        String token = jwtTokenUtil.generateToken(user);

        Map<String, Object> response = new HashMap<>();
        response.put("token", token);
        response.put("user", Map.of("name", user.getUsername() , "email", user.getEmail(), "role", user.getRole()));
        return response;
    }

    // 🔹 GOOGLE LOGIN (Admin ou Candidat)
    // 🔹 GOOGLE LOGIN (Admin uniquement)
    @PostMapping("/oauth2/google")
    public Map<String, Object> googleLogin(@RequestBody Map<String, String> request) {
        String tokenId = request.get("tokenId");
        if (tokenId == null || tokenId.isEmpty()) {
            throw new RuntimeException("Token ID is missing");
        }

        try {
            // Initialiser le transport et le factory JSON
            var transport = GoogleNetHttpTransport.newTrustedTransport();
            var jsonFactory = GsonFactory.getDefaultInstance();

            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(transport, jsonFactory)
                    .setAudience(Collections.singletonList(GOOGLE_CLIENT_ID))
                    .build();

            GoogleIdToken idToken = verifier.verify(tokenId);
            if (idToken == null) throw new RuntimeException("Invalid Google token");

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            String name = (String) payload.get("name");

            if (email == null || email.isEmpty()) {
                throw new RuntimeException("Email not found in Google token");
            }

            // Vérifie si l'utilisateur existe déjà
            User user = userRepository.findByEmail(email).orElseGet(() -> {
                User u = new User();
                u.setEmail(email);
                // Si le nom est vide ou null, utilise la partie avant @ du mail
                u.setUsername((name != null && !name.isEmpty()) ? name : email.split("@")[0]);
                u.setApproved(true); // Approuvé automatiquement
                u.setRole(User.Role.ADMIN); // Rôle ADMIN
                u.setPassword(""); // Aucun mot de passe pour Google login
                return userRepository.save(u);
            });

            // Générer le token JWT
            String jwt = jwtTokenUtil.generateToken(user);

            // Construire la réponse
            Map<String, Object> response = new HashMap<>();
            response.put("token", jwt);

            Map<String, Object> userMap = new HashMap<>();
            userMap.put("name", user.getUsername() != null ? user.getUsername() : "");
            userMap.put("email", user.getEmail() != null ? user.getEmail() : "");
            userMap.put("role", user.getRole() != null ? user.getRole() : User.Role.ADMIN);

            response.put("user", userMap);

            return response;

        } catch (GeneralSecurityException | java.io.IOException e) {
            throw new RuntimeException("Google token verification failed: " + e.getMessage());
        }
    }

    @PostMapping("/logout")
    public Map<String, String> logout() {
        return Map.of("message", "Logged out successfully");
    }

    @PutMapping("/approve/{id}")
    public Map<String, String> approveUser(@PathVariable int id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));
        user.setApproved(true);
        userRepository.save(user);
        return Map.of("message", "User approved successfully");
    }
}

