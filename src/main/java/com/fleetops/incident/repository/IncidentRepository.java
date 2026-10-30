
package com.fleetops.incident.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.fleetops.incident.entity.Incident;

@Repository
public interface IncidentRepository extends JpaRepository<Incident, Long> {

    // Récupérer les incidents associés à une tournée
    List<Incident> findByRouteId(Long routeId);

    // Récupérer les incidents selon leur statut
    List<Incident> findByStatus(String status);
}
