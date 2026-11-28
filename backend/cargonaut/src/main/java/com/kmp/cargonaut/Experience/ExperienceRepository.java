package com.kmp.cargonaut.Experience;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import com.kmp.cargonaut.User.User;
import java.util.List;

@Repository
public interface ExperienceRepository extends JpaRepository< Experience , Long> {
    List<Experience> findByUser(User user);

}
