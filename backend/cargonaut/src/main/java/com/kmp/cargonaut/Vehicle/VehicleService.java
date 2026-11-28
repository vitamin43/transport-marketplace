package com.kmp.cargonaut.Vehicle;

import com.kmp.cargonaut.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class VehicleService {

    private final UserRepository userRepository;
    private final VehicleRepository vehicleRepository;

    @Autowired
    public VehicleService(VehicleRepository vehicleRepository, UserRepository userRepository) {
        this.userRepository = userRepository;
        this.vehicleRepository = vehicleRepository;
    }

    public List<VehicleDTO> getAllVehicles(String email) {
        var user = userRepository.findUserByEmail(email);
        List<VehicleDTO> vehicles = new ArrayList<>();
        for (Vehicle vehicle : user.getVehicles()) {
            vehicles.add(createVehicleDTO(vehicle));
        }
        return vehicles;
    }

    public VehicleDTO createVehicle(String email, Vehicle vehicle) {

        var user = userRepository.findUserByEmail(email);
        vehicle.setUser(user);
        vehicleRepository.save(vehicle);

        user.addVehicle(vehicle);
        userRepository.save(user);

        return createVehicleDTO(vehicle);
    }

    public VehicleDTO updateVehicle(String email, VehicleDTO vehicleDTO) {
        var user = userRepository.findUserByEmail(email);

        Vehicle vehicle = user.getVehicles()
                .stream()
                .filter(v -> v.getID() == vehicleDTO.ID())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vehicle with ID " + vehicleDTO.ID() + " not found for user."));

        vehicle.setBrand(vehicleDTO.brand());
        vehicle.setModel(vehicleDTO.model());
        vehicle.setVehicleWeight(vehicleDTO.vehicleWeight());
        vehicle.setArea(vehicleDTO.area());
        vehicle.setMaxCargoWeight(vehicleDTO.maxCargoWeight());
        vehicle.setCooling(vehicleDTO.cooling());
        vehicle.setMaxNumberOfPeople(vehicleDTO.maxNumberOfPeople());
        vehicle.setOther(vehicleDTO.other());

        userRepository.save(user);
        vehicleRepository.save(vehicle);

        return createVehicleDTO(vehicle);
    }

    public void deleteVehicle(String email, VehicleDTO vehicleDTO) {
        var user = userRepository.findUserByEmail(email);
        if (user == null) {
            throw new IllegalArgumentException("User with email " + email + " not found.");
        }

        Vehicle vehicle = user.getVehicles()
                .stream()
                .filter(v -> v.getID() == vehicleDTO.ID())
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Vehicle with ID " + vehicleDTO.ID() + " not found for user."));

        user.getVehicles().remove(vehicle);
        vehicleRepository.delete(vehicle);

        userRepository.save(user);
    }

    private VehicleDTO createVehicleDTO(Vehicle vehicle) {
        return new VehicleDTO(
                vehicle.getID(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getVehicleWeight(),
                vehicle.getArea(),
                vehicle.getMaxCargoWeight(),
                vehicle.getCooling(),
                vehicle.getMaxNumberOfPeople(),
                vehicle.getOther()
        );
    }
}
