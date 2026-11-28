package com.kmp.cargonaut.Request;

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
import com.kmp.cargonaut.User.User;
import com.kmp.cargonaut.User.UserDTO;
import com.kmp.cargonaut.User.UserService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import jakarta.validation.Valid;

@CrossOrigin
@Controller
@RequestMapping()
public class RequestController {

    private final RequestService requestService;
    private final EvalDriverService evalDriverService;
    private final EvalPassengerService evalPassangerService;
    
    /*@GetMapping // means only can be used by get requests
    @ResponseBody
    public String Requesttest(){
        return "RequestTest";
    }*/

    @Autowired
    public RequestController(RequestService requestService, EvalDriverService evalDriverService,EvalPassengerService evalPassangerService){
        this.requestService = requestService;
        this.evalDriverService = evalDriverService;
        this.evalPassangerService = evalPassangerService;


    }


    //POST FUNCTIONS

    @PostMapping("/private/Request/create")
    @ResponseBody
    public ResponseEntity createRequest(@RequestBody Request request, @AuthenticationPrincipal String email,@RequestParam  long startLocation , @RequestParam  long endLocation, @RequestParam(required = false) List<Long> lsb) throws BadRequestException{
        if(request.getStartDate() != null && request.getStartDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("Start Date must be in the Future");
        }

        if(request.getEndDate() != null && request.getEndDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("End Date must be in the Future");
        }
       
       
        RequestDTO createdrequest = requestService.createRequest(request,email,startLocation,endLocation,lsb);
        return ResponseEntity.status(201).body(createdrequest);
    }


    // PUT FUNCTIONS 
    @PutMapping("/private/Request/add/")
    @ResponseBody
    public ResponseEntity updateRequest(@RequestBody RequestDTO request, @AuthenticationPrincipal String email,@RequestParam  long startLocation , @RequestParam  long endLocation, @RequestParam(required = false) List<Long> lsb) throws BadRequestException{
        if(request.getStartDate() != null && request.getStartDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("Start Date must be in the Future");
        }

        if(request.getEndDate() != null && request.getEndDate().isBefore(LocalDate.now())){
            return ResponseEntity.status(400).body("End Date must be in the Future");
        }

        RequestDTO updatedrequest = requestService.updateRequest(request,email,startLocation,endLocation,lsb);
        return ResponseEntity.status(201).body(updatedrequest);

    }



