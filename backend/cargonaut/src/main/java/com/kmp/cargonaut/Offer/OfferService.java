package com.kmp.cargonaut.Offer;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.kmp.cargonaut.Location.Location;
import com.kmp.cargonaut.Location.LocationRepository;
import com.kmp.cargonaut.Offer_Request.Status;
import com.kmp.cargonaut.Request.RequestDTO;
import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Driver.EvalDriverDTO;
import com.kmp.cargonaut.Eval_Driver.EvalDriverRepository;
import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerDTO;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerRepository;
import com.kmp.cargonaut.User.User;
import com.kmp.cargonaut.User.UserOfferDTO;
import com.kmp.cargonaut.User.UserRepository;
import com.kmp.cargonaut.Vehicle.Vehicle;
import com.kmp.cargonaut.Vehicle.VehicleDTO;
import com.kmp.cargonaut.Vehicle.VehicleRepository;
import com.kmp.cargonaut.Experience.ExperienceRepository;
import com.kmp.cargonaut.Experience.OfferRequestCompletionListener;

@Service
public class OfferService {
    
    
    private final OfferRepository offerRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final EvalDriverRepository evalDriverRepository;
    private final EvalPassengerRepository evalPassengerRepository;
    private final VehicleRepository vehicleRepository;
    private final ExperienceRepository experienceRepository;
    private OfferRequestCompletionListener ORCListener;

    @Autowired
    public OfferService(OfferRepository offerRepository, UserRepository userRepository, LocationRepository locationRepository, EvalDriverRepository evalDriverRepository, EvalPassengerRepository evalPassengerRepository, VehicleRepository vehicleRepository, ExperienceRepository experienceRepository){
        this.offerRepository = offerRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.evalDriverRepository = evalDriverRepository;
        this.evalPassengerRepository = evalPassengerRepository; 
        this.vehicleRepository = vehicleRepository; 
        this.experienceRepository = experienceRepository;
        this.ORCListener = new OfferRequestCompletionListener(this.experienceRepository, userRepository);
    }

    public OfferDTO createOffer(Offer offer,String email, long startLocationId, long endLocationid, List<Long> locationInbetweenId, long vehicleId) throws BadRequestException{
            User user = userRepository.findUserByEmail(email);
            Location starLocation = locationRepository.findLocationByID(startLocationId);
            Location endLocation = locationRepository.findLocationByID(endLocationid);
            Vehicle vehicle = vehicleRepository.findVehicleByID(vehicleId);
            if(user == null){
                throw new BadRequestException("This User dosent exist");
            }
            if(starLocation == null){
                throw new BadRequestException("This Location(start) Dosent exist");
            }
            if(endLocation == null){
                throw new BadRequestException("This Location(end) Dosent exist");
            }
            if(vehicle == null){
                throw new BadRequestException("This Vehicle Dosent exist");
            }

            offer.setUser(user);
            offer.setStartLocation(starLocation);
            offer.setEndLocation(endLocation);
            offer.setAssignedVehicle(vehicle);
            offer.advanceCurrent();
            if(locationInbetweenId != null && !locationInbetweenId.isEmpty()){
                for(long l: locationInbetweenId){
                    offer.addLocationInbetween(locationRepository.findLocationByID(l));
                }
            }
            Offer savedOffer = offerRepository.save(offer);
            return createOfferDTO(savedOffer);


    }

