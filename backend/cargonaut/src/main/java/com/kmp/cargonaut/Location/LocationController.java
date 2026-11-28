package com.kmp.cargonaut.Location;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import com.kmp.cargonaut.User.UserRepository;

import org.springframework.stereotype.Controller;

@CrossOrigin
@Controller
@RequestMapping
public class LocationController {
    
    private final LocationService locationService;
    private final UserRepository userRepository;
    /*@GetMapping // means only can be used by get requests
    @ResponseBody
    public String Locationtest(){
        return "LocationTest";
    }*/

    @Autowired
    public LocationController(LocationService locationService,UserRepository userRepository){
        this.locationService = locationService;
        this.userRepository = userRepository;
    }


    @PostMapping("/private/location")
    public ResponseEntity<Location> createLocation(@RequestBody Location location, @AuthenticationPrincipal String email){
        if(userRepository.findUserByEmail(email) == null){
            return ResponseEntity.status(400).body(null);
        }
        Location createdlocation = locationService.createLocation(location);
        return ResponseEntity.status(201).body(createdlocation);
    }

    @GetMapping("/public/location/{locationid}")
    public ResponseEntity<Location> findLocationById(@PathVariable Long locationid){
        return ResponseEntity.status(200).body(locationService.findLocationByID(locationid));
    }

    //TODO : add find by country through to find by plz




    //----------------------DEBUG ZONE---------------------
    @GetMapping("public/location/DEBUG")
    public ResponseEntity<List<Location>> getDEBUGALLLocation(){
        return ResponseEntity.ok(locationService.getDEBUGALLLocation());
    }

    
}