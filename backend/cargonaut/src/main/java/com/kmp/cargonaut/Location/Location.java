package com.kmp.cargonaut.Location;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
public class Location {

    
    /*NOTES:
        -maybe change this later as currently there is the possibility of saving the same location multiple times
    */
    @Id
    @GeneratedValue(strategy=GenerationType.IDENTITY)
    private long ID;

    private String country;
    private String staate;
    private String adress;
    private String plz;

    public Location(String country, String staate, String adress, String plz){
        this.country = country;
        this.staate = staate;
        this.adress = adress;
        this.plz = plz;
    }

    public Location(){}

    // Standard Getter/Setter 

    public long getID(){
        return ID;
    }
    
    public String getCountry(){
        return country;
    }

    public String getStaate(){
        return staate;
    }

    public String getAdress(){
        return adress;
    }

    public String getPLZ(){
        return plz;
    }

    public void setCountry(String country){
        this.country = country;
    }

    public void setStaate(String staate){
        this.staate = staate;
    }

    public void setAdress(String adress){
        this.adress = adress;
    }
    
    public void setPLZ(String plz){
        this.plz = plz;
    }


    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (obj instanceof Location) {
            if(ID ==  ((Location) obj).getID() && plz.equals(((Location) obj).getPLZ()) && adress.equals(((Location) obj).getAdress()) && staate.equals(((Location) obj).getStaate()) && country.equals(((Location) obj).getCountry())){
                return true;
            }
        }
        return false;
    }
}
