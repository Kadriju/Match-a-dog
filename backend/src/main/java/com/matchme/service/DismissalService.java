package com.matchme.service;

import com.matchme.entity.Dismissal;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.DismissalRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class DismissalService {

    private final AppUserRepository users;
    private final DismissalRepository dismissals;

    public DismissalService(AppUserRepository users, DismissalRepository dismissals) {
        this.users = users;
        this.dismissals = dismissals;
    }

    // Not @Transactional on purpose: if two identical requests arrive at once, the
    // unique constraint stops the second one and we just treat it as "already dismissed".
    public void dismiss(Long userId, Long targetId) {
        if (userId.equals(targetId)) {
            throw new ValidationException("userId", "You cannot dismiss yourself");
        }
        if (!users.existsById(targetId)) {
            throw new NotFoundException();
        }
        if (dismissals.existsByAppUserIdAndDismissedUserId(userId, targetId)) {
            return;
        }
        Dismissal dismissal = new Dismissal();
        dismissal.setAppUserId(userId);
        dismissal.setDismissedUserId(targetId);
        try {
            dismissals.saveAndFlush(dismissal);
        } catch (DataIntegrityViolationException e) {
            // already dismissed by a parallel request: fine
        }
    }
}