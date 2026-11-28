package com.kmp.cargonaut.Request;

import com.kmp.cargonaut.Vehicle.Vehicle;
import com.kmp.cargonaut.Vehicle.VehicleDTO;

import jakarta.validation.constraints.Future;

import java.time.LocalDate;
import java.util.List;

import com.kmp.cargonaut.User.UserOfferDTO;
import com.kmp.cargonaut.Location.*;
import com.kmp.cargonaut.Offer_Request.Status;

public record RequestDTO(


    long ID,
    UserOfferDTO user,
    boolean negotiable,
    double pricePeople,
    double priceCargoPerVolume,// price per m³
    String restrictions,
    double distance,
    double requestedCapacityWeight,
    int requestedCapacityPeople,
    double requestedVolume,
    UserOfferDTO accepted,
    Location startLocation,
    Location endLocation,
    List<Location> locationInbetween,
    @Future(message = "startDate must be in the Future" )
    LocalDate startDate,
    @Future(message = "endDate must be in the Future" )
    LocalDate endDate,
    Status current,
    double startweight
){

    public long getID(){
        return ID;
    }

    public UserOfferDTO getUser(){
        return user;
    }
    public boolean getNegotiable(){
        return negotiable;
    }
    public double getPricePeople(){
        return pricePeople();
    }
    public double getPriceCargoPerVolume(){
        return priceCargoPerVolume;
    }
    public String getRestrictions(){
        return restrictions;
    }
    public double getDistance(){
        return distance;
    }
    public double getRequestedCapacityWeight(){
        return requestedCapacityWeight;
    }
    public int getRequestedCapacityPeople(){
        return requestedCapacityPeople;
    }
    public double getRequestedVolume(){
        return requestedVolume;
    }
    public UserOfferDTO getAccepted(){
        return accepted;
    }
    public Location getStartLocation(){
        return startLocation;
    }
    public Location getEndLocation(){
        return endLocation;
    }
    public List<Location> getLocationInbetween(){
        return locationInbetween;
    }
    public LocalDate getStartDate(){
        return startDate;
    }
    public LocalDate getEndDate(){
        return endDate;
    }
    public Status getCurrent(){
        return current;
    }
    public double getStartweight(){
        return startweight;
    }
}