    public OfferDTO updateOffer(OfferDTO offer,String email, long startLocationId, long endLocationid, List<Long> locationInbetweenId, long vehicleId) throws BadRequestException{
        User user = userRepository.findUserByEmail(email);
        Location startLocation = locationRepository.findLocationByID(startLocationId);
        Location endLocation = locationRepository.findLocationByID(endLocationid);
        Offer originalOffer = offerRepository.findOfferByID(offer.getID());
        if(user == null){
            throw new BadRequestException("This User dosent exist");
        }
        if(startLocation == null){
            throw new BadRequestException("This Location(start) Dosent exist");
        }
        if(endLocation == null){
            throw new BadRequestException("This Location(end) Dosent exist");
        }

        if(offer.getUser().getID() != user.getId()){
            throw new BadRequestException("Forbidden, User dosent own Offer");
        }



        List<Location> oldlist = new ArrayList<>();
        // save oldlist in new object
        for(Location l : originalOffer.getLocationInbetweenList()){
            oldlist.add(l);
        }
        //empty the saved list and 
        for(Location l : oldlist){
        originalOffer.removeLocationInbetweenByObject(l);
        }

        //delete removed Locations
        for(Location l : oldlist){
            if(originalOffer.getLocationInbetweenByObject(l) == null && !l.equals(originalOffer.getEndLocation()) && ! l.equals(originalOffer.getStartLocation())){
                locationRepository.delete(locationRepository.findLocationByID(l.getID()));
            }
        }


        if(locationInbetweenId != null && locationInbetweenId.size() > 0){
            addLocationInBetween(offer.getID(), locationInbetweenId);
        }
        if(originalOffer.getAssignedVehicle().getID() != vehicleId){
            originalOffer.setAssignedVehicle(vehicleRepository.findVehicleByID(vehicleId));
        }


        if(originalOffer.getNegotiable() != offer.getNegotiable()){
            changeNegotiable(offer.getID());
        }

        if(originalOffer.getPricePeople() != offer.getPricePeople()){
            setPricePeople(offer.getID(), offer.getPricePeople());
        }

        if(originalOffer.getPriceCargoPerVolume() != offer.getPriceCargoPerVolume()){
            setPriceCargo(offer.getID(), offer.getPriceCargoPerVolume());
        }

        if(!originalOffer.getRestrictions().equals(offer.getRestrictions())){
            setRestrictions(offer.getID(), offer.getRestrictions());
        }

        if(originalOffer.getRemainingCapacityWeight() != (offer.getRemainingCapacityWeight())){
            setRemainingCapacityWeight(offer.getID(), offer.getRemainingCapacityWeight());
        }

        if(originalOffer.getRemainingCapacityPeople() != (offer.getRemainingCapacityPeople())){
            setRemainingCapacityPeople(offer.getID(), offer.getRemainingCapacityPeople());
        }

        if(originalOffer.getRemainingVolume() != (offer.getRemainingVolume())){
            setRemainingVolume(offer.getID(), offer.getRemainingVolume());
        }

        if(!originalOffer.getStartDate().equals(offer.getStartDate())){
            originalOffer.setStartDate(offer.getStartDate());
        }

        if(!originalOffer.getEndDate().equals(offer.getEndDate())){
            originalOffer.setEndDate(offer.getEndDate());
        }
        
        if(originalOffer.getStartWeight() != offer.getStartweight()){
            setStartWeight(offer.getID(), offer.getStartweight());
        }

        if(!originalOffer.getStartLocation().equals(startLocation)){
            setStartLocation(offer.getID(), startLocationId);
        }

        if(!originalOffer.getEndLocation().equals(endLocation)){
            setEndLocation(offer.getID(), endLocationid);
        }


        updateOffer(originalOffer);

        return createOfferDTO(originalOffer);


}


    public void deleteOffer(Offer offer){
        ArrayList<Location> lsb= new ArrayList<>();
        ArrayList<EvalDriver> evalDriverList= new ArrayList<>();
        ArrayList<EvalPassenger> evalPassengerList= new ArrayList<>();
        for(Location l : offer.getLocationInbetweenList()){
            lsb.add(l);
        }
        for(EvalDriver ed : offer.getEvalDriverList()){
            evalDriverList.add(ed);
        }
        for(EvalPassenger ep : offer.getEvalPassengerList()){
            evalPassengerList.add(ep);
        }
        
        
        
        offerRepository.delete(offer);
        
        locationRepository.delete(offer.getStartLocation());
        locationRepository.delete(offer.getEndLocation());

        if(!lsb.isEmpty()){
            for(Location l : lsb){
                locationRepository.deleteById(l.getID());
            }
        }

        if(!evalDriverList.isEmpty()){
            for(EvalDriver ed : evalDriverList){
                evalDriverRepository.deleteById(ed.getID()); ;
            }
        }

        
        if(!evalPassengerList.isEmpty()){
            for(EvalPassenger ep : evalPassengerList){
                evalPassengerRepository.deleteById(ep.getID()); ;
            }
        }

    }

    public Offer updateOffer(Offer offer){
        return offerRepository.save(offer);
    }

