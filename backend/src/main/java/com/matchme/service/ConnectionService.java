package com.matchme.service;

import com.matchme.entity.AppUser;
import com.matchme.entity.Connection;
import com.matchme.entity.Dismissal;
import com.matchme.enums.Role;
import com.matchme.exception.AlreadyExistsException;
import com.matchme.exception.NotFoundException;
import com.matchme.exception.ValidationException;
import com.matchme.repository.AppUserRepository;
import com.matchme.repository.ConnectionRepository;
import com.matchme.repository.DismissalRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConnectionService {

    private final AppUserRepository users;
    private final ConnectionRepository connections;
    private final DismissalRepository dismissals;
    private final VisibilityService visibilityService;

    public ConnectionService(AppUserRepository users, ConnectionRepository connections,
                             DismissalRepository dismissals, VisibilityService visibilityService) {
        this.users = users;
        this.connections = connections;
        this.dismissals = dismissals;
        this.visibilityService = visibilityService;
    }

    /** Ids of connected users, most recently connected first. */
    @Transactional(readOnly = true)
    public List<Long> connectedIds(Long userId) {
        return connections.findAcceptedOf(userId).stream()
                .map(c -> otherSide(c, userId))
                .toList();
    }

    /** Ids of the users who sent the caller a request, newest first. */
    @Transactional(readOnly = true)
    public List<Long> incomingRequestIds(Long userId) {
        return connections.findByReceiverIdAndStatusOrderByDateCreatedDesc(userId, Connection.PENDING).stream()
                .map(Connection::getRequesterId)
                .toList();
    }

    @Transactional
    public void sendRequest(Long callerId, Long targetId) {
        if (callerId.equals(targetId)) {
            throw new ValidationException("userId", "You cannot send a request to yourself");
        }
        // 404 for an unknown user and for one the caller may not see (the same answer)
        visibilityService.requireVisible(callerId, targetId);
        AppUser target = users.findById(targetId).orElseThrow(NotFoundException::new);
        AppUser caller = users.findById(callerId).orElseThrow(NotFoundException::new);

        // connections are only between an adopter and a dog
        if (Role.ADOPTER.getValue().equals(caller.getRole()) == Role.ADOPTER.getValue().equals(target.getRole())) {
            throw new NotFoundException();
        }
        // 409: a request or a connection already exists, in either direction
        if (connections.findBetween(callerId, targetId).isPresent()) {
            throw new AlreadyExistsException("A request already exists");
        }

        Connection connection = new Connection();
        connection.setRequesterId(callerId);
        connection.setReceiverId(targetId);
        connection.setStatus(Connection.PENDING);
        connections.save(connection);
    }

    @Transactional
    public void accept(Long callerId, Long requesterId) {
        Connection connection = pendingFrom(requesterId, callerId);
        connection.setStatus(Connection.ACCEPTED);
        connections.save(connection);
    }

    @Transactional
    public void reject(Long callerId, Long requesterId) {
        Connection connection = pendingFrom(requesterId, callerId);
        connections.delete(connection);
        dismissBothWays(callerId, requesterId);
    }

    @Transactional
    public void disconnect(Long callerId, Long otherId) {
        Optional<Connection> connection = connections.findBetween(callerId, otherId)
                .filter(c -> Connection.ACCEPTED.equals(c.getStatus()));
        if (connection.isEmpty()) {
            throw new NotFoundException();
        }
        connections.delete(connection.get());
        dismissBothWays(callerId, otherId);
    }

    // The pending request that `requesterId` sent to `receiverId`, or 404.
    private Connection pendingFrom(Long requesterId, Long receiverId) {
        return connections.findByRequesterIdAndReceiverIdAndStatus(requesterId, receiverId, Connection.PENDING)
                .orElseThrow(NotFoundException::new);
    }

    private void dismissBothWays(Long a, Long b) {
        dismiss(a, b);
        dismiss(b, a);
    }

    private void dismiss(Long userId, Long targetId) {
        if (!dismissals.existsByAppUserIdAndDismissedUserId(userId, targetId)) {
            Dismissal dismissal = new Dismissal();
            dismissal.setAppUserId(userId);
            dismissal.setDismissedUserId(targetId);
            dismissals.save(dismissal);
        }
    }

    private static Long otherSide(Connection c, Long userId) {
        return c.getRequesterId().equals(userId) ? c.getReceiverId() : c.getRequesterId();
    }
}