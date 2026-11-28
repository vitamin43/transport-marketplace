package com.kmp.cargonaut.Location;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface LocationRepository extends JpaRepository< Location , Long> {
    
    Location findLocationByID(long id);

    List<Location> findLocationByCountry(String country);
    List<Location> findLocationByStaate(String staate);
    List<Location> findLocationByAdress(String adress);
    List<Location> findLocationByPlz(String plz);


}
