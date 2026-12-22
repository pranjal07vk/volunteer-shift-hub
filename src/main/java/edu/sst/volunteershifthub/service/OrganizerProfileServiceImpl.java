package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Validator;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class OrganizerProfileServiceImpl implements OrganizerProfileService {

    private final OrganizerProfileRepository organizerProfileRepository;

    public OrganizerProfileServiceImpl(
            OrganizerProfileRepository organizerProfileRepository,
            Validator validator) {
        this.organizerProfileRepository = organizerProfileRepository;
        this.validator = validator;
    }

    @Override
    public OrganizerProfileResponse create(OrganizerProfileCreateRequest request) {

        checkDuplicateEmail(request.getEmail(), null);

        OrganizerProfile profile = new OrganizerProfile();

        profile.setOrganizationName(request.getOrganizationName());
        profile.setEmail(request.getEmail());
        profile.setMission(request.getMission());
        profile.setCauses(new ArrayList<>(request.getCauses()));

        OrganizerProfile savedProfile =
                organizerProfileRepository.save(profile);

        return convertToResponse(savedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> findAll() {

        List<OrganizerProfile> profiles =
                organizerProfileRepository.findAll();

        List<OrganizerProfileResponse> responses = new ArrayList<>();

        for (OrganizerProfile profile : profiles) {
            responses.add(convertToResponse(profile));
        }

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public OrganizerProfileResponse findById(Long id) {

        OrganizerProfile profile = getProfileOrThrow(id);

        return convertToResponse(profile);
    }

    @Override
    public OrganizerProfileResponse replace(
            Long id, OrganizerProfileReplaceRequest request) {

        OrganizerProfile profile = getProfileOrThrow(id);

        checkDuplicateEmail(request.getEmail(), id);

        profile.setOrganizationName(request.getOrganizationName());
        profile.setEmail(request.getEmail());
        profile.setMission(request.getMission());
        profile.setCauses(new ArrayList<>(request.getCauses()));

        OrganizerProfile updatedProfile =
                organizerProfileRepository.save(profile);

        return convertToResponse(updatedProfile);
    }

    @Override
    public OrganizerProfileResponse patch(
            Long id, OrganizerProfilePatchRequest request) {

        OrganizerProfile profile = getProfileOrThrow(id);

        if (request.isOrganizationNameSupplied()) {
            if (request.getOrganizationName() == null
                    || request.getOrganizationName().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Organization name cannot be null or blank"
                );
            }

            profile.setOrganizationName(request.getOrganizationName());
        }

        if (request.isEmailSupplied()) {
            if (request.getEmail() == null
                    || request.getEmail().isBlank()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Email cannot be null or blank"
                );
            }

            if (!validator.validateProperty(request, "email").isEmpty()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid email format"
                );
            }

            checkDuplicateEmail(request.getEmail(), id);
            profile.setEmail(request.getEmail());
        }

        if (request.isMissionSupplied()) {
            profile.setMission(request.getMission());
        }

        if (request.isCausesSupplied()) {
            if (request.getCauses() == null || request.getCauses().isEmpty()) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Causes cannot be null or empty"
                );
            }

            for (String cause : request.getCauses()) {
                if (cause == null || cause.isBlank()) {
                    throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Causes cannot contain null or blank values"
                    );
                }
            }

            profile.setCauses(new ArrayList<>(request.getCauses()));
        }

        OrganizerProfile updatedProfile =
                organizerProfileRepository.save(profile);

        return convertToResponse(updatedProfile);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrganizerProfileResponse> searchByTag(String tag) {

        List<OrganizerProfile> profiles =
                organizerProfileRepository.findDistinctByTag(tag);

        List<OrganizerProfileResponse> responses = new ArrayList<>();

        for (OrganizerProfile profile : profiles) {
            responses.add(convertToResponse(profile));
        }

        return responses;
    }

    private OrganizerProfile getProfileOrThrow(Long id) {

        return organizerProfileRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + id
                ));
    }

    private void checkDuplicateEmail(String email, Long currentProfileId) {

        organizerProfileRepository.findByEmailIgnoreCase(email)
                .ifPresent(existingProfile -> {
                    if (!existingProfile.getId().equals(currentProfileId)) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "An organizer profile with this email already exists"
                        );
                    }
                });
    }

    private OrganizerProfileResponse convertToResponse(
            OrganizerProfile profile) {

        return new OrganizerProfileResponse(
                profile.getId(),
                profile.getOrganizationName(),
                profile.getEmail(),
                profile.getMission(),
                new ArrayList<>(profile.getCauses())
        );
    }

    private final Validator validator;
}