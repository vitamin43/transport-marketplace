package com.kmp.cargonaut.Experience;

import com.kmp.cargonaut.Offer.Offer;
import com.kmp.cargonaut.Offer_Request.Offer_Request;
import com.kmp.cargonaut.Request.Request;
import com.kmp.cargonaut.User.User;
import com.kmp.cargonaut.User.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class OfferRequestCompletionListener {

    private final ExperienceRepository experienceRepository;
    private final UserRepository userRepository;

    @Autowired
    public OfferRequestCompletionListener(ExperienceRepository experienceRepository, UserRepository userRepository) {
        this.experienceRepository = experienceRepository;
        this.userRepository = userRepository;
    }

    public void handleCompletion(Offer_Request offerRequest) {
        User user = offerRequest.getUser();
        Experience experience = user.getExperience();

        if (experience == null) {
            return;
        }

        experience.addToDistance(offerRequest.getDistance());
        experience.addToNumberOfPassengers(offerRequest instanceof Request
                ? ((Request) offerRequest).getRequestedCapacityPeople()
                : ((Offer) offerRequest).getTakerList().size());
        experience.addToTotalWeight(offerRequest instanceof Request
                ? ((Request) offerRequest).getRequestedCapacityWeight()
                : offerRequest.getStartWeight() + ((Offer) offerRequest).getRemainingCapacityWeight());


        experienceRepository.save(experience);
    }
}