    public List<OfferDTO> findALLDTO(){
        ArrayList<OfferDTO> oDTO = new ArrayList<>();
        for(Offer o : offerRepository.findAll()){
            hideLastName(o);
            oDTO.add(createOfferDTO(o));
        }
        return  oDTO ;
    }

    // FOR INTERNAL USE ONLY; NOT FOR COMUNICATION TO FRONTEND WITHOUT TURNING INTO DTO
    public List<Offer> findALL(){
        return offerRepository.findAll();
    }

    public List<Offer> findOfferByUser(long userId){
        return offerRepository.findOfferByUser(userRepository.findUserById(userId));
    }

    public Offer findOfferById(long id){
        return offerRepository.findOfferByID(id);
    }

    public Offer findOfferByIdPrivate(String email,long id) throws BadRequestException{
        Offer r = offerRepository.findOfferByID(id);
        if(r.getUser().getId() == userRepository.findUserByEmail(email).getId()){
            return offerRepository.findOfferByID(id);
        }
        throw new BadRequestException();
    }

    public OfferDTO findOfferDTOById(long id){
        Offer o = offerRepository.findOfferByID(id);
        hideLastName(o);
        return  createOfferDTO(o) ;
    }

    

    // find by Location

    // NOT USED; SEE CONTROLLER 

    public List<Offer> findByStartLocation(long startLocationId){
        return offerRepository.findByStartLocation(locationRepository.findLocationByID(startLocationId));
    }

    public List<Offer> findByEndLocation(long endLocationId){
        return offerRepository.findByEndLocation(locationRepository.findLocationByID(endLocationId));
    }

    public List<Offer> findByLocationInbetween(long locationInbetweenId){
        return offerRepository.findByLocationInbetween(locationRepository.findLocationByID(locationInbetweenId));
    }

    // find by Dates
    public List<Offer> findByStartDateExact(LocalDate startdate){
        return offerRepository.findByStartDate(startdate);
    }

    public List<Offer> findByStartDateGreaterEquals(LocalDate startdate){
        List<Offer> oList =  new ArrayList<>();
        for(Offer o : offerRepository.findAll()){
            if(o.getStartDate() != null && (o.getStartDate().equals(startdate) || o.getStartDate().isAfter(startdate))){
                oList.add(o);
            }
        }

        return oList;
    }

    public List<Offer> findByStartDateBetween(LocalDate start, LocalDate end){
        List<Offer> oList =  new ArrayList<>();
        for(Offer o : offerRepository.findAll()){
            if(o.getStartDate() != null && (o.getStartDate().equals(start) || o.getStartDate().equals(end) ||(o.getStartDate().isAfter(start) && o.getStartDate().isBefore(end)))){
                oList.add(o);
            }
        }

        return oList;
    }


    public List<Offer> findByEndDateExact(LocalDate enddate){
        return offerRepository.findByEndDate(enddate);
    }

    public List<Offer> findByEndDateGreaterEquals(LocalDate enddate){
        List<Offer> oList =  new ArrayList<>();
        for(Offer o : offerRepository.findAll()){
            if(o.getEndDate() != null && (o.getEndDate().equals(enddate) || o.getEndDate().isAfter(enddate))){
                oList.add(o);
            }
        }

        return oList;
    }

    public List<Offer> findByEndDateBetween(LocalDate start, LocalDate end){
        List<Offer> oList =  new ArrayList<>();
        for(Offer o : offerRepository.findAll()){
            if(o.getEndDate() != null && (o.getEndDate().equals(start) || o.getEndDate().equals(end) ||(o.getEndDate().isAfter(start) && o.getEndDate().isBefore(end)))){
                oList.add(o);
            }
        }

        return oList;
    }


    // find by Price

    public List<Offer> findByPricePeople(double pricePeople){
        return offerRepository.findByPricePeople(pricePeople);
    }

    public List<Offer> findByPricePeopleGreaterThanEqualOrderByPricePeople(double pricePeople){
        return offerRepository.findByPricePeopleGreaterThanEqualOrderByPricePeople(pricePeople);
    }
    

    public List<Offer> findByPricePeopleLessThanEqualOrderByPricePeople(double pricePeople){
        return offerRepository.findByPricePeopleLessThanEqualOrderByPricePeople(pricePeople);
    }

