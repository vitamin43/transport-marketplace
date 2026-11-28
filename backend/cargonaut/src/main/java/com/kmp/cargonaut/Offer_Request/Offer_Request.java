package com.kmp.cargonaut.Offer_Request;

import com.kmp.cargonaut.Location.*;
import com.kmp.cargonaut.User.User;

import jakarta.persistence.*;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NegativeOrZero;
import jakarta.validation.constraints.NotNull;

import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;

import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;
@MappedSuperclass
public abstract class Offer_Request {

 
    
    /*NOTES:
        - Maybe Price in Dollars to ease conversion to different currencies on an international level?
            -> if we do this, then we will need to add a varible to save the Offer/request creation Day to ensure 
               the price isnt effected  by changes in the currencie conversion  as those change on a day to day basis
        -Maybe add that the Price per m³ will always rounded up to the nearest full m³ (if you have a 0.3m³ item you will still pay for a full m³)

    */

    @Future(message = "startDate must be in the Future" )
    private LocalDate startDate;
    @Future(message = "endDate must be in the Future" )
    private LocalDate endDate;

    @NotNull(message = "StartLocation is required")
    @OneToOne
    @JoinColumn(name = "start_location_id", nullable = false)
    private Location startLocation;
    @OneToOne
    @JoinColumn(name = "end_location_id", nullable = false)
    @NotNull(message = "endLocation is required")
    private Location endLocation;

    @ManyToOne
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private User user;




    @OneToMany
    private List<Location> locationInbetween = new ArrayList<Location>();

    @NegativeOrZero(message = "distance needs to be bigger than 0")
    private double distance; // in km
    private boolean negotiable;
    private double pricePeople;
    private double priceCargoPerVolume;// price per m³
    private String restrictions;
    private Status current;
    private double startWeight; //in kg
    

    @OneToMany
    private List<EvalDriver> evalDriver = new ArrayList<EvalDriver>();
    @OneToMany
    private List<EvalPassenger> evalPassenger = new ArrayList<EvalPassenger>();;

    public Offer_Request(boolean negotiable, double pricePeople, double priceCargoPerVolume, String restrictions){
        this.negotiable = negotiable;
        this.pricePeople = pricePeople;
        this.priceCargoPerVolume = priceCargoPerVolume;
        this.restrictions = restrictions;
    }

    public Offer_Request(){

    }

    // Standard Getter/Setter 
    
    public User getUser(){
        return user;
    }

    public Status getCurrent(){
        return current;
    }

    public LocalDate getStartDate(){
        return startDate;
    }

    public LocalDate getEndDate(){
        return endDate;
    }

    public Location getStartLocation(){
        return startLocation;
    }

    public Location getEndLocation(){
        return endLocation;
    }

    public double getDistance(){
        return distance;
    }

    public boolean getNegotiable(){
        return negotiable;
    }

    public double getPricePeople(){
        return pricePeople;
    }

    public double getPriceCargoPerVolume(){
        return priceCargoPerVolume;
    }

    public String getRestrictions(){
        return restrictions;
    }

    public double getStartWeight(){
        return startWeight;
    }

    public void setUser(User user){
        this.user = user;
    }

    public void setStartDate(LocalDate startDate){
        this.startDate = startDate;
    }

    public void setEndDate(LocalDate endDate){
        this.endDate = endDate;
    }

    public void setStartLocation(Location StartLocation){
        this.startLocation = StartLocation;
    }

    public void setEndLocation(Location endLocation){
        this.endLocation = endLocation;
    }

    public void setDistance(double distance){
        this.distance = distance;
    }

    public void setNegotiable(boolean negotiable){
        this.negotiable = negotiable;
    }

    public void setPricePeople(double pricePeople){
        this.pricePeople = pricePeople;
    }

    public void setPriceCargoPerVolume(double priceCargoPerVolume){
        this.priceCargoPerVolume = priceCargoPerVolume;
    }

    public void setRestrictions(String restrictions){
        this.restrictions = restrictions;
    }

    public void setStartWeight(double startweight){
        this.startWeight = startweight;
    }


    public void advanceCurrent(){
        switch(current){
            case null:
            current = Status.notstarted;
            break;
            case notstarted:
            current = Status.running;
            break;
            case running:
            current = Status.completed;
            break;
            case completed:
            break;
        }
    }

