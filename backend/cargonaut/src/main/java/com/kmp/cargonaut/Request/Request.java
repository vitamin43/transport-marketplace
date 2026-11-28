package com.kmp.cargonaut.Request;

import com.kmp.cargonaut.Offer_Request.*;
import com.kmp.cargonaut.User.User;
import jakarta.persistence.*;

@Entity
public class Request extends Offer_Request{

    /*NOTES:

    */
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private long ID;

    @ManyToOne
    @JoinColumn
    private User accepted;


    private double requestedCapacityWeight;
    private int requestedCapacityPeople;
    private double requestedVolume;//in m³

    public Request(boolean Negotiable, double PricePeople, double PriceCargoPerVolume, String Restrictions, double requestedCapacityWeight, int requestedCapacityPeople, double requestedVolume){
        super(Negotiable, PricePeople, PriceCargoPerVolume, Restrictions);
        this.requestedCapacityPeople = requestedCapacityPeople;
        this.requestedCapacityWeight = requestedCapacityPeople;
        this.requestedVolume = requestedVolume;
    }

    public Request(){}

    // Standard Getter/Setter
    public long getID(){
        return ID;
    }

    public User getAccepted(){
        return accepted;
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

    public void setRequestedCapacityWeight(double requestedCapacityWeight){
        this.requestedCapacityWeight = requestedCapacityWeight;
    }

    public void setRequestedCapacityPeople(int requestedCapacityPeople){
        this.requestedCapacityPeople = requestedCapacityPeople;
    }

    public void setRequestedVolume(double requestedVolume){
        this.requestedVolume = requestedVolume;
    }

    public void setAccepted(User accepted, double startweight){
        this.accepted = accepted;
        setStartWeight(startweight);
    }

    public void removeAccepted(){
        this.accepted = null;
    }
}
