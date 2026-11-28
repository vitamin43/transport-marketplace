package com.kmp.cargonaut.Eval_Passenger;

import com.kmp.cargonaut.Evaluation.*;
import com.kmp.cargonaut.User.*;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EvalPassenger extends Evaluation {

    private boolean cargoDestroyed;

    public EvalPassenger(int stars, boolean onTime, boolean keptAgreement, boolean wouldDriveAgain, String comments, User User, boolean CargoDestroyed){
        super(stars, onTime, keptAgreement, wouldDriveAgain, comments, User);
        this.cargoDestroyed = CargoDestroyed;
    }

    public EvalPassenger(){}

    public boolean getCargoDestroyed(){
        return cargoDestroyed;
    }

    public void setCargoDestroyed(boolean CargoDestroyed){
        this.cargoDestroyed = CargoDestroyed;
    }

}