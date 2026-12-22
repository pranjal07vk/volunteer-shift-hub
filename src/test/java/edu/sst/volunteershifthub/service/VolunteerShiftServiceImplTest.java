
package edu.sst.volunteershifthub.service;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.entity.OrganizerProfile;
import edu.sst.volunteershifthub.entity.VolunteerShift;
import edu.sst.volunteershifthub.repository.OrganizerProfileRepository;
import edu.sst.volunteershifthub.repository.VolunteerShiftRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VolunteerShiftServiceImplTest {

    @Mock
    private VolunteerShiftRepository shiftRepository;

    @Mock
    private OrganizerProfileRepository organizerRepository;

    @InjectMocks
    private VolunteerShiftServiceImpl service;

    private OrganizerProfile owner;
    private VolunteerShift shift;

    @BeforeEach
    void setUp() {

        owner = new OrganizerProfile();
        owner.setId(1L);
        owner.setOrganizationName("Helping Hands");
        owner.setEmail("help@hands.org");

        shift = new VolunteerShift();
        shift.setId(10L);
        shift.setTitle("Teach Children");
        shift.setDescription("Teach basic mathematics");
        shift.setTags(new ArrayList<>(List.of("Education", "Teaching")));
        shift.setOwner(owner);
    }

    @Test
    void createShouldSaveAndReturnVolunteerShift() {

        VolunteerShiftCreateRequest request =
                new VolunteerShiftCreateRequest();

        request.setTitle("Teach Children");
        request.setDescription("Teach basic mathematics");
        request.setTags(List.of("Education", "Teaching"));
        request.setOwnerId(1L);

        when(organizerRepository.findById(1L))
                .thenReturn(Optional.of(owner));

        when(shiftRepository.save(any(VolunteerShift.class)))
                .thenAnswer(invocation -> {
                    VolunteerShift saved = invocation.getArgument(0);
                    saved.setId(10L);
                    return saved;
                });

        VolunteerShiftResponse response = service.create(request);

        assertEquals(10L, response.getId());
        assertEquals("Teach Children", response.getTitle());
        assertEquals("Teach basic mathematics", response.getDescription());
        assertEquals(List.of("Education", "Teaching"), response.getTags());
        assertEquals(1L, response.getOwnerId());

        verify(shiftRepository).save(any(VolunteerShift.class));
    }

    @Test
    void createShouldRejectMissingOwner() {

        VolunteerShiftCreateRequest request =
                new VolunteerShiftCreateRequest();

        request.setOwnerId(99L);

        when(organizerRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.create(request)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(shiftRepository, never()).save(any(VolunteerShift.class));
    }

    @Test
    void patchShouldChangeOnlySuppliedFields() {

        VolunteerShiftPatchRequest request =
                new VolunteerShiftPatchRequest();

        request.setTitle("Updated Teaching Shift");

        when(shiftRepository.findById(10L))
                .thenReturn(Optional.of(shift));

        when(shiftRepository.save(any(VolunteerShift.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        VolunteerShiftResponse response = service.patch(10L, request);

        assertEquals("Updated Teaching Shift", response.getTitle());

        // Fields not supplied must remain unchanged.
        assertEquals("Teach basic mathematics", response.getDescription());
        assertEquals(List.of("Education", "Teaching"), response.getTags());
        assertEquals(1L, response.getOwnerId());
    }

    @Test
    void patchShouldRejectBlankTag() {

        VolunteerShiftPatchRequest request =
                new VolunteerShiftPatchRequest();

        request.setTags(List.of("Education", " "));

        when(shiftRepository.findById(10L))
                .thenReturn(Optional.of(shift));

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.patch(10L, request)
        );

        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());

        verify(shiftRepository, never()).save(any(VolunteerShift.class));
    }

    @Test
    void findByOwnerIdShouldReturnEmptyListWhenOwnerHasNoShifts() {

        when(organizerRepository.findById(1L))
                .thenReturn(Optional.of(owner));

        when(shiftRepository.findByOwner_Id(1L))
                .thenReturn(List.of());

        List<VolunteerShiftResponse> responses =
                service.findByOwnerId(1L);

        assertTrue(responses.isEmpty());
    }

    @Test
    void findByOwnerIdShouldReturn404WhenOwnerDoesNotExist() {

        when(organizerRepository.findById(99L))
                .thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> service.findByOwnerId(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());

        verify(shiftRepository, never()).findByOwner_Id(99L);
    }
}
