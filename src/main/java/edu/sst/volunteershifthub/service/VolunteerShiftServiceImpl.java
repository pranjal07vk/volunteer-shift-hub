package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class VolunteerShiftServiceImpl implements VolunteerShiftService {

    private final VolunteerShiftRepository volunteerShiftRepository;
    private final OrganizerProfileRepository organizerProfileRepository;

    public VolunteerShiftServiceImpl(
            VolunteerShiftRepository volunteerShiftRepository,
            OrganizerProfileRepository organizerProfileRepository) {

        this.volunteerShiftRepository = volunteerShiftRepository;
        this.organizerProfileRepository = organizerProfileRepository;
    }

    @Override
    public VolunteerShiftResponse create(VolunteerShiftCreateRequest request) {

        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        VolunteerShift shift = new VolunteerShift();

        shift.setTitle(request.getTitle());
        shift.setDescription(request.getDescription());
        shift.setTags(new ArrayList<>(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift savedShift = volunteerShiftRepository.save(shift);

        return convertToResponse(savedShift);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findAll() {

        List<VolunteerShift> shifts = volunteerShiftRepository.findAll();

        List<VolunteerShiftResponse> responses = new ArrayList<>();

        for (VolunteerShift shift : shifts) {
            responses.add(convertToResponse(shift));
        }

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public VolunteerShiftResponse findById(Long id) {

        VolunteerShift shift = getShiftOrThrow(id);

        return convertToResponse(shift);
    }

    @Override
    public VolunteerShiftResponse replace(
            Long id, VolunteerShiftReplaceRequest request) {

        VolunteerShift shift = getShiftOrThrow(id);

        OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());

        shift.setTitle(request.getTitle());
        shift.setDescription(request.getDescription());
        shift.setTags(new ArrayList<>(request.getTags()));
        shift.setOwner(owner);

        VolunteerShift updatedShift = volunteerShiftRepository.save(shift);

        return convertToResponse(updatedShift);
    }

    @Override
    public VolunteerShiftResponse patch(
            Long id, VolunteerShiftPatchRequest request) {

        VolunteerShift shift = getShiftOrThrow(id);

        if (request.isTitleSupplied()) {
            if (request.getTitle() == null
                    || request.getTitle().isBlank()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Title cannot be null or blank"
                );
            }

            shift.setTitle(request.getTitle());
        }

        if (request.isDescriptionSupplied()) {
            shift.setDescription(request.getDescription());
        }

        if (request.isTagsSupplied()) {
            if (request.getTags() == null
                    || request.getTags().isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Tags cannot be null or empty"
                );
            }

            for (String tag : request.getTags()) {
                if (tag == null || tag.isBlank()) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Tags cannot contain null or blank values"
                    );
                }
            }

            shift.setTags(new ArrayList<>(request.getTags()));
        }

        if (request.isOwnerIdSupplied()) {
            if (request.getOwnerId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Owner ID cannot be null"
                );
            }

            OrganizerProfile owner = getOwnerOrThrow(request.getOwnerId());
            shift.setOwner(owner);
        }

        VolunteerShift updatedShift = volunteerShiftRepository.save(shift);

        return convertToResponse(updatedShift);
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> searchByTag(String tag) {

        List<VolunteerShift> shifts =
                volunteerShiftRepository.findDistinctByTag(tag);

        List<VolunteerShiftResponse> responses = new ArrayList<>();

        for (VolunteerShift shift : shifts) {
            responses.add(convertToResponse(shift));
        }

        return responses;
    }

    @Override
    @Transactional(readOnly = true)
    public List<VolunteerShiftResponse> findByOwnerId(Long ownerId) {

        getOwnerOrThrow(ownerId);

        List<VolunteerShift> shifts =
                volunteerShiftRepository.findByOwner_Id(ownerId);

        List<VolunteerShiftResponse> responses = new ArrayList<>();

        for (VolunteerShift shift : shifts) {
            responses.add(convertToResponse(shift));
        }

        return responses;
    }

    private VolunteerShift getShiftOrThrow(Long id) {

        return volunteerShiftRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Volunteer shift not found with id: " + id
                ));
    }

    private OrganizerProfile getOwnerOrThrow(Long ownerId) {

        return organizerProfileRepository.findById(ownerId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Organizer profile not found with id: " + ownerId
                ));
    }

    private VolunteerShiftResponse convertToResponse(VolunteerShift shift) {

        return new VolunteerShiftResponse(
                shift.getId(),
                shift.getTitle(),
                shift.getDescription(),
                new ArrayList<>(shift.getTags()),
                shift.getOwner().getId()
        );
    }
}