    public List<Offer> findByPriceCargoPerVolume(double priceCargoPerVolume){
        return offerRepository.findByPriceCargoPerVolume(priceCargoPerVolume);
    }
    
    public List<Offer> findByPriceCargoPerVolumeLessThanEqualOrderByPriceCargoPerVolume(double priceCargoPerVolume){
        return offerRepository.findByPriceCargoPerVolumeLessThanEqualOrderByPriceCargoPerVolume(priceCargoPerVolume);
    }


    // find by remaining stuff

    public List<Offer> findByRemainingCapacityWeight(double remainingCapacityWeight){
        return offerRepository.findByRemainingCapacityWeight(remainingCapacityWeight);
    }

    public List<Offer> findByRemainingCapacityWeightGreaterThanEqualOrderByremainingCapacityWeight(double remainingCapacityWeight){
        return offerRepository.findByRemainingCapacityWeightGreaterThanEqualOrderByRemainingCapacityWeight(remainingCapacityWeight);
    }

    public List<Offer> findByRemainingCapacityWeightLessThanEqualOrderByremainingCapacityWeight(double remainingCapacityWeight){
        return offerRepository.findByRemainingCapacityWeightLessThanEqualOrderByRemainingCapacityWeight(remainingCapacityWeight);
    }

    public List<Offer> findByRemainingCapacityPeople(int remainingCapacityPeople){
        return offerRepository.findByRemainingCapacityPeople(remainingCapacityPeople);
    }

    public List<Offer> findByRemainingCapacityPeopleGreaterThanEqualOrderByremainingCapacityPeople(int remainingCapacityPeople){
        return offerRepository.findByRemainingCapacityPeopleGreaterThanEqualOrderByRemainingCapacityPeople(remainingCapacityPeople);
    }

    public List<Offer> findByRemainingCapacityPeopleLessThanEqualOrderByremainingCapacityPeople(int remainingCapacityPeople){
        return offerRepository.findByRemainingCapacityPeopleLessThanEqualOrderByRemainingCapacityPeople(remainingCapacityPeople);
    }

    public List<Offer> findByRemainingVolume(double remainingVolume){
        return offerRepository.findByRemainingVolume(remainingVolume);
    }

    public List<Offer> findByRemainingVolumeGreaterThanEqualOrderByremainingVolume(double remainingVolume){
        return offerRepository.findByRemainingVolumeGreaterThanEqualOrderByRemainingVolume(remainingVolume);
    }

    public List<Offer> findByRemainingVolumeLessThanEqualOrderByremainingVolume(double remainingVolume){
        return offerRepository.findByRemainingVolumeLessThanEqualOrderByRemainingVolume(remainingVolume);
    }


    public List<Offer> findOfferByCurrent(Status s){
        return offerRepository.findOfferByCurrent(s);
    }

    public Offer advanceStatus(long offerid){
        Offer o = offerRepository.findOfferByID(offerid);
        o.advanceCurrent();
        updateOffer(o);
        if(o.getCurrent() == Status.completed){
            ORCListener.handleCompletion(o);
        }
        return o;
    }

    public Offer changeNegotiable(long offerid){
        Offer r = offerRepository.findOfferByID(offerid);
        if(r.getNegotiable()){
            r.setNegotiable(false);
        }else{
            r.setNegotiable(true);
        }
        updateOffer(r);
        return r;
    }

    public List<Offer> findOfferByNegotiable(boolean n){
        return offerRepository.findOfferByNegotiable(n);
    }


    public Offer addtaker(long offerID, long userid){
        Offer o = offerRepository.findOfferByID(offerID);
        o.addTakerList(userRepository.findUserById(userid));
        updateOffer(o);
        return o;
    }

    public Offer removetaker(long offerID, long userid){
        Offer o = offerRepository.findOfferByID(offerID);
        o.removeTakerListByObject(userRepository.findUserById(userid));
        updateOffer(o);
        return o;
    }


    public List<EvalPassenger> getAllEvalPassanger(long offerid){
        return  offerRepository.findOfferByID(offerid).getEvalPassengerList();
    }
    
