package com.kmp.cargonaut.Eval_Driver;

import com.kmp.cargonaut.Evaluation.*;
import com.kmp.cargonaut.User.*;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class EvalDriver extends Evaluation {

    public EvalDriver(int Stars, boolean OnTime, boolean KeptAgreement, boolean WouldDriveAgain, String Comments, User User){
        super(Stars, OnTime, KeptAgreement, WouldDriveAgain, Comments, User);
    }

    public EvalDriver(){}
}
