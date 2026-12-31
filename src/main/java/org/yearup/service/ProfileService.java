package org.yearup.service;

import org.springframework.stereotype.Service;
import org.yearup.models.Profile;
import org.yearup.repository.ProfileRepository;

@Service
public class ProfileService
{
    private final ProfileRepository profileRepository;

    public ProfileService(ProfileRepository profileRepository)
    {
        this.profileRepository = profileRepository;
    }

    public Profile create(Profile profile)
    {
        return profileRepository.save(profile);
    }

    public Profile getByUserId(int userId) {
        return profileRepository.findById(userId).orElse(null);
    }

    // Essentially the same as every update method before
    public Profile update(int userId, Profile profile) {
        // Get the old profile
        Profile existing = getByUserId(userId);

        if (existing == null) {
            return null;
        }

        // Update the old profile using the new profile that was passed in
        existing.setFirstName(profile.getFirstName());
        existing.setLastName(profile.getLastName());
        existing.setPhone(profile.getPhone());
        existing.setEmail(profile.getEmail());
        existing.setAddress(profile.getAddress());
        existing.setCity(profile.getCity());
        existing.setState(profile.getState());
        existing.setZip(profile.getZip());

        // Save and return the updated profile
        return profileRepository.save(existing);
    }
}
