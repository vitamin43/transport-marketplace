package com.kmp.cargonaut.Request;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.kmp.cargonaut.Location.Location;
import com.kmp.cargonaut.User.User;

import com.kmp.cargonaut.Offer_Request.*;

@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {
        //FindALL

    List<Request> findAll();

    //find by ID
    
    Request findRequestByID(long ID);

    //find by User
    List<Request> findRequestByUser(User user);
    List<Request> findRequestByAccepted(User accepted);
    
    // Find by Locations
    List<Request> findByStartLocation(Location startLocation);
    List<Request> findByEndLocation(Location endLocation);
    List<Request> findByLocationInbetween(Location locationInbetween);

    // find by Dates
    List<Request> findByStartDate(LocalDate startDate);
    List<Request> findByEndDate(LocalDate endDate);


    // find by Price

    List<Request> findByPricePeople(double pricePeople);
    List<Request> findByPricePeopleGreaterThanEqualOrderByPricePeople(double pricePeople);
    List<Request> findByPricePeopleLessThanEqualOrderByPricePeople(double pricePeople);

    List<Request> findByPriceCargoPerVolume(double priceCargoPerVolume);
    List<Request> findByPriceCargoPerVolumeGreaterThanEqualOrderByPriceCargoPerVolume(double priceCargoPerVolume);


    // find by requested stuff

    List<Request> findByRequestedCapacityWeight(double requestedCapacityWeight);
    List<Request> findByRequestedCapacityWeightGreaterThanEqualOrderByRequestedCapacityWeight(double requestedCapacityWeight);
    List<Request> findByRequestedCapacityWeightLessThanEqualOrderByRequestedCapacityWeight(double requestedCapacityWeight);

    List<Request> findByRequestedCapacityPeople(int requestedCapacityPeople);
    List<Request> findByRequestedCapacityPeopleGreaterThanEqualOrderByRequestedCapacityPeople(int requestedCapacityPeople);
    List<Request> findByRequestedCapacityPeopleLessThanEqualOrderByRequestedCapacityPeople(int requestedCapacityPeople);

    List<Request> findByRequestedVolume(double requestedVolume);
    List<Request> findByRequestedVolumeGreaterThanEqualOrderByRequestedVolume(double requestedVolume);
    List<Request> findByRequestedVolumeLessThanEqualOrderByRequestedVolume(double requestedVolume);

    
    List<Request> findRequestByCurrent(Status s);
    List<Request> findRequestByNegotiable(boolean n);

    


    /*mabey Ideas : 
        - find by price and negotible 
        
    */

}
