package com.kmp.cargonaut.Experience;

import com.kmp.cargonaut.User.User;

import jakarta.persistence.*;
@Entity
public class Experience {
    /*NOTES:

    */


    @Id
    @GeneratedValue(strategy=GenerationType.AUTO)
    private long ID;

    @OneToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private int numberOfPassengers;
    private double totalWeight;// how much the User transportet in total in Kg
    private double distance; // how much the User Traveled in Km
    private String languages;
    private Boolean smoker;
    private String other; // add comments from Evaluation in here?

    public Experience(User user){
        numberOfPassengers = 0;
        totalWeight = 0;
        distance = 0;
        other = "";
        smoker = false;
        languages = "";
        this.ID = user.getId();
        this.user = user;
    }

    public Experience() {

    }

    // Standard Getter/Setter

    public String getLanguages() {
        return languages;
    }

    public void setLanguages(String languages) {
        this.languages = languages;
    }

    public Boolean getSmoker() {
        return smoker;
    }

    public void setSmoker(Boolean smoker) {
        this.smoker = smoker;
    }

    public long getID(){
        return ID;
    }

    public int getNumberOfPassengers(){
        return numberOfPassengers;
    }

    public double getTotalWeight(){
        return totalWeight;
    }

    public double getDistance(){
        return distance;
    }

    public String getOther(){
        return other;
    }

    public User getUser(){
        return user;
    }

    public void setNumberOfPassengers(int NumberOfPassengers){
        this.numberOfPassengers = NumberOfPassengers;
    }

    public void setTotalWeight(double TotalWeight){
        this.totalWeight = TotalWeight;
    }

    public void setDistance(double Distance){
        this.distance = Distance;
    }

    public void setOther(String Other){
        this.other = Other;
    }

    // custom Methods

    public void addToNumberOfPassengers(int NumberOfPassengers){
        this.numberOfPassengers += NumberOfPassengers;
    }

    public void addToTotalWeight(double TotalWeight){
        this.totalWeight += TotalWeight;
    }

    public void addToDistance(double Distance){
        this.distance += Distance;
    }

    public void addToOther(String Other){
        this.other += "\n" + Other;
    }


    public void setUser(User user) {
    }
}
