
package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftCreateRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftPatchRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftReplaceRequest;
import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/listings")
public class VolunteerShiftController {

    private final VolunteerShiftService volunteerShiftService;

    public VolunteerShiftController(
            VolunteerShiftService volunteerShiftService) {
        this.volunteerShiftService = volunteerShiftService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VolunteerShiftResponse create(
            @Valid @RequestBody VolunteerShiftCreateRequest request) {
        return volunteerShiftService.create(request);
    }

    @GetMapping
    public List<VolunteerShiftResponse> findAll() {
        return volunteerShiftService.findAll();
    }

    @GetMapping("/{id}")
    public VolunteerShiftResponse findById(@PathVariable Long id) {
        return volunteerShiftService.findById(id);
    }

    @PutMapping("/{id}")
    public VolunteerShiftResponse replace(
            @PathVariable Long id,
            @Valid @RequestBody VolunteerShiftReplaceRequest request) {
        return volunteerShiftService.replace(id, request);
    }

    @PatchMapping("/{id}")
    public VolunteerShiftResponse patch(
            @PathVariable Long id,
            @RequestBody VolunteerShiftPatchRequest request) {
        return volunteerShiftService.patch(id, request);
    }

    @GetMapping("/search")
    public List<VolunteerShiftResponse> searchByTag(
            @RequestParam String tag) {
        return volunteerShiftService.searchByTag(tag);
    }

    @GetMapping("/by-owner/{ownerId}")
    public List<VolunteerShiftResponse> findByOwnerId(
            @PathVariable Long ownerId) {
        return volunteerShiftService.findByOwnerId(ownerId);
    }
}
