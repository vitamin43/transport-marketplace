package com.kmp.cargonaut.Request;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.kmp.cargonaut.Offer.Offer;
import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Driver.EvalDriverDTO;
import com.kmp.cargonaut.Eval_Driver.EvalDriverRepository;
import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerDTO;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerRepository;
import com.kmp.cargonaut.Location.Location;
import com.kmp.cargonaut.Location.LocationRepository;
import com.kmp.cargonaut.Location.LocationService;
import com.kmp.cargonaut.Offer_Request.Status;
import com.kmp.cargonaut.User.User;
import com.kmp.cargonaut.User.UserOfferDTO;
import com.kmp.cargonaut.User.UserRepository;
import com.kmp.cargonaut.Experience.ExperienceRepository;
import com.kmp.cargonaut.Experience.OfferRequestCompletionListener;


@Service
public class RequestService {
    
    private final RequestRepository requestRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final EvalDriverRepository evalDriverRepository;
    private final EvalPassengerRepository evalPassengerRepository;
    private final ExperienceRepository experienceRepository;
    private OfferRequestCompletionListener ORCListener;

    @Autowired
    public RequestService(RequestRepository requestRepository, UserRepository userRepository, LocationRepository locationRepository, EvalDriverRepository evalDriverRepository, EvalPassengerRepository evalPassengerRepository,LocationService locationService,ExperienceRepository experienceRepository){
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.evalDriverRepository = evalDriverRepository;
        this.evalPassengerRepository = evalPassengerRepository;  
        this.experienceRepository = experienceRepository;
        this.ORCListener = new OfferRequestCompletionListener(this.experienceRepository, userRepository);
    }

    public RequestDTO createRequest(Request request,String email, long startLocationId, long endLocationid, List<Long> locationInbetweenId) throws BadRequestException{
            User user = userRepository.findUserByEmail(email);
            Location starLocation = locationRepository.findLocationByID(startLocationId);
            Location endLocation = locationRepository.findLocationByID(endLocationid);
            if(user == null){
                throw new BadRequestException("This User dosent exist");
            }
            if(starLocation == null){
                throw new BadRequestException("This Location(start) Dosent exist");
            }
            if(endLocation == null){
                throw new BadRequestException("This Location(end) Dosent exist");
            }
            request.setUser(user);
            request.setStartLocation(starLocation);
            request.setEndLocation(endLocation);
            request.advanceCurrent();
            if(locationInbetweenId != null && !locationInbetweenId.isEmpty()){
                for(long l: locationInbetweenId){
                    request.addLocationInbetween(locationRepository.findLocationByID(l));
                }
            }
            Request savedRequest = requestRepository.save(request);

            return createRequestDTO(savedRequest);


    }

