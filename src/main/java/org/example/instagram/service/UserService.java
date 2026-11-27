package org.example.instagram.service;

import org.example.instagram.model.User;
import org.example.instagram.model.UserSummary;
import org.example.instagram.repository.UserRepository;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Follow graph operations and user discovery.
 */
public class UserService {

    private final UserRepository users;

    public UserService(UserRepository users) {
        this.users = users;
    }

    public void follow(String viewer, String target) {
        requireDifferent(viewer, target);
        users.follow(viewer, target);
    }

    public void unfollow(String viewer, String target) {
        requireDifferent(viewer, target);
        users.unfollow(viewer, target);
    }

    /** Every other user, alphabetically, flagged with whether the viewer follows them. */
    public List<UserSummary> discover(String viewer) {
        Set<String> followed = new HashSet<>(users.findFollowing(viewer));
        return users.findAllExcept(viewer).stream()
                .map(User::username)
                .map(name -> new UserSummary(name, followed.contains(name)))
                .toList();
    }

    public List<String> followersOf(String username) {
        return users.findFollowers(username);
    }

    public List<String> followingOf(String username) {
        return users.findFollowing(username);
    }

    private static void requireDifferent(String viewer, String target) {
        if (viewer.equals(target)) {
            throw new IllegalArgumentException("You cannot follow yourself");
        }
    }
}