    @PutMapping("/private/Request/add/s/{requestID}")
    @ResponseBody
    public ResponseEntity setStartDate(@RequestBody String startdate,@AuthenticationPrincipal String email, @PathVariable long requestID){
        Request updateRequest = requestService.findRequestById(requestID);
        if(updateRequest == null){
            return ResponseEntity.status(400).body(null);
        }

        if(!email.equals(updateRequest.getUser().getEmail())){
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

        updateRequest.setStartDate(converteddate);
        requestService.updateRequest(updateRequest);
        RequestDTO rDTO = requestService.createRequestDTO(updateRequest);
        return ResponseEntity.status(200).body(rDTO);


    } 


    @PutMapping("/private/Request/add/e/{requestID}")
    @ResponseBody
    public ResponseEntity setEndDate(@RequestBody String enddate,@AuthenticationPrincipal String email, @PathVariable long requestID){
        Request updateRequest = requestService.findRequestById(requestID);
        if(updateRequest == null){
            return ResponseEntity.status(400).body(null);
        }

        if(!email.equals(updateRequest.getUser().getEmail())){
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
        updateRequest.setEndDate(converteddate);
        requestService.updateRequest(updateRequest);
        RequestDTO rDTO = requestService.createRequestDTO(updateRequest);
        return ResponseEntity.status(200).body(rDTO);


    } 

    @PutMapping("/private/Request/add/ed/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> addEval_Driver(@RequestParam(name = "edid") long evalDriverId, @PathVariable long requestID){
        Request updateRequest = requestService.findRequestById(requestID);
        if(updateRequest == null){
            return ResponseEntity.status(400).body(null);
        }
        EvalDriver eval_Driver = evalDriverService.getByID(evalDriverId);
        if(eval_Driver == null){
            return ResponseEntity.status(400).body(null);
        }
        eval_Driver.setTo(updateRequest.getUser());
        updateRequest.addEvalDriver(eval_Driver);
        requestService.updateRequest(updateRequest);
        evalDriverService.updateEval(eval_Driver);
        RequestDTO rDTO = requestService.createRequestDTO(updateRequest);
        return ResponseEntity.status(200).body(rDTO);


    } 

    @PutMapping("/private/Request/add/ep/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> addEval_Passenger(@RequestParam(name = "epid") long evalDriverId, @PathVariable long requestID){
        Request updateRequest = requestService.findRequestById(requestID);
        if(updateRequest == null){
            return ResponseEntity.status(400).body(null);
        }
        EvalPassenger eval_Passenger = evalPassangerService.getByID(evalDriverId);
        if(eval_Passenger == null){
            return ResponseEntity.status(400).body(null);
        }
        eval_Passenger.setTo(updateRequest.getAccepted());
        updateRequest.addEvalPassenger(eval_Passenger);
        requestService.updateRequest(updateRequest);
        evalPassangerService.updateEval(eval_Passenger);
        RequestDTO rDTO = requestService.createRequestDTO(updateRequest);
        return ResponseEntity.status(200).body(rDTO);


    } 

    @PutMapping("/private/Request/add/a/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> advanceStatus(@PathVariable long requestID){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.advanceStatus(requestID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/n/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> changeNegotiable(@PathVariable long requestID){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.changeNegotiable(requestID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/accepted/{requestID}&{userID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setAccepted(@PathVariable long requestID,@PathVariable long userID, @RequestBody String startweight){
        double swvalue = 0;
        ObjectMapper mapper = new ObjectMapper();
        JsonNode tree;
        try {
            tree = mapper.readTree(startweight);
            JsonNode node = tree.get("startweight");
            swvalue = node.doubleValue();
        } catch (JsonMappingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        } catch (JsonProcessingException e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }

        RequestDTO rDTO = requestService.createRequestDTO(requestService.setAccepted(requestID, userID, swvalue));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/remove/accepted/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> removeAccepted(@PathVariable long requestID){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.removeAccepted(requestID));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/price/p/{requestID}&{price}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setPricePeople(@PathVariable long requestID,@PathVariable double price){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setPricePeople(requestID, price));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/price/c/{requestID}&{price}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setAccepted(@PathVariable long requestID,@PathVariable double price){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setPriceCargo(requestID, price));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/Location/ib/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> addLocationInBetween(@PathVariable long requestID,@RequestParam List<Long> lsb){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.addLocationInBetween(requestID, lsb));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/remove/Location/ib/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> removeLocationInBetween(@PathVariable long requestID,@RequestParam List<Long> lsb){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.removeLocationInBetween(requestID, lsb));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/Location/s/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setStartLocation(@PathVariable long requestID,@RequestParam long startLocation){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setStartLocation(requestID, startLocation));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/Location/e/{requestID}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setEndLocation(@PathVariable long requestID,@RequestParam long endLocation){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setEndLocation(requestID, endLocation));
        return ResponseEntity.status(200).body(rDTO);
    }









    @PutMapping("/private/Request/add/Capacity/People/{requestID}&{people}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setrequestedCapacityPeople(@PathVariable long requestID,@PathVariable int people){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setrequestedCapacityPeople(requestID, people));
        return ResponseEntity.status(200).body(rDTO);
    }

    @PutMapping("/private/Request/add/Capacity/Weight/{requestID}&{weight}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setrequestedCapacityWeight(@PathVariable long requestID,@PathVariable double weight){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setrequestedCapacityWeight(requestID, weight));
        return ResponseEntity.status(200).body(rDTO);
    }


    @PutMapping("/private/Request/add/Capacity/Volume/{requestID}&{volume}")
    @ResponseBody
    public ResponseEntity<RequestDTO> setrequestedVolume(@PathVariable long requestID,@PathVariable double volume){
        RequestDTO rDTO = requestService.createRequestDTO(requestService.setrequestedVolume(requestID, volume));
        return ResponseEntity.status(200).body(rDTO);
    }


    








    // GET FUNCTIONS
    // Get every Request entry
    @GetMapping("/public/Request")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getALL(){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findALL()){
            requestService.hideLastName(r);
            if(r.getCurrent() == Status.notstarted){
            rDTO.add(requestService.createRequestDTO(r));
            }
        }
        return ResponseEntity.status(200).body(rDTO);

    }

    // get a single Request via ID
    @GetMapping("/public/Request/{id}")
    @ResponseBody
    public ResponseEntity<RequestDTO> getByID(@PathVariable long id){
        Request r = requestService.findRequestById(id);
        requestService.hideLastName(r);
        RequestDTO rDTO = requestService.createRequestDTO(r);
        return ResponseEntity.status(200).body(rDTO);

    }

        // get a single Request via ID for editing
        @GetMapping("/private/Request/{id}")
        @ResponseBody
        public ResponseEntity<RequestDTO> getByID(@AuthenticationPrincipal String email,@PathVariable long id){
            try{
                Request r = requestService.findRequestByIdPrivate(email,id);
                RequestDTO rDTO = requestService.createRequestDTO(r);
                return ResponseEntity.status(200).body(rDTO);
            }catch(BadRequestException e){
                return ResponseEntity.status(403).body(null);
            }

    
        }

    // get a List of Requests by AuthenticationPrincipa Email
    @GetMapping("/private/Request/e")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByAuthEmail(@AuthenticationPrincipal String email){
        User user = requestService.findUserByEmail(email);
        List<RequestDTO> rDTO = new ArrayList<>();

        for(Request r : requestService.findRequestByUser(user.getId())){
            rDTO.add(requestService.createRequestDTO(r));
        }

        return ResponseEntity.status(200).body(rDTO);
    
    }

    // get a List of Requests by regular Email
    @GetMapping("/public/Request/e")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByEmail(@RequestParam(name = "email") String email){
        User user = requestService.findUserByEmail(email);
        List<RequestDTO> rDTO = new ArrayList<>();

        for(Request r : requestService.findRequestByUser(user.getId())){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }

        return ResponseEntity.status(200).body(rDTO);
    
    }

    //gett all Request with Location X 

    @GetMapping("/public/Request/slc")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByStartLocationCountry(@RequestParam(name = "Country") String country){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getStartLocation().getCountry().equals(country)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);

    }   