    public RequestDTO updateRequest(RequestDTO request,String email, long startLocationId, long endLocationid, List<Long> locationInbetweenId) throws BadRequestException{
        User user = userRepository.findUserByEmail(email);
        Location startLocation = locationRepository.findLocationByID(startLocationId);
        Location endLocation = locationRepository.findLocationByID(endLocationid);
        System.out.println("Request id is:"+request.getID());
        Request originalRequest = requestRepository.findRequestByID(request.getID());
        if(user == null){
            throw new BadRequestException("This User dosent exist");
        }
        if(startLocation == null){
            throw new BadRequestException("This Location(start) Dosent exist");
        }
        if(endLocation == null){
            throw new BadRequestException("This Location(end) Dosent exist");
        }

        if(request.getUser().getID() != user.getId()){
            throw new BadRequestException("Forbidden, User dosent own Request");
        }



        List<Location> oldlist = new ArrayList<>();
        // save oldlist in new object
        for(Location l : originalRequest.getLocationInbetweenList()){
            oldlist.add(l);
        }
        //empty the saved list and 
        for(Location l : oldlist){
        originalRequest.removeLocationInbetweenByObject(l);
        }

        //delete removed Locations
        for(Location l : oldlist){
            if(originalRequest.getLocationInbetweenByObject(l) == null && !l.equals(originalRequest.getEndLocation()) && ! l.equals(originalRequest.getStartLocation())){
                locationRepository.delete(locationRepository.findLocationByID(l.getID()));
            }
        }

        if(locationInbetweenId != null && locationInbetweenId.size() > 0){
            addLocationInBetween(request.getID(), locationInbetweenId);
        }

        if(originalRequest.getNegotiable() != request.getNegotiable()){
            changeNegotiable(request.getID());
        }

        if(originalRequest.getPricePeople() != request.getPricePeople()){
            setPricePeople(request.getID(), request.getPricePeople());
        }

        if(originalRequest.getPriceCargoPerVolume() != request.getPriceCargoPerVolume()){
            setPriceCargo(request.getID(), request.getPriceCargoPerVolume());
        }

        if(!originalRequest.getRestrictions().equals(request.getRestrictions())){
            setRestrictions(request.getID(), request.getRestrictions());
        }

        if(originalRequest.getRequestedCapacityWeight() != (request.getRequestedCapacityWeight())){
            setRequestedCapacityWeight(request.getID(), request.getRequestedCapacityWeight());
        }

        if(originalRequest.getRequestedCapacityPeople() != (request.getRequestedCapacityPeople())){
            setRequestedCapacityPeople(request.getID(), request.getRequestedCapacityPeople());
        }

        if(originalRequest.getRequestedVolume() != (request.getRequestedVolume())){
            setRequestedVolume(request.getID(), request.getRequestedVolume());
        }

        if(!originalRequest.getStartDate().equals(request.getStartDate())){
            originalRequest.setStartDate(request.getStartDate());
        }

        if(!originalRequest.getEndDate().equals(request.getEndDate())){
            originalRequest.setEndDate(request.getEndDate());
        }

        if(originalRequest.getStartWeight() != request.getStartweight()){
            setStartWeight(request.getID(), request.getStartweight());
        }

        if(!originalRequest.getStartLocation().equals(startLocation)){
            setStartLocation(request.getID(), startLocationId);
        }

        if(!originalRequest.getEndLocation().equals(endLocation)){
            setEndLocation(request.getID(), endLocationid);
        }


        updateRequest(originalRequest);

        return createRequestDTO(originalRequest);


}