    //Seperate function for locationInbetween as its an Arraylist

    public void addLocationInbetween(Location location){
        locationInbetween.add(location);
    }
  
    public void removeLocationInbetweenByIndex(int index){
        if(!locationInbetween.isEmpty()){
            locationInbetween.remove(index);
        }
    }
  
    public void removeLocationInbetweenByObject(Location location){
        if(!locationInbetween.isEmpty()){
            locationInbetween.remove(location);
        }
    }
  
    public Location getLocationInbetweenByIndex(int index){
        return locationInbetween.get(index);
    }
  
    public Location getLocationInbetweenByObject(Location location){
        int index = locationInbetween.indexOf(location);
        if(index < 0){
          // should add proper handeling 
          System.err.println("Location not Found");
          return null;
        }
        return locationInbetween.get(locationInbetween.indexOf(location));
    }
  
    public boolean containsLocation(Location location){
        for(Location l :  locationInbetween){
            if(l.getID() == location.getID()){
                return true;
            }
        }
        return false;
    }

    public List<Location> getLocationInbetweenList(){
        return locationInbetween;
    }


    //Seperate function for evaluations as its an Arraylist

    public void addEvalDriver(EvalDriver EvalDriver){
        evalDriver.add(EvalDriver);
    }
    
    public void removeEvalDriverByIndex(int index){
        if(!evalDriver.isEmpty()){
            evalDriver.remove(index);
        }
    }
  
    public void removeEvalDriverByObject(EvalDriver EvalDriver){
        if(!evalDriver.isEmpty()){
            evalDriver.remove(EvalDriver);
        }
    }
  
    public EvalDriver getEvalDriverByIndex(int index){
        return evalDriver.get(index);
    }
  
    public EvalDriver getEvalDriverByObject(EvalDriver EvalDriver){
        int index = evalDriver.indexOf(EvalDriver);
        if(index < 0){
          // should add proper handeling 
          System.err.println("Evaluation not Found");
          return null;
        }
        return evalDriver.get(evalDriver.indexOf(EvalDriver));
    }
  
    public List<EvalDriver> getEvalDriverList(){
        return evalDriver;
    }


    //-----------------------------------------


    public void addEvalPassenger(EvalPassenger EvalPassenger){
        evalPassenger.add(EvalPassenger);
    }
  
    public void removeEvalPassengerByIndex(int index){
        if(!evalPassenger.isEmpty()){
            evalPassenger.remove(index);
        }
    }
  
    public void removeEvalPassengerByObject(EvalPassenger EvalPassenger){
        if(!evalPassenger.isEmpty()){
            evalPassenger.remove(EvalPassenger);
        }
    }
  
    public EvalPassenger getEvalPassengerByIndex(int index){
        return evalPassenger.get(index);
    }
  
    public EvalPassenger getEvalPassengerByObject(EvalPassenger EvalPassenger){
        int index = evalPassenger.indexOf(EvalPassenger);
        if(index < 0){
          // should add proper handeling 
          System.err.println("Evaluation not Found");
          return null;
        }
        return evalPassenger.get(evalPassenger.indexOf(EvalPassenger));
    }
  
    public List<EvalPassenger> getEvalPassengerList(){
        return evalPassenger;
    }

    // custom Methods

    public void addRestrictions(String Restriction){
        this.restrictions += "/n" + Restriction;
    }
    
    /* 
    @Override
    public String toString(){
        return "ID : " +this.ID +"\n User_id : " + this.user.getId() + "\n distance";

    }
    */







 //implement a stupid update(why didnt i think of this earlyer)
    /* O user die drann teilnehmen -  ersteller speicher, werte cargo space/people space reduzieren (braucht extra class die die relation ship zwischen user und spezigischen werten herstellt)
     *  O  change vehicle , set/update cargo remainng etc.
     * R set/update cargo requested etc.
     *
     * 
     * 
     * 
     * 
     *
     * 
     * Request_O add remove singular  Location in between
     * Request_O update Start Location Endlocation
     *
    // add Evals(depends on  Brandon)

    mabey replcae HTTP with jason 

    find out why we cant delete location

    add x y z to offer for max free volue
    */





    /*  
        Eval get lists  Postmen APi andfragen und testen

        change remaining
        cahnge requested 


        eval add/remove


     * 
     * 
     */
}
