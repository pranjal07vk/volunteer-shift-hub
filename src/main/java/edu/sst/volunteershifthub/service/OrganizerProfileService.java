package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileReplaceRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;

import java.util.List;

public interface OrganizerProfileService {

    OrganizerProfileResponse create(OrganizerProfileCreateRequest request);

    List<OrganizerProfileResponse> findAll();

    OrganizerProfileResponse findById(Long id);

    OrganizerProfileResponse replace(Long id,
                                     OrganizerProfileReplaceRequest request);

    OrganizerProfileResponse patch(Long id,
                                   OrganizerProfilePatchRequest request);

    List<OrganizerProfileResponse> searchByTag(String tag);
}