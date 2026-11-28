package com.kmp.cargonaut.Offer;

import com.kmp.cargonaut.Offer_Request.*;
import com.kmp.cargonaut.User.User;

import java.util.ArrayList;
import java.util.List;

import com.kmp.cargonaut.Vehicle.*;

import jakarta.persistence.*;

@Entity
public class Offer extends Offer_Request{

    /*NOTES:
        - Maybe include that the vehical max Cargo/People is higher then the remaining to prevent advertising more area/Seats then are phyisically there
        - Maybe add check to ensure that remaining stuff is bigger then 0
    */
    

    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private long ID;


    // all the people that have accepted/ are included in the offer
    @ManyToMany
    private List<User> takerlist;


    private double remainingCapacityWeight;
    private int remainingCapacityPeople;
    private double remainingVolume;//in m³

    @ManyToOne
    @JoinColumn(name = "vehicle_id")
    private Vehicle assignedVehicle;

    public Offer(boolean Negotiable, double PricePeople, double PriceCargoPerVolume, String Restrictions, double remainingCapacityWeight, int remainingCapacityPeople, double remainingVolume, double startWeight){
        super(Negotiable, PricePeople, PriceCargoPerVolume, Restrictions);
        this.remainingCapacityPeople = remainingCapacityPeople;
        this.remainingCapacityWeight = remainingCapacityWeight;
        this.remainingVolume = remainingVolume;
        setStartWeight(startWeight);

        this.takerlist = new ArrayList<User>();

    }

    public Offer(){}

    // Standard Getter/Setter
    public long getID(){
        return ID;
    }

    public List<User> getTakerList(){
        return takerlist;
    }

    public double getRemainingCapacityWeight(){
        return remainingCapacityWeight;
    }

    public int getRemainingCapacityPeople(){
        return remainingCapacityPeople;
    }

    public double getRemainingVolume(){
        return remainingVolume;
    }

    public Vehicle getAssignedVehicle(){
        return assignedVehicle;
    }

    public void setRemainingCapacityWeight(double remainingCapacityWeight){
        this.remainingCapacityWeight = remainingCapacityWeight;
    }

    public void setRemainingCapacityPeople(int remainingCapacityPeople){
        this.remainingCapacityPeople = remainingCapacityPeople;
    }

    public void setRemainingVolume(double remainingVolume){
        this.remainingVolume = remainingVolume;
    }

    public void setAssignedVehicle(Vehicle assignedVehicle){
        this.assignedVehicle = assignedVehicle;
    }

    //function sfor takerlist as its a List

    public void addTakerList(User user){
        takerlist.add(user);
    }
  
    public void removeTakerListByIndex(int index){
        if(!takerlist.isEmpty()){
            takerlist.remove(index);
        }
    }
  
    public void removeTakerListByObject(User user){
        if(!takerlist.isEmpty()){
            takerlist.remove(user);
        }
    }
  
    public User getTakerListByIndex(int index){
        return takerlist.get(index);
    }
  
    public User getTakerListByObject(User user){
        int index = takerlist.indexOf(user);
        if(index < 0){
          // should add proper handeling 
          System.err.println("User in TakerList not Found");
          return null;
        }
        return takerlist.get(takerlist.indexOf(user));
    }

    // custom Methods

    public void changeVehicle(Vehicle assignedVehicle, double remainingCapacityWeight, int remainingCapacityPeople, double remainingVolume){
        this.assignedVehicle = assignedVehicle;
        setRemainingCapacityWeight(remainingCapacityWeight);
        setRemainingCapacityPeople(remainingCapacityPeople);
        setRemainingVolume(remainingVolume);
    }
}