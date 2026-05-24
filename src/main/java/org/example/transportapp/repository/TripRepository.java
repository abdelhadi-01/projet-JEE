package org.example.transportapp.repository;

import org.example.transportapp.entity.Trip;
import org.example.transportapp.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TripRepository extends JpaRepository<Trip, Long> {
    List<Trip> findByClient(User client);
    List<Trip> findByDriver(User driver);
    List<Trip> findByDriverId(Long driverId);  // ← AJOUTER
    List<Trip> findByStatus(String status);     // ← AJOUTER
    List<Trip> findByDriverIdAndStatus(Long driverId, String status);
    long countByDriverIdAndStatus(Long driverId, String status);
}