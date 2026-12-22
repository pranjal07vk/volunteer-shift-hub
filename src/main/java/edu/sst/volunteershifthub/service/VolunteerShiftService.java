package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;

import java.util.List;

public interface VolunteerShiftService {

    VolunteerShiftResponse create(VolunteerShiftCreateRequest request);

    List<VolunteerShiftResponse> findAll();

    VolunteerShiftResponse findById(Long id);

    VolunteerShiftResponse replace(Long id,
                                   VolunteerShiftReplaceRequest request);

    VolunteerShiftResponse patch(Long id,
                                 VolunteerShiftPatchRequest request);

    List<VolunteerShiftResponse> searchByTag(String tag);

    List<VolunteerShiftResponse> findByOwnerId(Long ownerId);
}