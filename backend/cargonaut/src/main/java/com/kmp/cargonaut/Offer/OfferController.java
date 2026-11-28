package com.kmp.cargonaut.Offer;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import org.apache.coyote.BadRequestException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Driver.EvalDriverDTO;
import com.kmp.cargonaut.Eval_Driver.EvalDriverService;
import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerDTO;
import com.kmp.cargonaut.Eval_Passenger.EvalPassengerService;
import com.kmp.cargonaut.Location.Location;
import com.kmp.cargonaut.Offer_Request.Status;
import com.kmp.cargonaut.Request.RequestDTO;
import com.kmp.cargonaut.User.User;

@CrossOrigin
@Controller
@RequestMapping()
public class OfferController {

    private final OfferService offerService;
    private final EvalDriverService evalDriverService;
    private final EvalPassengerService evalPassangerService;
    

    @Autowired
    public OfferController(OfferService offerService, EvalDriverService evalDriverService,EvalPassengerService evalPassangerService){
        this.offerService = offerService;
        this.evalDriverService = evalDriverService;
        this.evalPassangerService = evalPassangerService;

    }


    //POST FUNCTIONS
    @PostMapping("/private/Offer/create")
    @ResponseBody
    public ResponseEntity createOffer(@RequestBody Offer offer,  @AuthenticationPrincipal String email ,@RequestParam long startLocation , @RequestParam long endLocation, @RequestParam(required = false) List<Long> lsb, @RequestParam long vehicleId) throws BadRequestException{
        if(offer.getStartDate() != null && offer.getStartDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("Start Date must be in the Future");
        }

        if(offer.getEndDate() != null && offer.getEndDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("End Date must be in the Future");
        }
        
        OfferDTO createdOffer = offerService.createOffer(offer,email,startLocation,endLocation,lsb,vehicleId);
        return ResponseEntity.status(201).body(createdOffer);
    }

    //PUT FUNCTIONS
    @PutMapping("/private/Offer/add/")
    @ResponseBody
    public ResponseEntity updateOffer(@RequestBody OfferDTO offer, @AuthenticationPrincipal String email,@RequestParam  long startLocation , @RequestParam  long endLocation, @RequestParam(required = false) List<Long> lsb, @RequestParam long vehicleId) throws BadRequestException{
        if(offer.getStartDate() != null && offer.getStartDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("Start Date must be in the Future");
        }

        if(offer.getEndDate() != null && offer.getEndDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("End Date must be in the Future");
        }

        OfferDTO updatedoffer = offerService.updateOffer(offer,email,startLocation,endLocation,lsb,vehicleId);
        return ResponseEntity.status(201).body(updatedoffer);

    }

