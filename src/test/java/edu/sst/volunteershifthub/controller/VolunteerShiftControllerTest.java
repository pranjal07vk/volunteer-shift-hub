
package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.VolunteerShiftResponse;
import edu.sst.volunteershifthub.service.VolunteerShiftService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(VolunteerShiftController.class)
class VolunteerShiftControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VolunteerShiftService volunteerShiftService;

    @Test
    void createShiftReturnsCreatedStatus() throws Exception {

        String request = """
                {
                    "title": "Beach Cleanup",
                    "description": "Help clean the local beach",
                    "tags": ["Environment", "Community"],
                    "ownerId": 1
                }
                """;

        VolunteerShiftResponse response =
                new VolunteerShiftResponse(
                        1L,
                        "Beach Cleanup",
                        "Help clean the local beach",
                        List.of("Environment", "Community"),
                        1L
                );

        when(volunteerShiftService.create(any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.title").value("Beach Cleanup"))
                .andExpect(jsonPath("$.ownerId").value(1));

        verify(volunteerShiftService).create(any());
    }

    @Test
    void createShiftRejectsMissingOwnerId() throws Exception {

        String request = """
                {
                    "title": "Beach Cleanup",
                    "description": "Help clean the local beach",
                    "tags": ["Environment"]
                }
                """;

        mockMvc.perform(post("/api/listings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(request))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchShiftsByTagReturnsMatchingShifts() throws Exception {

        when(volunteerShiftService.searchByTag("Environment"))
                .thenReturn(List.of(
                        new VolunteerShiftResponse(
                                1L,
                                "Beach Cleanup",
                                "Help clean the local beach",
                                List.of("Environment"),
                                1L
                        )
                ));

        mockMvc.perform(get("/api/listings/search")
                .param("tag", "Environment"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title")
                        .value("Beach Cleanup"));
    }

    @Test
    void findShiftsByOwnerReturnsEmptyListWhenNoShiftsExist()
            throws Exception {

        when(volunteerShiftService.findByOwnerId(1L))
                .thenReturn(List.of());

        mockMvc.perform(get("/api/listings/by-owner/1"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }
}
