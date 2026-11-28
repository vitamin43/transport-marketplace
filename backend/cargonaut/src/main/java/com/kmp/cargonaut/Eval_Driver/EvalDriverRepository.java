package com.kmp.cargonaut.Eval_Driver;

import com.kmp.cargonaut.Eval_Passenger.EvalPassenger;
import com.kmp.cargonaut.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvalDriverRepository extends JpaRepository<EvalDriver, Long> {
    EvalDriver findByID(long id);
    List<EvalDriver> findByFrom(User user);
    List<EvalDriver> findByTo(User user);
}
