
package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfilePatchRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;

import jakarta.validation.Validator;
import jakarta.validation.Validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrganizerProfileServiceImplTest {

    @Mock
    private OrganizerProfileRepository repository;

    private Validator validator;

    private OrganizerProfileServiceImpl service;

    private OrganizerProfile profile;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
        service = new OrganizerProfileServiceImpl(repository, validator);
        profile = new OrganizerProfile();
        profile.setId(1L);
        profile.setOrganizationName("Helping Hands");
        profile.setEmail("help@hands.org");
        profile.setMission("Supporting communities");
        profile.setCauses(new ArrayList<>(List.of("Education", "Health")));
    }

    @Test
    void createShouldSaveAndReturnOrganizerProfile() {

        OrganizerProfileCreateRequest request =
                new OrganizerProfileCreateRequest();

        request.setOrganizationName("Helping Hands");
        request.setEmail("help@hands.org");
        request.setMission("Supporting communities");
        request.setCauses(List.of("Education", "Health"));

        when(repository.findByEmailIgnoreCase("help@hands.org"))
                .thenReturn(Optional.empty());

        when(repository.save(any(OrganizerProfile.class)))
                .thenAnswer(invocation -> {
                    OrganizerProfile saved = invocation.getArgument(0);
                    saved.setId(1L);
                    return saved;
                });

        OrganizerProfileResponse response = service.create(request);

        assertEquals(1L, response.getId());
        assertEquals("Helping Hands", response.getOrganizationName());
        assertEquals("help@hands.org", response.getEmail());
        assertEquals(List.of("Education", "Health"), response.getCauses());

        verify(repository).save(any(OrganizerProfile.class));
    }

    @Test
    void createShouldRejectDuplicateEmail() {

        OrganizerProfileCreateRequest request =
                new OrganizerProfileCreateRequest();

        request.setEmail("help@hands.org");

        when(repository.findByEmailIgnoreCase("help@hands.org"))
                .thenReturn(Optional.of(profile));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(request)
        );

        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());

        verify(repository, never()).save(any(OrganizerProfile.class));
    }

    @Test
    void findByIdShouldReturn404WhenProfileDoesNotExist() {

        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
    }

    @Test
    void patchShouldChangeOnlySuppliedFields() {

        OrganizerProfilePatchRequest request =
                new OrganizerProfilePatchRequest();

        request.setOrganizationName("New Helping Hands");

        when(repository.findById(1L))
                .thenReturn(Optional.of(profile));

        when(repository.save(any(OrganizerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrganizerProfileResponse response = service.patch(1L, request);

        assertEquals("New Helping Hands", response.getOrganizationName());

        // These fields were not supplied, so they must remain unchanged.
        assertEquals("help@hands.org", response.getEmail());
        assertEquals("Supporting communities", response.getMission());
        assertEquals(List.of("Education", "Health"), response.getCauses());
    }

    @Test
    void patchShouldAllowMissionToBeCleared() {

        OrganizerProfilePatchRequest request =
                new OrganizerProfilePatchRequest();

        request.setMission(null);

        when(repository.findById(1L))
                .thenReturn(Optional.of(profile));

        when(repository.save(any(OrganizerProfile.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        OrganizerProfileResponse response = service.patch(1L, request);

        assertNull(response.getMission());
    }

    @Test
    void patchShouldRejectInvalidEmail() {

        OrganizerProfilePatchRequest request =
                new OrganizerProfilePatchRequest();

        request.setEmail("not-an-email");

        when(repository.findById(1L))
                .thenReturn(Optional.of(profile));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.patch(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(repository, never()).save(any(OrganizerProfile.class));
    }

    @Test
    void patchShouldRejectBlankCause() {

        OrganizerProfilePatchRequest request =
                new OrganizerProfilePatchRequest();

        request.setCauses(List.of("Education", " "));

        when(repository.findById(1L))
                .thenReturn(Optional.of(profile));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.patch(1L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(repository, never()).save(any(OrganizerProfile.class));
    }
}
