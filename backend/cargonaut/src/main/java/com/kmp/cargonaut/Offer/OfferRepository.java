package com.kmp.cargonaut.Offer;

import com.kmp.cargonaut.Location.*;
import com.kmp.cargonaut.Offer_Request.Status;
import com.kmp.cargonaut.User.User;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

@Repository
public interface OfferRepository extends JpaRepository<Offer, Long> {

   List<Offer> findAll();

    //find by ID
    
    Offer findOfferByID(long ID);

    //find by User
    List<Offer> findOfferByUser(User user);
    
    // Find by Locations
    List<Offer> findByStartLocation(Location startLocation);
    List<Offer> findByEndLocation(Location endLocation);
    List<Offer> findByLocationInbetween(Location locationInbetween);

    // find by Dates
    List<Offer> findByStartDate(LocalDate startDate);
    List<Offer> findByEndDate(LocalDate endDate);

    // find by Price

    List<Offer> findByPricePeople(double pricePeople);
    List<Offer> findByPricePeopleGreaterThanEqualOrderByPricePeople(double pricePeople);
    List<Offer> findByPricePeopleLessThanEqualOrderByPricePeople(double pricePeople);

    List<Offer> findByPriceCargoPerVolume(double priceCargoPerVolume);
    List<Offer> findByPriceCargoPerVolumeGreaterThanEqualOrderByPriceCargoPerVolume(double priceCargoPerVolume);
    List<Offer> findByPriceCargoPerVolumeLessThanEqualOrderByPriceCargoPerVolume(double priceCargoPerVolume);


    // find by Remaining stuff

    List<Offer> findByRemainingCapacityWeight(double remainingCapacityWeight);
    List<Offer> findByRemainingCapacityWeightGreaterThanEqualOrderByRemainingCapacityWeight(double remainingCapacityWeight);
    List<Offer> findByRemainingCapacityWeightLessThanEqualOrderByRemainingCapacityWeight(double remainingCapacityWeight);

    List<Offer> findByRemainingCapacityPeople(int remainingCapacityPeople);
    List<Offer> findByRemainingCapacityPeopleGreaterThanEqualOrderByRemainingCapacityPeople(int remainingCapacityPeople);
    List<Offer> findByRemainingCapacityPeopleLessThanEqualOrderByRemainingCapacityPeople(int remainingCapacityPeople);

    List<Offer> findByRemainingVolume(double remainingVolume);
    List<Offer> findByRemainingVolumeGreaterThanEqualOrderByRemainingVolume(double remainingVolume);
    List<Offer> findByRemainingVolumeLessThanEqualOrderByRemainingVolume(double remainingVolume);


    List<Offer> findOfferByCurrent(Status s);
    List<Offer> findOfferByNegotiable(boolean n);

    List<Offer>findOfferByTakerlistContaining(User user);

    /*mabey Ideas : 
        - find by price and negotible 

    */




}
