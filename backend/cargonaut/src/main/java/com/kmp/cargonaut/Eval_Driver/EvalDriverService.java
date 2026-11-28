package com.kmp.cargonaut.Eval_Driver;

import com.kmp.cargonaut.Eval_Driver.EvalDriver;
import com.kmp.cargonaut.Eval_Driver.EvalDriverDTO;
import com.kmp.cargonaut.Eval_Driver.EvalDriverRepository;
import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;
import com.kmp.cargonaut.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class EvalDriverService {

    private final EvalDriverRepository evalDriverRepository;
    private final UserRepository userRepository;

    @Autowired
    public EvalDriverService(EvalDriverRepository evalDriverRepository, UserRepository userRepository) {
        this.evalDriverRepository = evalDriverRepository;
        this.userRepository = userRepository;
    }

    public EvalDriverDTO createEvaluation(String email, EvalDriverDTO evalDriverDTO) {
        var user = userRepository.findUserByEmail(email);

        EvalDriver evalDriver = new EvalDriver(
                evalDriverDTO.stars(),
                evalDriverDTO.onTime(),
                evalDriverDTO.keptAgreement(),
                evalDriverDTO.wouldDriveAgain(),
                evalDriverDTO.comments(),
                user
        );

        evalDriverRepository.save(evalDriver);

        evalDriverDTO = createEvalDriverDTO(evalDriver);

        return evalDriverDTO;
    }

    public List<EvalDriverDTO> getEvaluationByEmail(String email) {
        var user = userRepository.findUserByEmail(email);
        List<EvalDriver> tmp =  evalDriverRepository.findByTo(user);
        List<EvalDriverDTO> dto = new ArrayList<>();
        for(EvalDriver e : tmp){
            dto.add(createEvalDriverDTO(e));
        }
        return dto;
    }

    public EvalDriver getByID(long id){
        return evalDriverRepository.findByID(id);
    }


    public EvalDriverDTO createEvalDriverDTO(EvalDriver e){
        long toid= -1;
        long fromid= -1;
        if(e.getTo() != null){
            toid = e.getTo().getId();
        }
        if(e.getFrom() != null){
            fromid = e.getFrom().getId();
        }
        return new EvalDriverDTO(e.getID(), e.getStars(), e.getOnTime(), e.getKeptAgreement(), e.getWouldDriveAgain(), e.getComments(),fromid, toid);
    }

        public void updateEval(EvalDriver e){
        evalDriverRepository.save(e);
    }
}
