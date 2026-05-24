package org.example.transportapp.service;

import org.example.transportapp.dto.TripRequest;
import org.example.transportapp.dto.TripResponse;
import org.example.transportapp.entity.Trip;
import org.example.transportapp.entity.User;
import org.example.transportapp.repository.TripRepository;
import org.example.transportapp.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;

@Service
public class TripService {

    @Autowired
    private TripRepository tripRepository;

    @Autowired
    private UserRepository userRepository;

    private double calculatePrice(TripRequest request) {
        double price = 15.0;

        if (request.getPickupLatitude() != null && request.getDropoffLatitude() != null) {
            double lat1 = request.getPickupLatitude();
            double lon1 = request.getPickupLongitude();
            double lat2 = request.getDropoffLatitude();
            double lon2 = request.getDropoffLongitude();

            double R = 6371;
            double dLat = Math.toRadians(lat2 - lat1);
            double dLon = Math.toRadians(lon2 - lon1);
            double a = Math.sin(dLat/2) * Math.sin(dLat/2) +
                    Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
                            Math.sin(dLon/2) * Math.sin(dLon/2);
            double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1-a));
            double distance = R * c;

            price += distance * 2;
            System.out.println("📏 Distance calculée: " + distance + " km");
        }

        if (request.getItemWeight() != null && request.getItemWeight() > 0) {
            price += request.getItemWeight() * 0.5;
        }

        System.out.println("💰 Prix calculé: " + Math.round(price));
        return Math.round(price);
    }

    public TripResponse createTrip(Long clientId, TripRequest request) {
        TripResponse response = new TripResponse();

        System.out.println("👤 Client ID: " + clientId);

        User client = userRepository.findById(clientId).orElse(null);
        if (client == null) {
            System.out.println("❌ Client non trouvé!");
            response.setSuccess(false);
            response.setMessage("Client non trouvé");
            return response;
        }

        System.out.println("✅ Client trouvé: " + client.getEmail());

        Trip trip = new Trip();
        trip.setClient(client);
        trip.setPickupAddress(request.getPickupAddress());
        trip.setDropoffAddress(request.getDropoffAddress());
        trip.setPickupLatitude(request.getPickupLatitude());
        trip.setPickupLongitude(request.getPickupLongitude());
        trip.setDropoffLatitude(request.getDropoffLatitude());
        trip.setDropoffLongitude(request.getDropoffLongitude());
        trip.setItemDescription(request.getItemDescription());
        trip.setItemWeight(request.getItemWeight() != null ? request.getItemWeight() : 0);
        trip.setVehicleType(request.getVehicleType());
        trip.setStatus("PENDING");
        trip.setPrice(calculatePrice(request));

        tripRepository.save(trip);
        System.out.println("✅ Trajet sauvegardé avec ID: " + trip.getId());

        response.setSuccess(true);
        response.setId(trip.getId());
        response.setMessage("Demande créée avec succès");
        response.setPrice(trip.getPrice());

        return response;
    }

    public List<Trip> getClientTrips(Long clientId) {
        User client = userRepository.findById(clientId).orElse(null);
        if (client == null) return new ArrayList<>();
        return tripRepository.findByClient(client);
    }

    // ========== MÉTHODES POUR CHAUFFEUR ==========

    // Récupérer les trajets disponibles (PENDING)
    public List<Trip> getAvailableTrips() {
        return tripRepository.findByStatus("PENDING");
    }

    // Récupérer les trajets d'un chauffeur
    public List<Trip> getDriverTrips(Long driverId) {
        return tripRepository.findByDriverId(driverId);
    }

    // Accepter un trajet
    public TripResponse acceptTrip(Long tripId, Long driverId) {
        TripResponse response = new TripResponse();

        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip == null) {
            response.setSuccess(false);
            response.setMessage("Trajet non trouvé");
            return response;
        }

        if (!"PENDING".equals(trip.getStatus())) {
            response.setSuccess(false);
            response.setMessage("Ce trajet a déjà été accepté par un autre chauffeur");
            return response;
        }

        User driver = userRepository.findById(driverId).orElse(null);
        if (driver == null) {
            response.setSuccess(false);
            response.setMessage("Chauffeur non trouvé");
            return response;
        }

        trip.setDriver(driver);
        trip.setStatus("ACCEPTED");
        tripRepository.save(trip);

        response.setSuccess(true);
        response.setMessage("Trajet accepté avec succès");
        return response;
    }

    // Démarrer un trajet
    public TripResponse startTrip(Long tripId) {
        TripResponse response = new TripResponse();

        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip == null) {
            response.setSuccess(false);
            response.setMessage("Trajet non trouvé");
            return response;
        }

        if (!"ACCEPTED".equals(trip.getStatus())) {
            response.setSuccess(false);
            response.setMessage("Le trajet doit être accepté avant de démarrer");
            return response;
        }

        trip.setStatus("IN_PROGRESS");
        tripRepository.save(trip);

        response.setSuccess(true);
        response.setMessage("Trajet démarré");
        return response;
    }
    public List<Trip> getDriverCompletedTrips(Long driverId) {
        return tripRepository.findByDriverIdAndStatus(driverId, "COMPLETED");
    }
    // Terminer un trajet
    public TripResponse completeTrip(Long tripId) {
        TripResponse response = new TripResponse();

        Trip trip = tripRepository.findById(tripId).orElse(null);
        if (trip == null) {
            response.setSuccess(false);
            response.setMessage("Trajet non trouvé");
            return response;
        }

        if (!"IN_PROGRESS".equals(trip.getStatus())) {
            response.setSuccess(false);
            response.setMessage("Le trajet doit être en cours pour le terminer");
            return response;
        }

        trip.setStatus("COMPLETED");
        tripRepository.save(trip);

        response.setSuccess(true);
        response.setMessage("Trajet terminé avec succès");
        return response;
    }
}