    @PutMapping("/private/Offer/add/s/{offerID}")
    @ResponseBody
    public ResponseEntity setStartDate(@RequestBody String startdate,@AuthenticationPrincipal String email, @PathVariable long offerID){
        Offer updateOffer = offerService.findOfferById(offerID);
        if(updateOffer == null){
            return ResponseEntity.status(400).body(null);
        }

        if(!email.equals(updateOffer.getUser().getEmail())){
            return ResponseEntity.status(400).body(null);
        }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode tree;
            try {
                tree = mapper.readTree(startdate);
                JsonNode node = tree.get("startdate");
                startdate = node.textValue();
            } catch (JsonMappingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (JsonProcessingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");
        LocalDate converteddate = LocalDate.parse(startdate , formatter);
        if(converteddate.isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("Start Date must be in the Future");
        }

        updateOffer.setStartDate(converteddate);
        offerService.updateOffer(updateOffer);
        OfferDTO updateOfferDTO = offerService.createOfferDTO(updateOffer);
        return ResponseEntity.status(200).body(updateOfferDTO);


    } 

    @PutMapping("/private/Offer/add/e/{offerID}")
    @ResponseBody
    public ResponseEntity setEndDate(@RequestBody String enddate,@AuthenticationPrincipal String email, @PathVariable long offerID){
        Offer updateOffer = offerService.findOfferById(offerID);
        if(updateOffer == null){
            return ResponseEntity.status(400).body(null);
        }

        if(!email.equals(updateOffer.getUser().getEmail())){
            return ResponseEntity.status(400).body(null);
        }

            ObjectMapper mapper = new ObjectMapper();
            JsonNode tree;
            try {
                tree = mapper.readTree(enddate);
                JsonNode node = tree.get("enddate");
                enddate = node.textValue();
            } catch (JsonMappingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            } catch (JsonProcessingException e) {
                // TODO Auto-generated catch block
                e.printStackTrace();
            }

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");
        LocalDate converteddate = LocalDate.parse(enddate , formatter);
        if(converteddate.isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("End Date must be in the Future");
        }
        updateOffer.setEndDate(converteddate);
        offerService.updateOffer(updateOffer);
        OfferDTO updateOfferDTO = offerService.createOfferDTO(updateOffer);
        return ResponseEntity.status(200).body(updateOfferDTO);


    } 

    @PutMapping("/private/Offer/add/ed/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> addEval_Driver(@RequestParam(name = "edid") long evalDriverId, @PathVariable long offerID, @RequestParam(name = "to") long to_user_id){
        Offer updateOffer = offerService.findOfferById(offerID);
        if(updateOffer == null){
            return ResponseEntity.status(400).body(null);
        }
        EvalDriver eval_Driver = evalDriverService.getByID(evalDriverId);
        if(eval_Driver == null){
            return ResponseEntity.status(400).body(null);
        }
        eval_Driver.setTo(offerService.getUserByID(to_user_id));
        updateOffer.addEvalDriver(eval_Driver);
        offerService.updateOffer(updateOffer);
        evalDriverService.updateEval(eval_Driver);
        OfferDTO updateOfferDTO = offerService.createOfferDTO(updateOffer);
        return ResponseEntity.status(200).body(updateOfferDTO);


    } 

    @PutMapping("/private/Offer/add/ep/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> addEval_Passenger(@RequestParam(name = "epid") long evalPassangerId, @PathVariable long offerID){
        Offer updateOffer = offerService.findOfferById(offerID);
        if(updateOffer == null){
            return ResponseEntity.status(400).body(null);
        }
        EvalPassenger eval_Passenger = evalPassangerService.getByID(evalPassangerId);
        if(eval_Passenger == null){
            return ResponseEntity.status(400).body(null);
        }
        eval_Passenger.setTo(updateOffer.getUser());
        evalPassangerService.updateEval(eval_Passenger);
        updateOffer.addEvalPassenger(eval_Passenger);
        offerService.updateOffer(updateOffer);
        OfferDTO updateOfferDTO = offerService.createOfferDTO(updateOffer);
        return ResponseEntity.status(200).body(updateOfferDTO);


    } 

    @PutMapping("/private/Offer/add/a/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> advanceStatus(@PathVariable long offerID){
        OfferDTO o = offerService.createOfferDTO((offerService.advanceStatus(offerID)));
        return ResponseEntity.status(200).body(o);
    }

    @PutMapping("/private/Offer/add/n/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> changeNegotiable(@PathVariable long offerID){
        OfferDTO rDTO = offerService.createOfferDTO(offerService.changeNegotiable(offerID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/add/t/{offerID}&{userID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> addtaker(@PathVariable long offerID,@PathVariable long userID){
        OfferDTO rDTO = offerService.createOfferDTO(offerService.addtaker(offerID,userID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/remove/t/{offerID}&{userID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> removetaker(@PathVariable long offerID,@PathVariable long userID){
        OfferDTO rDTO = offerService.createOfferDTO(offerService.removetaker(offerID,userID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/add/price/p/{offerID}&{price}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setPricePeople(@PathVariable long offerID,@PathVariable double price){
        OfferDTO rDTO = offerService.createOfferDTO(offerService.setPricePeople(offerID, price));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/add/price/c/{offerID}&{price}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setPriceCargo(@PathVariable long offerID,@PathVariable double price){
        OfferDTO rDTO = offerService.createOfferDTO(offerService.setPriceCargo(offerID, price));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/add/Vehicle{offerID}&{vehicleID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> changeVehicle(@RequestBody String body,@PathVariable long offerID,@PathVariable long vehicleID){
        int remainingCapacityPeople = 0;
        int remainingCapacityWeight = 0; 
        int remainingVolume = 0;
        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(body);
            JsonNode node = tree.get("remainingCapacityPeople");
            remainingCapacityPeople = node.asInt();
            node = tree.get("remainingCapacityWeight");
            remainingCapacityWeight = node.asInt();
            node = tree.get("remainingVolume");
            remainingVolume = node.asInt();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        
        
        OfferDTO rDTO = offerService.createOfferDTO(offerService.changeVehicle(offerID,vehicleID,remainingCapacityPeople,remainingCapacityWeight,remainingVolume));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Offer/add/Location/ib/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> addLocationInBetween(@PathVariable long offerID,@RequestParam List<Long> lsb){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.addLocationInBetween(offerID, lsb));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/remove/Location/ib/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> removeLocationInBetween(@PathVariable long offerID,@RequestParam List<Long> lsb){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.removeLocationInBetween(offerID, lsb));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/add/Location/s/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setStartLocation(@PathVariable long offerID,@RequestParam long startLocation){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.setStartLocation(offerID, startLocation));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/add/Location/e/{offerID}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setEndLocation(@PathVariable long offerID,@RequestParam long endLocation){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.setEndLocation(offerID, endLocation));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/add/Capacity/People/{offerID}&{people}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setremainingCapacityPeople(@PathVariable long offerID,@PathVariable int people){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.setRemainingCapacityPeople(offerID, people));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/add/Capacity/Weight/{offerID}&{weight}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setremainingCapacityWeight(@PathVariable long offerID,@PathVariable double weight){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.setRemainingCapacityWeight(offerID, weight));
        return ResponseEntity.status(200).body(oDTO);
    }

    @PutMapping("/private/Offer/add/Capacity/Volume/{offerID}&{volume}")
    @ResponseBody
    public ResponseEntity<OfferDTO> setremainingCapacityVolume(@PathVariable long offerID,@PathVariable double volume){
        OfferDTO oDTO = offerService.createOfferDTO(offerService.setRemainingVolume(offerID, volume));
        return ResponseEntity.status(200).body(oDTO);
    }









    // GET FUNCTIONS
    // Get every Offer entry
    @GetMapping("/public/Offer")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getALL(){
        List<OfferDTO> oDTO = new ArrayList<>();
        for(Offer o : offerService.findALL()){
            offerService.hideLastName(o);
            if(o.getCurrent() == Status.notstarted){
            oDTO.add(offerService.createOfferDTO(o));
            }
        }
        return ResponseEntity.status(200).body(oDTO);

    }

    // get a single Offer via ID
    @GetMapping("/public/Offer/{id}")
    @ResponseBody
    public ResponseEntity<OfferDTO> getByID(@PathVariable long id){
        return ResponseEntity.status(200).body(offerService.findOfferDTOById(id));
    }
    // get a single Offer via ID for editing
    @GetMapping("/private/Offer/{id}")
    @ResponseBody
    public ResponseEntity<OfferDTO> getByID(@AuthenticationPrincipal String email,@PathVariable long id){
        try{
            Offer r = offerService.findOfferByIdPrivate(email,id);
            OfferDTO rDTO = offerService.createOfferDTO(r);
            return ResponseEntity.status(200).body(rDTO);
        }catch(BadRequestException e){
            return ResponseEntity.status(403).body(null);
        }
    
        
    }
    

    //gett all Offer with Location X
    @GetMapping("/public/Offer/slc")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByStartLocationCountry(@RequestParam(name = "Country") String country){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getStartLocation().getCountry().equals(country)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }



        return ResponseEntity.status(200).body(output);
    }   

    @GetMapping("/public/Offer/sls")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByStartLocationStaate(@RequestParam(name = "Staate") String staate){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getStartLocation().getStaate().equals(staate)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/slp")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByStartLocationPLZ(@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getStartLocation().getPLZ().equals(plz)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/sl")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByStartLocation(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getStartLocation().getPLZ().equals(plz) && o.getStartLocation().getCountry().equals(country) && o.getStartLocation().getPLZ().equals(plz)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/elc")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByEndLocationCountry(@RequestParam(name = "Country") String country){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getEndLocation().getCountry().equals(country)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }

        return ResponseEntity.status(200).body(output);
    }   

    @GetMapping("/public/Offer/els")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByEndLocationStaate(@RequestParam(name = "Staate") String staate){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getEndLocation().getStaate().equals(staate)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/elp")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByEndLocationPLZ(@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getEndLocation().getPLZ().equals(plz)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/el")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByEndLocation(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            if(o.getEndLocation().getPLZ().equals(plz) && o.getEndLocation().getCountry().equals(country) && o.getEndLocation().getPLZ().equals(plz)){
                offerService.hideLastName(o);
                output.add(offerService.createOfferDTO(o));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    }

    @GetMapping("/public/Offer/libc")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByLocationInBetweenCountry(@RequestParam(name = "Country") String country){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            for(Location l : o.getLocationInbetweenList()){
                if(country.equals(l.getCountry())){
                    offerService.hideLastName(o);
                    output.add(offerService.createOfferDTO(o));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }

        return ResponseEntity.status(200).body(output);
    }   

    @GetMapping("/public/Offer/libs")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByLocationInBetweenStaate(@RequestParam(name = "Staate") String staate){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            for(Location l : o.getLocationInbetweenList()){
                if(staate.equals(l.getStaate())){
                    offerService.hideLastName(o);
                    output.add(offerService.createOfferDTO(o));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/libp")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByLocationInBetweenPLZ(@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            for(Location l : o.getLocationInbetweenList()){
                if(plz.equals(l.getPLZ())){
                    offerService.hideLastName(o);
                    output.add(offerService.createOfferDTO(o));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Offer/lib")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByLocationInBetween(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Offer> allOffers = offerService.findALL();
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : allOffers){
            for(Location l : o.getLocationInbetweenList()){
                if(country.equals(l.getCountry()) && staate.equals(l.getStaate()) && plz.equals(l.getPLZ())){
                    offerService.hideLastName(o);
                    output.add(offerService.createOfferDTO(o));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    }


    // Get all Offers with X Price
    @GetMapping("/public/Offer/price/p/{price}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByPricePeople(@PathVariable double price){
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : offerService.findByPricePeopleLessThanEqualOrderByPricePeople(price)){
            offerService.hideLastName(o);
            output.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(output);
    }
    @GetMapping("/public/Offer/price/c/{price}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByPriceCargo(@PathVariable double price){
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : offerService.findByPriceCargoPerVolumeLessThanEqualOrderByPriceCargoPerVolume(price)){
            offerService.hideLastName(o);
            output.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(output);
    }


    
    // get all Offer by Remaining
    @GetMapping("/public/Offer/remaining/p/{people}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByRemainingPeople(@PathVariable int people){
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : offerService.findByRemainingCapacityPeopleLessThanEqualOrderByremainingCapacityPeople(people)){
            offerService.hideLastName(o);
            output.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(output);
    }
    @GetMapping("/public/Offer/remaining/cw/{cargo}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByRemainingCargoWeight(@PathVariable double cargo){
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : offerService.findByRemainingCapacityWeightLessThanEqualOrderByremainingCapacityWeight(cargo)){
            offerService.hideLastName(o);
            output.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(output);
    }
    @GetMapping("/public/Offer/remaining/cv/{cargo}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByRemainingCargoVolume(@PathVariable double cargo){
        List<OfferDTO> output = new ArrayList<OfferDTO>();
        for(Offer o : offerService.findByRemainingVolumeLessThanEqualOrderByremainingVolume(cargo)){
            offerService.hideLastName(o);
            output.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(output);
    }


    @GetMapping("/public/Offer/status/ns")
    public ResponseEntity<List<OfferDTO>> findAllNotStarted(){
        ArrayList<OfferDTO> oDTO = new ArrayList<>();
        for(Offer o : offerService.findOfferByCurrent(Status.notstarted)){
            offerService.hideLastName(o);
            oDTO.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(oDTO);
    }

    @GetMapping("/public/Offer/status/r")
    public ResponseEntity<List<OfferDTO>> findAllRunning(){
        ArrayList<OfferDTO> oDTO = new ArrayList<>();
        for(Offer o : offerService.findOfferByCurrent(Status.running)){
            offerService.hideLastName(o);
            oDTO.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(oDTO);
    }

    @GetMapping("/public/Offer/status/c")
    public ResponseEntity<List<OfferDTO>> findAllCompleated(){
        ArrayList<OfferDTO> oDTO = new ArrayList<>();
        for(Offer o : offerService.findOfferByCurrent(Status.completed)){
            offerService.hideLastName(o);
            oDTO.add(offerService.createOfferDTO(o));
        }
        return ResponseEntity.status(200).body(oDTO);
    }

    @GetMapping("/public/Offer/negotiable/{negotiable}")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findOfferByNegotiable(@PathVariable boolean negotiable){
        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findOfferByNegotiable(negotiable)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }


    @GetMapping("/public/Offer/startdate_e/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByStartdateExact(@RequestBody String startdate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(startdate);
            JsonNode node = tree.get("startdate");
            startdate = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate converteddate = LocalDate.parse(startdate , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByStartDateExact(converteddate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/public/Offer/startdate_ge/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByStartdateGreaterEqual(@RequestBody String startdate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(startdate);
            JsonNode node = tree.get("startdate");
            startdate = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate converteddate = LocalDate.parse(startdate , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByStartDateGreaterEquals(converteddate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/public/Offer/startdate_b/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByStartDateBetween(@RequestBody String startdate){
        String beginningOfRange = null;
        String endOfRange = null;
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(startdate);
            JsonNode node = tree.get("beginningOfRange");
            beginningOfRange = node.textValue();
            node = tree.get("endOfRange");
            endOfRange = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate beginningOfRangeDate = LocalDate.parse(beginningOfRange , formatter);
        LocalDate endOfRangeDate = LocalDate.parse(endOfRange , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByStartDateBetween(beginningOfRangeDate, endOfRangeDate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }


    @GetMapping("/public/Offer/enddate_e/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByEnddateExact(@RequestBody String enddate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(enddate);
            JsonNode node = tree.get("enddate");
            enddate = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate converteddate = LocalDate.parse(enddate , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByEndDateExact(converteddate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/public/Offer/enddate_ge/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByEnddateGreaterEqual(@RequestBody String enddate){
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(enddate);
            JsonNode node = tree.get("enddate");
            enddate = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate converteddate = LocalDate.parse(enddate , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByEndDateGreaterEquals(converteddate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/public/Offer/enddate_b/")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> findByEndDateBetween(@RequestBody String startdate){
        String beginningOfRange = null;
        String endOfRange = null;
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd");

        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(startdate);
            JsonNode node = tree.get("beginningOfRange");
            beginningOfRange = node.textValue();
            node = tree.get("endOfRange");
            endOfRange = node.textValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDate beginningOfRangeDate = LocalDate.parse(beginningOfRange , formatter);
        LocalDate endOfRangeDate = LocalDate.parse(endOfRange , formatter);

        List<OfferDTO> oDTOList= new ArrayList<>();
        for(Offer o: offerService.findByEndDateBetween(beginningOfRangeDate, endOfRangeDate)) {
            offerService.hideLastName(o);
            oDTOList.add(offerService.createOfferDTO(o));
        } 
        return ResponseEntity.status(200).body(oDTOList);
    }



    @GetMapping("/public/Offer/Evalp/{offerID}")
    @ResponseBody
    public ResponseEntity<List<EvalPassengerDTO>> getAllEvalPassanger(@PathVariable long offerID){
        List<EvalPassengerDTO> eDTOList= new ArrayList<>();
        for(EvalPassenger e: offerService.getAllEvalPassanger(offerID)) {
            eDTOList.add(offerService.createEvalPassengerDTO(e));
        } 
        return ResponseEntity.status(200).body(eDTOList);
    }

    @GetMapping("/public/Offer/Evald/{offerID}")
    @ResponseBody
    public ResponseEntity<List<EvalDriverDTO>> getAllEvalDriver(@PathVariable long offerID){
        List<EvalDriverDTO> eDTOList= new ArrayList<>();
        for(EvalDriver e: offerService.getAllEvalDriver(offerID)) {
            eDTOList.add(offerService.createEvalDriverDTO(e));
        } 
        return ResponseEntity.status(200).body(eDTOList);
    }


    // get a List of Offer by AuthenticationPrincipa Email 
    @GetMapping("/private/Offer/e")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByAuthEmail(@AuthenticationPrincipal String email){
        User user = offerService.findUserByEmail(email);
        List<OfferDTO> oDTO = new ArrayList<>();

        for(Offer o : offerService.findOfferByUser(user.getId())){
            oDTO.add(offerService.createOfferDTO(o));
        }

        return ResponseEntity.status(200).body(oDTO);
    
    }

    
    // get a List of Requests by regular Email
    @GetMapping("/public/Offer/e")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getByEmail(@RequestParam(name = "email") String email){
        User user = offerService.findUserByEmail(email);
        List<OfferDTO> oDTO = new ArrayList<>();

        for(Offer o : offerService.findOfferByUser(user.getId())){
            offerService.hideLastName(o);
            oDTO.add(offerService.createOfferDTO(o));
        }

        return ResponseEntity.status(200).body(oDTO);
    
    }

    @GetMapping("/private/Offer/finished/owned")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getOwnedAllOfferFinished(@AuthenticationPrincipal String email){
        List<OfferDTO> oDTOList= offerService.getOwnedAllOfferFinished(email);
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/private/Offer/finished/taken")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getAcceptedAllOfferFinished(@AuthenticationPrincipal String email){
        List<OfferDTO> oDTOList= offerService.getTakenAllOfferFinished(email);
        return ResponseEntity.status(200).body(oDTOList);
    }

    @GetMapping("/private/Offer/taken")
    @ResponseBody
    public ResponseEntity<List<OfferDTO>> getAllTaken(@AuthenticationPrincipal String email){
        List<OfferDTO> oDTOList= offerService.getAllTaken(email);
        return ResponseEntity.status(200).body(oDTOList);
    }
    








    // DELETE FUNCTION
    @DeleteMapping("/private/Offer/del/{offerid}")
    @ResponseBody
    public ResponseEntity<Void> deleteOffer(@PathVariable long offerid, @AuthenticationPrincipal String email){
        Offer offer = offerService.findOfferById(offerid);
        if(offer == null){
            return ResponseEntity.status(400).body(null);
        }
        if(!email.equals(offer.getUser().getEmail())){
            return ResponseEntity.status(403).body(null);
        }

        offerService.deleteOffer(offer);
        return ResponseEntity.status(204).body(null);
    }






    // add functions for Dates and Evals

}