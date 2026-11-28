package com.kmp.cargonaut.Vehicle;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface VehicleRepository extends JpaRepository<Vehicle , Long> {
    public Vehicle findVehicleByID(Long ID);
}