    public List<EvalDriver> getAllEvalDriver(long offerid){
        return  offerRepository.findOfferByID(offerid).getEvalDriverList();
    }


    public Offer setPricePeople(long offerid , double price){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setPricePeople(price);
        updateOffer(o);
        return o;
    }

    
    public Offer setPriceCargo(long offerid , double price){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setPriceCargoPerVolume(price);
        updateOffer(o);
        return o;
    }

    public Offer changeVehicle(long offerid, long vehicleid,int remainingCapacityPeople,int remainingCapacityWeight,int remainingVolume){
        Offer o = offerRepository.findOfferByID(offerid);
        Vehicle v = vehicleRepository.findVehicleByID(vehicleid);
        o.changeVehicle(v,remainingCapacityWeight,remainingCapacityPeople,remainingVolume);
        updateOffer(o);
        return o;
    }

    public Offer addLocationInBetween(long offerid, List<Long> lsb){
        Offer o = offerRepository.findOfferByID(offerid);
        for (Long l : lsb) {
            o.addLocationInbetween(locationRepository.findLocationByID(l));
        }
        updateOffer(o);
        return o;
    }

    
    public Offer removeLocationInBetween(long offerid, List<Long> lsb){
        Offer o = offerRepository.findOfferByID(offerid);
        for (Long l : lsb) {
            o.removeLocationInbetweenByObject(locationRepository.findLocationByID(l));
        }
        updateOffer(o);
        return o;
    }

    public Offer setStartLocation(long offerid,long startLocation){
        Offer o = offerRepository.findOfferByID(offerid);
        Location l = locationRepository.findLocationByID(o.getStartLocation().getID());
        o.setStartLocation(locationRepository.findLocationByID(startLocation));
        updateOffer(o);
        if(l != null && !o.containsLocation(l)){
            locationRepository.delete(l);
        }
        return o;
    }

    public Offer setEndLocation(long offerid,long startLocation){
        Offer o = offerRepository.findOfferByID(offerid);
        Location l = locationRepository.findLocationByID(o.getEndLocation().getID());
        o.setEndLocation(locationRepository.findLocationByID(startLocation));
        updateOffer(o);
        if(l != null && !o.containsLocation(l)){
            locationRepository.delete(l);
        }
        return o;
    }

    public Offer setRemainingCapacityPeople(long offerid,int people){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setRemainingCapacityPeople(people);
        updateOffer(o);
        return o;
    }

    public Offer setRemainingCapacityWeight(long offerid,double weight){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setRemainingCapacityWeight(weight);
        updateOffer(o);
        return o;
    }

    public Offer setRemainingVolume(long offerid,double volume){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setRemainingVolume(volume);
        updateOffer(o);
        return o;
    }

    public Offer setStartWeight(long offerid, double startweight){
        Offer o = offerRepository.findOfferByID(offerid);
        o.setStartWeight(startweight);
        updateOffer(o);
        return o;
    }

    public Offer setRestrictions(long offerid, String Restrictions){
        Offer r = offerRepository.findOfferByID(offerid);
        r.setRestrictions(Restrictions);
        updateOffer(r);
        return r;
    }



    public List<OfferDTO> getOwnedAllOfferFinished(String email){
        User user = userRepository.findUserByEmail(email);
        List<Offer> oList = offerRepository.findOfferByUser(user);
        List<OfferDTO> output = new ArrayList<>();
        boolean hasEvaled = false;
        if(oList == null || oList.size() == 0){
            return null;
        }

        for(Offer o :oList){
            hasEvaled = false;
            if(o.getCurrent() == Status.completed ){

                if( o.getEvalDriverList() != null && o.getEvalDriverList().size() == o.getTakerList().size()){
                    hasEvaled = true;
                }
                if(!hasEvaled){
                    output.add(createOfferDTO(o));
                }
            }
        }

        return output;
    }


    public List<OfferDTO> getTakenAllOfferFinished(String email){
        User user = userRepository.findUserByEmail(email);
        List<Offer> oList = offerRepository.findOfferByTakerlistContaining(user);
        List<OfferDTO> output = new ArrayList<>();
        boolean hasEvaled = false;
        if(oList == null || oList.size() == 0){
            return null;
        }

        for(Offer o :oList){
            hasEvaled = false;
            if(o.getCurrent() == Status.completed && o.getUser().getId() != user.getId()){
                if( o.getEvalPassengerList() != null && o.getEvalPassengerList().size() == o.getTakerList().size()){
                            hasEvaled = true;
                                    
                }
                if(!hasEvaled){
                    output.add(createOfferDTO(o));
                }
            }
        }

        return output;
    }
    
