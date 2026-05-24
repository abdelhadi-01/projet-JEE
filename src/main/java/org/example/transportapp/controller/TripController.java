package org.example.transportapp.controller;

import org.example.transportapp.dto.TripRequest;
import org.example.transportapp.dto.TripResponse;
import org.example.transportapp.entity.Trip;
import org.example.transportapp.entity.User;
import org.example.transportapp.service.TripService;
import org.example.transportapp.config.JwtUtil;
import org.example.transportapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/trips")
@CrossOrigin(origins = "*")
public class TripController {

    @Autowired
    private TripService tripService;

    @Autowired
    private JwtUtil jwtUtil;

    @Autowired
    private UserRepository userRepository;

    private Long getUserIdFromToken(String token) {
        try {
            if (token == null || token.isEmpty()) {
                System.out.println("❌ Token est null ou vide");
                return null;
            }

            String jwt = token.replace("Bearer ", "");
            String email = jwtUtil.extractEmail(jwt);
            System.out.println("📧 Email extrait: " + email);

            User user = userRepository.findByEmail(email).orElse(null);
            if (user == null) {
                System.out.println("❌ Utilisateur non trouvé");
                return null;
            }

            System.out.println("✅ User ID: " + user.getId());
            return user.getId();

        } catch (Exception e) {
            System.out.println("❌ Erreur: " + e.getMessage());
            return null;
        }
    }

    @PostMapping
    public TripResponse createTrip(
            @RequestHeader(value = "Authorization", required = false) String token,
            @RequestBody TripRequest request) {

        System.out.println("=== 🚚 CRÉATION TRAJET ===");

        Long userId = getUserIdFromToken(token);
        if (userId == null) {
            TripResponse response = new TripResponse();
            response.setSuccess(false);
            response.setMessage("Utilisateur non authentifié. Veuillez vous reconnecter.");
            return response;
        }

        return tripService.createTrip(userId, request);
    }

    @GetMapping("/client")
    public List<Trip> getClientTrips(@RequestHeader(value = "Authorization", required = false) String token) {
        Long userId = getUserIdFromToken(token);
        if (userId == null) return List.of();
        return tripService.getClientTrips(userId);
    }

    // Récupérer les demandes disponibles (PENDING)
    @GetMapping("/available")
    public List<Trip> getAvailableTrips() {
        return tripService.getAvailableTrips();  // ← Utilise tripService
    }

    // Récupérer les trajets du chauffeur connecté
    @GetMapping("/driver")
    public List<Trip> getDriverTrips(@RequestHeader(value = "Authorization", required = false) String token) {
        Long driverId = getUserIdFromToken(token);
        if (driverId == null) return List.of();
        return tripService.getDriverTrips(driverId);  // ← Utilise tripService
    }

    // Accepter une demande
    @PostMapping("/{id}/accept")
    public TripResponse acceptTrip(
            @PathVariable Long id,
            @RequestHeader(value = "Authorization", required = false) String token) {
        Long driverId = getUserIdFromToken(token);
        if (driverId == null) {
            TripResponse response = new TripResponse();
            response.setSuccess(false);
            response.setMessage("Chauffeur non authentifié");
            return response;
        }
        return tripService.acceptTrip(id, driverId);
    }

    // Démarrer un trajet
    @PostMapping("/{id}/start")
    public TripResponse startTrip(@PathVariable Long id) {
        return tripService.startTrip(id);
    }

    // Terminer un trajet
    @PostMapping("/{id}/complete")
    public TripResponse completeTrip(@PathVariable Long id) {
        return tripService.completeTrip(id);
    }
    @GetMapping("/driver/completed")
    public List<Trip> getDriverCompletedTrips(@RequestHeader(value = "Authorization", required = false) String token) {
        Long driverId = getUserIdFromToken(token);
        if (driverId == null) return List.of();
        System.out.println("📜 Récupération historique pour chauffeur ID: " + driverId);
        return tripService.getDriverCompletedTrips(driverId);
    }
}