    public void deleteRequest(Request request){
        ArrayList<Location> lsb= new ArrayList<>();
        ArrayList<EvalDriver> evalDriverList= new ArrayList<>();
        ArrayList<EvalPassenger> evalPassengerList= new ArrayList<>();
        for(Location l : request.getLocationInbetweenList()){
            lsb.add(l);
        }
        for(EvalDriver ed : request.getEvalDriverList()){
            evalDriverList.add(ed);
        }
        for(EvalPassenger ep : request.getEvalPassengerList()){
            evalPassengerList.add(ep);
        }
        
        
        requestRepository.deleteById(request.getID());

        locationRepository.delete(request.getStartLocation());
        locationRepository.delete(request.getEndLocation());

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




    

    public Request updateRequest(Request request){
        return requestRepository.save(request);
    }

    public List<Request> findALL(){
        return requestRepository.findAll();
    }

    public List<Request> findRequestByUser(long userId){
        return requestRepository.findRequestByUser(userRepository.findUserById(userId));
    }

    public Request findRequestById(long id){
        return requestRepository.findRequestByID(id);
    }

    public Request findRequestByIdPrivate(String email,long id) throws BadRequestException{
        Request r = requestRepository.findRequestByID(id);
        if(r.getUser().getId() == userRepository.findUserByEmail(email).getId()){
            return requestRepository.findRequestByID(id);
        }
        throw new BadRequestException();
    }

    // find by Location

    // NOT USED; SEE CONTROLLER 


    public List<Request> findByStartLocation(long startLocationId){
        return requestRepository.findByStartLocation(locationRepository.findLocationByID(startLocationId));
    }

    public List<Request> findByEndLocation(long endLocationId){
        return requestRepository.findByEndLocation(locationRepository.findLocationByID(endLocationId));
    }

    public List<Request> findByLocationInbetween(long locationInbetweenId){
        return requestRepository.findByLocationInbetween(locationRepository.findLocationByID(locationInbetweenId));
    }






    // find by Dates
    public List<Request> findByStartDateExact(LocalDate startdate){
        return requestRepository.findByStartDate(startdate);
    }

    public List<Request> findByStartDateGreaterEquals(LocalDate startdate){
        List<Request> rList =  new ArrayList<>();
        for(Request r : requestRepository.findAll()){
            if(r.getStartDate() != null && (r.getStartDate().equals(startdate) || r.getStartDate().isAfter(startdate))){
                rList.add(r);
            }
        }

        return rList;
    }

    public List<Request> findByStartDateBetween(LocalDate start, LocalDate end){
        List<Request> rList =  new ArrayList<>();
        for(Request r : requestRepository.findAll()){
            if(r.getStartDate() != null && (r.getStartDate().equals(start) || r.getStartDate().equals(end) ||(r.getStartDate().isAfter(start) && r.getStartDate().isBefore(end)))){
                rList.add(r);
            }
        }

        return rList;
    }

    public List<Request> findByEndDateExact(LocalDate enddate){
        return requestRepository.findByEndDate(enddate);
    }

    public List<Request> findByEndDateGreaterEquals(LocalDate enddate){
        List<Request> rList =  new ArrayList<>();
        for(Request r : requestRepository.findAll()){
            if(r.getEndDate() != null && (r.getEndDate().equals(enddate) || r.getEndDate().isAfter(enddate))){
                rList.add(r);
            }
        }

        return rList;
    }

    public List<Request> findByEndDateBetween(LocalDate start, LocalDate end){
        List<Request> rList =  new ArrayList<>();
        for(Request r : requestRepository.findAll()){
            if(r.getEndDate() != null && (r.getEndDate().equals(start) || r.getEndDate().equals(end) ||(r.getEndDate().isAfter(start) && r.getEndDate().isBefore(end)))){
                rList.add(r);
            }
        }

        return rList;
    }


    // find by Price

    public List<Request> findByPricePeople(double pricePeople){
        return requestRepository.findByPricePeople(pricePeople);
    }

    public List<Request> findByPricePeopleGreaterThanEqualOrderByPricePeople(double pricePeople){
        return requestRepository.findByPricePeopleGreaterThanEqualOrderByPricePeople(pricePeople);
    }
    

    public List<Request> findByPricePeopleLessThanEqualOrderByPricePeople(double pricePeople){
        return requestRepository.findByPricePeopleLessThanEqualOrderByPricePeople(pricePeople);
    }

    public List<Request> findByPriceCargoPerVolume(double priceCargoPerVolume){
        return requestRepository.findByPriceCargoPerVolume(priceCargoPerVolume);
    }
    
    public List<Request> findByPriceCargoPerVolumeGreaterThanEqualOrderByPriceCargoPerVolume(double priceCargoPerVolume){
        return requestRepository.findByPriceCargoPerVolumeGreaterThanEqualOrderByPriceCargoPerVolume(priceCargoPerVolume);
    }


    // find by requested stuff

    public List<Request> findByRequestedCapacityWeight(double requestedCapacityWeight){
        return requestRepository.findByRequestedCapacityWeight(requestedCapacityWeight);
    }

    public List<Request> findByRequestedCapacityWeightGreaterThanEqualOrderByRequestedCapacityWeight(double requestedCapacityWeight){
        return requestRepository.findByRequestedCapacityWeightGreaterThanEqualOrderByRequestedCapacityWeight(requestedCapacityWeight);
    }

    public List<Request> findByRequestedCapacityWeightLessThanEqualOrderByRequestedCapacityWeight(double requestedCapacityWeight){
        return requestRepository.findByRequestedCapacityWeightLessThanEqualOrderByRequestedCapacityWeight(requestedCapacityWeight);
    }

    public List<Request> findByRequestedCapacityPeople(int requestedCapacityPeople){
        return requestRepository.findByRequestedCapacityPeople(requestedCapacityPeople);
    }

    public List<Request> findByRequestedCapacityPeopleGreaterThanEqualOrderByRequestedCapacityPeople(int requestedCapacityPeople){
        return requestRepository.findByRequestedCapacityPeopleGreaterThanEqualOrderByRequestedCapacityPeople(requestedCapacityPeople);
    }

    public List<Request> findByRequestedCapacityPeopleLessThanEqualOrderByRequestedCapacityPeople(int requestedCapacityPeople){
        return requestRepository.findByRequestedCapacityPeopleLessThanEqualOrderByRequestedCapacityPeople(requestedCapacityPeople);
    }

    public List<Request> findByRequestedVolume(double requestedVolume){
        return requestRepository.findByRequestedVolume(requestedVolume);
    }

    public List<Request> findByRequestedVolumeGreaterThanEqualOrderByRequestedVolume(double requestedVolume){
        return requestRepository.findByRequestedVolumeGreaterThanEqualOrderByRequestedVolume(requestedVolume);
    }

    public List<Request> findByRequestedVolumeLessThanEqualOrderByRequestedVolume(double requestedVolume){
        return requestRepository.findByRequestedVolumeLessThanEqualOrderByRequestedVolume(requestedVolume);
    }

    public List<Request> findRequestByCurrent(Status s){
        return requestRepository.findRequestByCurrent(s);
    }

    public Request advanceStatus(long requestid){
        Request r = requestRepository.findRequestByID(requestid);
        r.advanceCurrent();
        updateRequest(r);
        if(r.getCurrent() == Status.completed){
            ORCListener.handleCompletion(r);
        }
        return r;
    }

    public Request changeNegotiable(long requestid){
        Request r = requestRepository.findRequestByID(requestid);
        if(r.getNegotiable()){
            r.setNegotiable(false);
        }else{
            r.setNegotiable(true);
        }
        updateRequest(r);
        return r;
    }

    public List<Request> findIfAccepted(boolean n){
        List<Request> rlist = new ArrayList<>();
        for(Request r: requestRepository.findAll()){
            if((n && r.getAccepted() != null || (!n && r.getAccepted() == null ))){
                rlist.add(r);
            }
        }

        return rlist;
    }

    public Request setAccepted(long requestid, long userid, double startweight){
        Request r = requestRepository.findRequestByID(requestid);
        User u = userRepository.findUserById(userid);
        r.setAccepted(u, startweight);
        updateRequest(r);
        return r;
    }

    public Request removeAccepted(long requestid){
        Request r = requestRepository.findRequestByID(requestid);
        r.removeAccepted();
        updateRequest(r);
        return r;
    }

    public List<Request> findRequestByNegotiable(boolean n){
        return requestRepository.findRequestByNegotiable(n);
    }

    public List<EvalPassenger> getAllEvalPassanger(long requestid){
        return  requestRepository.findRequestByID(requestid).getEvalPassengerList();
    }
    
    public List<EvalDriver> getAllEvalDriver(long requestid){
        return  requestRepository.findRequestByID(requestid).getEvalDriverList();
    }

    public Request setPricePeople(long requestid , double price){
        Request r = requestRepository.findRequestByID(requestid);
        r.setPricePeople(price);
        updateRequest(r);
        return r;
    }

    
    public Request setPriceCargo(long requestid , double price){
        Request r = requestRepository.findRequestByID(requestid);
        r.setPriceCargoPerVolume(price);
        updateRequest(r);
        return r;
    }

    public Request setRequestedCapacityPeople(long requestid,int people){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedCapacityPeople(people);
        updateRequest(r);
        return r;
    }

    public Request setRequestedCapacityWeight(long requestid,double weight){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedCapacityWeight(weight);
        updateRequest(r);
        return r;
    }

    public Request setRequestedVolume(long requestid,double volume){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedVolume(volume);
        updateRequest(r);
        return r;
    }


    public Request addLocationInBetween(long requestid, List<Long> lsb){
        Request r = requestRepository.findRequestByID(requestid);
        for (Long l : lsb) {
            r.addLocationInbetween(locationRepository.findLocationByID(l));
        }
        updateRequest(r);
        return r;
    }

    public Request removeLocationInBetween(long requestid, List<Long> lsb){
        Request r = requestRepository.findRequestByID(requestid);
        for (Long l : lsb) {
            r.removeLocationInbetweenByObject(locationRepository.findLocationByID(l));
            locationRepository.delete(locationRepository.findLocationByID(l));
        }
        updateRequest(r);
        return r;
    }

    public Request setStartLocation(long requestid,long startLocation){
        Request r = requestRepository.findRequestByID(requestid);
        Location l = locationRepository.findLocationByID(r.getStartLocation().getID());
        r.setStartLocation(locationRepository.findLocationByID(startLocation));
        updateRequest(r);
        if(l != null && !r.containsLocation(l)){
            locationRepository.delete(l);
        }
        return r;
    }

    public Request setEndLocation(long requestid,long startLocation){
        Request r = requestRepository.findRequestByID(requestid);
        Location l = locationRepository.findLocationByID(r.getEndLocation().getID());
        r.setEndLocation(locationRepository.findLocationByID(startLocation));
        updateRequest(r);
        if(l != null && !r.containsLocation(l)){
            locationRepository.delete(l);
        }
        return r;
    }

    public Request setrequestedCapacityPeople(long requestid, int people){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedCapacityPeople(people);
        updateRequest(r);
        return r;
    }

    public Request setrequestedCapacityWeight(long requestid, double weight){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedCapacityWeight(weight);
        updateRequest(r);
        return r;
    }
    
    public Request setrequestedVolume(long requestid, double volume){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRequestedVolume(volume);
        updateRequest(r);
        return r;
    }

    public Request setStartWeight(long requestid, double startweight){
        Request r = requestRepository.findRequestByID(requestid);
        r.setStartWeight(startweight);
        updateRequest(r);
        return r;
    }

    public Request setRestrictions(long requestid, String Restrictions){
        Request r = requestRepository.findRequestByID(requestid);
        r.setRestrictions(Restrictions);
        updateRequest(r);
        return r;
    }


    public List<RequestDTO> getOwnedAllRequestFinished(String email){
        User user = userRepository.findUserByEmail(email);
        List<Request> rList = requestRepository.findRequestByUser(user);
        List<RequestDTO> output = new ArrayList<>();
        boolean hasEvaled = false;
        if(rList == null || rList.size() == 0){
            return null;
        }
        for(Request r :rList){
            hasEvaled = false;
            if(r.getCurrent() == Status.completed ){

                if( r.getEvalPassengerList() != null && r.getEvalPassengerList().size() > 0){
                    for(EvalPassenger ep : r.getEvalPassengerList()){
                        if(ep.getFrom().getId() == user.getId()){
                            hasEvaled = true;
                        }
                    }
                }
                if(!hasEvaled){
                    output.add(createRequestDTO(r));
                }
            }
        }
        return output;
    }

    public List<RequestDTO> getAcceptedAllRequestFinished(String email){
        User user = userRepository.findUserByEmail(email);
        List<Request> rList = requestRepository.findRequestByAccepted(user);
        List<RequestDTO> output = new ArrayList<>();
        boolean hasEvaled = false;
        if(rList == null || rList.size() == 0){
            return null;
        }
        for(Request r :rList){
            hasEvaled = false;
            if(r.getCurrent() == Status.completed ){

                if( r.getEvalDriverList() != null && r.getEvalDriverList().size() > 0){
                    for(EvalDriver ed : r.getEvalDriverList()){
                        if(ed.getFrom().getId() == user.getId()){
                            hasEvaled = true;
                        }
                    }
                }
                if(!hasEvaled){
                    output.add(createRequestDTO(r));
                }
            }
        }
        return output;
    }

    public List<RequestDTO> getAllAccepted(String email){
        User user = userRepository.findUserByEmail(email);
        List<Request> rList = requestRepository.findRequestByAccepted(user);
        List<RequestDTO> output = new ArrayList<>();
        for(Request r :rList){
            output.add(createRequestDTO(r));
        }
        return output;
    }
    


    public RequestDTO createRequestDTO(Request request) {
        if(request == null){
            return null;
        }
        return new RequestDTO(
            request.getID(),
            createUserDTO(request.getUser()),
            request.getNegotiable(),
            request.getPricePeople(),
            request.getPriceCargoPerVolume(),
            request.getRestrictions(),
            request.getDistance(),
            request.getRequestedCapacityWeight(),
            request.getRequestedCapacityPeople(),
            request.getRequestedVolume(),
            createUserDTO(request.getAccepted()),
            request.getStartLocation(),
            request.getEndLocation(),
            request.getLocationInbetweenList(),
            request.getStartDate(),
            request.getEndDate(),
            request.getCurrent(),
            request.getStartWeight()
        );
    }

    public void hideLastName(Request r) {
        User publicUser = r.getUser();
        String userLastNamePublic = publicUser.getLastName() != null && !publicUser.getLastName().isEmpty()
                ? publicUser.getLastName().charAt(0) + "."
                : "";
        publicUser.setLastName(userLastNamePublic);
        r.setUser(publicUser);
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

}