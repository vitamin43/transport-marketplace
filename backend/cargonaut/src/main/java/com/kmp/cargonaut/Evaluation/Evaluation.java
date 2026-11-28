package com.kmp.cargonaut.Evaluation;

import com.kmp.cargonaut.Offer_Request.*;
import com.kmp.cargonaut.User.*;

import jakarta.persistence.*;

@MappedSuperclass
public abstract class Evaluation {
    
    /*NOTES:

    */

    @Id
    @GeneratedValue(strategy= GenerationType.AUTO)
    private long ID;

    private int stars;
    private boolean onTime;
    private boolean keptAgreement;
    private boolean wouldDriveAgain;
    private String comments;


    @ManyToOne
    @JoinColumn(name = "user_id_from")
    private User from;

    @ManyToOne
    @JoinColumn(name = "user_id_to")
    private User to;

    //private Offer_Request OfferRequest;

    public Evaluation(int stars, boolean onTime, boolean keptAgreement, boolean wouldDriveAgain, String comments, User user){
        this.stars = stars;
        this.onTime = onTime;
        this.keptAgreement = keptAgreement;
        this.wouldDriveAgain = wouldDriveAgain;
        this.comments = comments;
        this.from = user;
        //this.OfferRequest = OfferRequest;
    }
    public Evaluation(){}

    // Standard Getter/Setter

    public long getID(){
        return ID;
    }

    public int getStars(){
        return stars;
    }

    public boolean getOnTime(){
        return onTime;
    }

    public boolean getKeptAgreement(){
        return keptAgreement;
    }

    public boolean getWouldDriveAgain(){
        return wouldDriveAgain;
    }

    public String getComments(){
        return comments;
    }

    public User getFrom(){
        return from;
    }
    public User getTo(){
        return to;
    }

    /*public Offer_Request getOfferRequest(){
        return OfferRequest;
    }*/


    public void setStars(int stars){
        this.stars = stars;
    }

    public void setOnTime(boolean onTime){
        this.onTime = onTime;
    }

    public void setKeptAgreement(boolean keptAgreement){
        this.keptAgreement = keptAgreement;
    }

    public void setWouldDriveAgain(boolean wouldDriveAgain){
        this.wouldDriveAgain = wouldDriveAgain;
    }

    public void setComments(String comments){
        this.comments = comments;
    }

    public void setFrom(User User){
        this.from = User;
    }
    public void setTo(User User){
        this.to = User;
    }

    /*public void setOfferRequest(Offer_Request OfferRequest){
        this.OfferRequest = OfferRequest;
    }*/
}
