package com.kmp.cargonaut.Eval_Passenger;

import com.kmp.cargonaut.User.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EvalPassengerRepository extends JpaRepository<EvalPassenger, Long> {
    EvalPassenger findByID(long id);
    List<EvalPassenger> findByFrom(User user);
    List<EvalPassenger> findByTo(User user);
}
