
package edu.sst.volunteershifthub.controller;

import edu.sst.volunteershifthub.dto.OrganizerProfileCreateRequest;
import edu.sst.volunteershifthub.dto.OrganizerProfileResponse;
import edu.sst.volunteershifthub.service.OrganizerProfileService;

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

@WebMvcTest(OrganizerProfileController.class)
class OrganizerProfileControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OrganizerProfileService organizerProfileService;

    @Test
    void createProfileReturnsCreatedStatus() throws Exception {

        OrganizerProfileCreateRequest request =
                new OrganizerProfileCreateRequest();

        request.setOrganizationName("Helping Hands");
        request.setEmail("help@hands.org");
        request.setMission("Supporting communities");
        request.setCauses(List.of("Education", "Environment"));

        OrganizerProfileResponse response =
                new OrganizerProfileResponse(
                        1L,
                        "Helping Hands",
                        "help@hands.org",
                        "Supporting communities",
                        List.of("Education", "Environment")
                );

        when(organizerProfileService.create(any(
                OrganizerProfileCreateRequest.class)))
                .thenReturn(response);

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                        "organizationName": "Helping Hands",
                        "email": "help@hands.org",
                        "mission": "Supporting communities",
                        "causes": ["Education", "Environment"]
                    }
                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.organizationName")
                        .value("Helping Hands"));

        verify(organizerProfileService).create(any(
                OrganizerProfileCreateRequest.class));
    }

    @Test
    void createProfileRejectsInvalidEmail() throws Exception {

        String invalidRequest = """
                {
                    "organizationName": "Helping Hands",
                    "email": "not-an-email",
                    "mission": "Supporting communities",
                    "causes": ["Education"]
                }
                """;

        mockMvc.perform(post("/api/profiles")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidRequest))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllProfilesReturnsOkStatus() throws Exception {

        when(organizerProfileService.findAll())
                .thenReturn(List.of(
                        new OrganizerProfileResponse(
                                1L,
                                "Helping Hands",
                                "help@hands.org",
                                "Supporting communities",
                                List.of("Education")
                        )
                ));

        mockMvc.perform(get("/api/profiles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].email")
                        .value("help@hands.org"));
    }

    @Test
    void searchProfilesByTagReturnsMatchingProfiles() throws Exception {

        when(organizerProfileService.searchByTag("Education"))
                .thenReturn(List.of(
                        new OrganizerProfileResponse(
                                1L,
                                "Helping Hands",
                                "help@hands.org",
                                "Supporting communities",
                                List.of("Education")
                        )
                ));

        mockMvc.perform(get("/api/profiles/search")
                .param("tag", "Education"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].organizationName")
                        .value("Helping Hands"));
    }
}
