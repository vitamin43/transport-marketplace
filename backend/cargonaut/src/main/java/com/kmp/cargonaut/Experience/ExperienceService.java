package com.kmp.cargonaut.Experience;

import com.kmp.cargonaut.User.User;
import com.kmp.cargonaut.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ExperienceService {

    private final ExperienceRepository experienceRepository;
    private final UserRepository userRepository;

    @Autowired
    public ExperienceService(ExperienceRepository experienceRepository, UserRepository userRepository) {
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
    }

    public ExperienceDTO initalizeExperience(String email, InitializeExperienceDTO dto) {
        User user = userRepository.findUserByEmail(email);

        Experience experience = new Experience(user);
        experience.setSmoker(dto.smoker());
        experience.setLanguages(dto.languages());

        experienceRepository.save(experience);
        return createExperienceDTO(experience);
    }

    public ExperienceDTO updateExperience(String email, ExperienceDTO experienceDTO) {
        User user = userRepository.findUserByEmail(email);
        Experience experience = user.getExperience();

        experience.setSmoker(experienceDTO.smoker());
        experience.setLanguages(experienceDTO.languages());
        experience.addToNumberOfPassengers(experienceDTO.numberOfPassengers());
        experience.addToTotalWeight(experienceDTO.totalWeight());
        experience.addToDistance(experienceDTO.distance());
        if (experienceDTO.other() != null && !experienceDTO.other().isEmpty()) {
            experience.addToOther(experienceDTO.other());
        }

        experienceRepository.save(experience);
        return createExperienceDTO(experience);
    }

    public ExperienceDTO getExperience(String email) {
        User user = userRepository.findUserByEmail(email);
        Experience experience = user.getExperience();
        return createExperienceDTO(experience);
    }

    public List<ExperienceDTO> getExperienceByEmail(String email) {
        User user = userRepository.findUserByEmail(email);
        List<Experience> experiences = experienceRepository.findByUser(user);
        List<ExperienceDTO> experienceDTOs = new ArrayList<>();

        for (Experience experience : experiences) {
            experienceDTOs.add(createExperienceDTO(experience));
        }

        return experienceDTOs;
    }

    private ExperienceDTO createExperienceDTO(Experience experience) {
        return new ExperienceDTO(
                experience.getNumberOfPassengers(),
                experience.getTotalWeight(),
                experience.getDistance(),
                experience.getLanguages(),
                experience.getSmoker(),
                experience.getOther()
        );
    }
}