    @GetMapping("/public/Request/sls")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByStartLocationStaate(@RequestParam(name = "Staate") String staate){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getStartLocation().getStaate().equals(staate)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/slp")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByStartLocationPLZ(@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getStartLocation().getPLZ().equals(plz)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/sl")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByStartLocation(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getStartLocation().getPLZ().equals(plz) && r.getStartLocation().getCountry().equals(country) && r.getStartLocation().getPLZ().equals(plz)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/elc")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByEndLocationCountry(@RequestParam(name = "Country") String country){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getEndLocation().getCountry().equals(country)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }

        return ResponseEntity.status(200).body(output);
    }   

    @GetMapping("/public/Request/els")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByEndLocationStaate(@RequestParam(name = "Staate") String staate){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getEndLocation().getStaate().equals(staate)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/elp")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByEndLocationPLZ(@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getEndLocation().getPLZ().equals(plz)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/el")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByEndLocation(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            if(r.getEndLocation().getPLZ().equals(plz) && r.getEndLocation().getCountry().equals(country) && r.getEndLocation().getPLZ().equals(plz)){
                requestService.hideLastName(r);
                output.add(requestService.createRequestDTO(r));
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    }

    @GetMapping("/public/Request/libc")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByLocationInBetweenCountry(@RequestParam(name = "Country") String country){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            for(Location l : r.getLocationInbetweenList()){
                if(country.equals(l.getCountry())){
                    requestService.hideLastName(r);
                    output.add(requestService.createRequestDTO(r));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }

        return ResponseEntity.status(200).body(output);
    }   

    @GetMapping("/public/Request/libs")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByLocationInBetweenStaate(@RequestParam(name = "Staate") String staate){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            for(Location l : r.getLocationInbetweenList()){
                if(staate.equals(l.getStaate())){
                    requestService.hideLastName(r);
                    output.add(requestService.createRequestDTO(r));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/libp")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByLocationInBetweenPLZ(@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            for(Location l : r.getLocationInbetweenList()){
                if(plz.equals(l.getPLZ())){
                    requestService.hideLastName(r);
                    output.add(requestService.createRequestDTO(r));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    } 

    @GetMapping("/public/Request/lib")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByLocationInBetween(@RequestParam(name = "Country") String country,@RequestParam(name = "Staate") String staate,@RequestParam(name = "PLZ") String plz){
        List<Request> allRequests = requestService.findALL();
        List<RequestDTO> output = new ArrayList<RequestDTO>();
        for(Request r : allRequests){
            for(Location l : r.getLocationInbetweenList()){
                if(country.equals(l.getCountry()) && staate.equals(l.getStaate()) && plz.equals(l.getPLZ())){
                    requestService.hideLastName(r);
                    output.add(requestService.createRequestDTO(r));
                    break;
                }
            }
        }

        if(output.isEmpty()){
            return ResponseEntity.status(400).body(null);
        }
        return ResponseEntity.status(200).body(output);
    }

    // Get all requests with X Price
    @GetMapping("/public/Request/price/p/{price}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByPricePeople(@PathVariable double price){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findByPricePeopleGreaterThanEqualOrderByPricePeople(price)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }
    @GetMapping("/public/Request/price/c/{price}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByPriceCargo(@PathVariable double price){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findByPriceCargoPerVolumeGreaterThanEqualOrderByPriceCargoPerVolume(price)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }


    
    // get all Request by Requests
    @GetMapping("/public/Request/requested/p/{people}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByRequestedPeople(@PathVariable int people){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findByRequestedCapacityPeopleLessThanEqualOrderByRequestedCapacityPeople(people)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }
    @GetMapping("/public/Request/requested/cw/{cargo}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByRequestedCargoWeight(@PathVariable double cargo){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findByRequestedCapacityWeightLessThanEqualOrderByRequestedCapacityWeight(cargo)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }
    @GetMapping("/public/Request/requested/cv/{cargo}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getByRequestedCargoVolume(@PathVariable double cargo){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findByRequestedVolumeLessThanEqualOrderByRequestedVolume(cargo)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }

    @GetMapping("/public/Request/status/ns")
    public ResponseEntity<List<RequestDTO>> findAllNotStarted(){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findRequestByCurrent(Status.notstarted)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }
    @GetMapping("/public/Request/status/r")
    public ResponseEntity<List<RequestDTO>> findAllRunning(){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findRequestByCurrent(Status.running)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }
    @GetMapping("/public/Request/status/c")
    public ResponseEntity<List<RequestDTO>> findAllCompleated(){
        List<RequestDTO> rDTO = new ArrayList<>();
        for(Request r : requestService.findRequestByCurrent(Status.completed)){
            requestService.hideLastName(r);
            rDTO.add(requestService.createRequestDTO(r));
        }
        return ResponseEntity.status(200).body(rDTO);
    }

    @GetMapping("/public/Request/accepted/{isaccepted}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findbyAccepted(@PathVariable boolean isaccepted){
        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findIfAccepted(isaccepted)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/public/Request/negotiable/{negotiable}")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findRequestByNegotiable(@PathVariable boolean negotiable){
        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findRequestByNegotiable(negotiable)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/public/Request/startdate_e/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByStartDateExact(@RequestBody String startdate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByStartDateExact(converteddate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/public/Request/startdate_ge/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByStartDateGreaterEqual(@RequestBody String startdate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByStartDateGreaterEquals(converteddate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }



    @GetMapping("/public/Request/startdate_b/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByStartDateBetween(@RequestBody String startdate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByStartDateBetween(beginningOfRangeDate, endOfRangeDate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }


    @GetMapping("/public/Request/enddate_e/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByEndDateExact(@RequestBody String enddate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByEndDateExact(converteddate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/public/Request/enddate_ge/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByEndDateGreaterEqual(@RequestBody String enddate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByEndDateGreaterEquals(converteddate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/public/Request/enddate_b/")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> findByEndDateBetween(@RequestBody String startdate){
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

        List<RequestDTO> rDTOList= new ArrayList<>();
        for(Request r: requestService.findByEndDateBetween(beginningOfRangeDate, endOfRangeDate)) {
            requestService.hideLastName(r);
            rDTOList.add(requestService.createRequestDTO(r));
        } 
        return ResponseEntity.status(200).body(rDTOList);
    }






    @GetMapping("/public/Request/Evalp/{requestID}")
    @ResponseBody
    public ResponseEntity<List<EvalPassengerDTO>> getAllEvalPassanger(@PathVariable long requestID){
        List<EvalPassengerDTO> eDTOList= new ArrayList<>();
        for(EvalPassenger e: requestService.getAllEvalPassanger(requestID)) {
            eDTOList.add(requestService.createEvalPassengerDTO(e));
        } 
        return ResponseEntity.status(200).body(eDTOList);
    }

    @GetMapping("/public/Request/Evald/{requestID}")
    @ResponseBody
    public ResponseEntity<List<EvalDriverDTO>> getAllEvalDriver(@PathVariable long requestID){
        List<EvalDriverDTO> eDTOList= new ArrayList<>();
        for(EvalDriver e: requestService.getAllEvalDriver(requestID)) {
            eDTOList.add(requestService.createEvalDriverDTO(e));
        } 
        return ResponseEntity.status(200).body(eDTOList);
    }


    @GetMapping("/private/Request/finished/owned")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getOwnedAllRequestFinished(@AuthenticationPrincipal String email){
        List<RequestDTO> rDTOList= requestService.getOwnedAllRequestFinished(email);
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/private/Request/finished/accepted")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getAcceptedAllRequestFinished(@AuthenticationPrincipal String email){
        List<RequestDTO> rDTOList= requestService.getAcceptedAllRequestFinished(email);
        return ResponseEntity.status(200).body(rDTOList);
    }

    @GetMapping("/private/Request/accepted")
    @ResponseBody
    public ResponseEntity<List<RequestDTO>> getAllAccepted(@AuthenticationPrincipal String email){
        List<RequestDTO> rDTOList= requestService.getAllAccepted(email);
        return ResponseEntity.status(200).body(rDTOList);
    }







    



    // DELETE FUNCTION
    @DeleteMapping("/private/Request/del/{requestid}")
    @ResponseBody
    public ResponseEntity<Void> deleteRequest(@PathVariable long requestid, @AuthenticationPrincipal String email){
        Request request = requestService.findRequestById(requestid);

        if(request == null){
            return ResponseEntity.status(400).body(null);
        }
        if(!email.equals(request.getUser().getEmail())){
            return ResponseEntity.status(403).body(null);
        }

        requestService.deleteRequest(request);
        return ResponseEntity.status(204).body(null);
    }








}
