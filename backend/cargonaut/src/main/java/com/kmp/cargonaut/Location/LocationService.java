package com.kmp.cargonaut.Location;


import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


@Service
public class LocationService {
    
    private final LocationRepository locationRepository;


    @Autowired
    public LocationService(LocationRepository locationRepository){
        this.locationRepository = locationRepository;   
    }

    public Location createLocation(Location location){
        Location savedLocation = locationRepository.save(location);
        return savedLocation;
    }

    public Location findLocationByID(long id){
        return locationRepository.findLocationByID(id);
    }

    public List<Location> findLocationByCountry(String country){
        return locationRepository.findLocationByCountry(country);
    }

    public List<Location> findLocationByStaate(String staate){
        return locationRepository.findLocationByStaate(staate);
    }

    public List<Location> findLocationByAdress(String adress){
        return locationRepository.findLocationByAdress(adress);
    }

    public List<Location> findLocationByPlz(String plz){
        return locationRepository.findLocationByPlz(plz);
    }

    public void deleteLocationById(long id){
        locationRepository.deleteById(id);
    }



    public List<Location> getDEBUGALLLocation(){
        return locationRepository.findAll();
    }




}
