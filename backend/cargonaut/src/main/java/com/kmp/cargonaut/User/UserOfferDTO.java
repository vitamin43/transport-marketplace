package com.kmp.cargonaut.User;

public record UserOfferDTO (
    long ID,
    String email,
    String firstName,
    String lastName
)
{

    public long getID(){
        return ID;
    }
}