    public List<OfferDTO> getAllTaken(String email){
        User user = userRepository.findUserByEmail(email);
        List<Offer> oList = offerRepository.findOfferByTakerlistContaining(user);
        List<OfferDTO> output = new ArrayList<>();
        for(Offer o :oList){
            output.add(createOfferDTO(o));
        }
        return output;
    }







    public OfferDTO createOfferDTO(Offer offer) {
        if(offer == null){
            return null;
        }
        return new OfferDTO(
            offer.getID(),
            createUserDTO(offer.getUser()),
            offer.getNegotiable(),
            offer.getPricePeople(),
            offer.getPriceCargoPerVolume(),
            offer.getRestrictions(),
            offer.getDistance(),
            offer.getRemainingCapacityWeight(),
            offer.getRemainingCapacityPeople(),
            offer.getRemainingVolume(),
            createVehicleDTO(offer.getAssignedVehicle()),
            createUserDTOList(offer.getTakerList()),
            offer.getStartLocation(),
            offer.getEndLocation(),
            offer.getLocationInbetweenList(),
            offer.getStartDate(),
            offer.getEndDate(),
            offer.getCurrent(),
            offer.getStartWeight()
        );
    }

    public void hideLastName(Offer o) {
        User publicUser = o.getUser();
        String userLastNamePublic = publicUser.getLastName() != null && !publicUser.getLastName().isEmpty()
                ? publicUser.getLastName().charAt(0) + "."
                : "";
        publicUser.setLastName(userLastNamePublic);
        o.setUser(publicUser);
    }


    private VehicleDTO createVehicleDTO(Vehicle vehicle) {
        return new VehicleDTO(
                vehicle.getID(),
                vehicle.getBrand(),
                vehicle.getModel(),
                vehicle.getVehicleWeight(),
                vehicle.getArea(),
                vehicle.getMaxCargoWeight(),
                vehicle.getCooling(),
                vehicle.getMaxNumberOfPeople(),
                vehicle.getOther()
        );
    }

    private List<UserOfferDTO> createUserDTOList(List<User> takerlist){
        ArrayList<UserOfferDTO> userlist = new ArrayList<>();
        if(takerlist == null || takerlist.isEmpty()){
            return userlist;
        }
        for(User u : takerlist){
            userlist.add( new UserOfferDTO(
                u.getId(),
                u.getEmail(),
                u.getFirstName(),
                u.getLastName()
                ));
        }
        return userlist;
        
    }

    private UserOfferDTO createUserDTO(User user){
        if(user == null){
            return null;
        }
           return new UserOfferDTO(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName()
                );
        
    }


    public EvalPassengerDTO createEvalPassengerDTO(EvalPassenger evalpassenger){
        if(evalpassenger == null){
            return null;
        }
            return new EvalPassengerDTO(
            evalpassenger.getID(),
            evalpassenger.getStars(),
            evalpassenger.getOnTime(),
            evalpassenger.getKeptAgreement(),
            evalpassenger.getWouldDriveAgain(),
            evalpassenger.getComments(),
            evalpassenger.getCargoDestroyed(),
            evalpassenger.getFrom().getId(),
            evalpassenger.getTo().getId()
            );
    }

    public EvalDriverDTO createEvalDriverDTO(EvalDriver evaldriver){
        if(evaldriver == null){
            return null;
        }
            return new EvalDriverDTO(
                evaldriver.getID(),
                evaldriver.getStars(),
                evaldriver.getOnTime(),
                evaldriver.getKeptAgreement(),
                evaldriver.getWouldDriveAgain(),
                evaldriver.getComments(),
                evaldriver.getFrom().getId(),
                evaldriver.getTo().getId()
            );

    }


    public User findUserByEmail(String email){
        return userRepository.findUserByEmail(email);
    }

    public User getUserByID(long to_user_id){
        return userRepository.findUserById(to_user_id);
    }

}
