package org.yearup.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.yearup.models.Profile;
import org.yearup.models.User;
import org.yearup.service.ProfileService;
import org.yearup.service.UserService;

import java.security.Principal;

@RestController
@RequestMapping("profile")
@CrossOrigin
@PreAuthorize("isAuthenticated()")
public class ProfileController
{
    private final ProfileService profileService;
    private final UserService userService;

    public ProfileController(ProfileService profileService, UserService userService) {
        this.profileService = profileService;
        this.userService = userService;
    }

    @GetMapping
    public Profile getProfile(Principal principal) {

        // Finding the current user
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        // If user is null, they are not authorized
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // Checking if a profile is found
        Profile profile = profileService.getByUserId(user.getId());
        if (profile == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        // Returning a profile if one is found
        return profile;
    }
    // No create because the register method creates a profile

    // No path because when the user is authenticated and can only update their own profile
    @PutMapping
    public Profile updateProfile(@RequestBody Profile profile, Principal principal) {
        // Getting the current user
        String userName = principal.getName();
        User user = userService.getByUserName(userName);

        if (user == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED);
        }

        // Updating the profile
        Profile updated = profileService.update(user.getId(), profile);

        if (updated == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }

        // returning the updated profile
        return updated;
    }
}
