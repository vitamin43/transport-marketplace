package com.kmp.cargonaut.Eval_Passenger;

import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Driver.EvalDriverDTO;
import com.kmp.cargonaut.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvalPassengerService {

    private final EvalPassengerRepository evalPassengerRepository;
    private final UserRepository userRepository;

    @Autowired
    public EvalPassengerService(EvalPassengerRepository evalPassengerRepository, UserRepository userRepository) {
        this.evalPassengerRepository = evalPassengerRepository;
        this.userRepository = userRepository;
    }

    public EvalPassengerDTO createEvaluation(String email, EvalPassengerDTO evalPassengerDTO) {
        var user = userRepository.findUserByEmail(email);

        EvalPassenger evalPassenger = new EvalPassenger(
                evalPassengerDTO.stars(),
                evalPassengerDTO.onTime(),
                evalPassengerDTO.keptAgreement(),
                evalPassengerDTO.wouldDriveAgain(),
                evalPassengerDTO.comments(),
                user,
                evalPassengerDTO.cargoDestroyed()
        );

        evalPassengerRepository.save(evalPassenger);

        evalPassengerDTO = createEvalPassengerDTO(evalPassenger);

        return evalPassengerDTO;
    }

    public List<EvalPassengerDTO> getEvaluationByEmail(String email) {
       var user = userRepository.findUserByEmail(email);
        List<EvalPassenger> tmp =  evalPassengerRepository.findByTo(user);
        List<EvalPassengerDTO> dto = new ArrayList<>();
        for(EvalPassenger e : tmp){
            dto.add(createEvalPassengerDTO(e));
        }
        return dto;
    }

    public EvalPassenger getByID(long id){
        return evalPassengerRepository.findByID(id);
    }

    public EvalPassengerDTO createEvalPassengerDTO(EvalPassenger e){
        long toid= -1;
        long fromid= -1;
        if(e.getTo() != null){
            toid = e.getTo().getId();
        }
        if(e.getFrom() != null){
            fromid = e.getFrom().getId();
        }
        return new EvalPassengerDTO(e.getID(), e.getStars(),e.getOnTime(), e.getKeptAgreement(), e.getWouldDriveAgain(), e.getComments(), e.getCargoDestroyed(),fromid,toid);
    }


    public void updateEval(EvalPassenger e){
        evalPassengerRepository.save(e);
    }
}
