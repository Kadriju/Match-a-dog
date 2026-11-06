package com.matchme.service;

import com.matchme.exception.NotFoundException;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.ConnectionRepository;
import com.matchme.rules.SchoolRules;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Decides who may see whom. The rule itself is in SchoolRules; this class only
 * collects the facts from the database.
 */
@Service
public class VisibilityService {

    private final AppUserRepository users;
    private final ConnectionRepository connections;
    private final RecommendationService recommendationService;

    public VisibilityService(AppUserRepository users, ConnectionRepository connections,
                             RecommendationService recommendationService) {
        this.users = users;
        this.connections = connections;
        this.recommendationService = recommendationService;
    }

    @Transactional(readOnly = true)
    public boolean canSee(Long callerId, Long targetId) {
        if (!users.existsById(targetId)) {
            return false;
        }
        boolean own = callerId.equals(targetId);
        boolean connectedOrRequested = !own && connections.findBetween(callerId, targetId).isPresent();
        // the (more expensive) recommendation list is only built when nothing else allows it
        boolean recommended = !own && !connectedOrRequested
                && recommendationService.recommend(callerId).contains(targetId);
        return SchoolRules.canSeeProfile(own, recommended, connectedOrRequested);
    }

    /** Throws 404 when the target does not exist or may not be seen: the two look the same. */
    public void requireVisible(Long callerId, Long targetId) {
        if (!canSee(callerId, targetId)) {
            throw new NotFoundException();
        }
    }
}