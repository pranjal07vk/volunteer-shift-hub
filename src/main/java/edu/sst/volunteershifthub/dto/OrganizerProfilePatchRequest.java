package edu.sst.volunteershifthub.dto;

import java.util.List;
import jakarta.validation.constraints.Email;

public class OrganizerProfilePatchRequest {

    private String organizationName;
    private boolean organizationNameSupplied;

    @Email
    private String email;
    private boolean emailSupplied;

    private String mission;
    private boolean missionSupplied;

    private List<String> causes;
    private boolean causesSupplied;

    public String getOrganizationName() {
        return organizationName;
    }

    public void setOrganizationName(String organizationName) {
        this.organizationName = organizationName;
        this.organizationNameSupplied = true;
    }

    public boolean isOrganizationNameSupplied() {
        return organizationNameSupplied;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
        this.emailSupplied = true;
    }

    public boolean isEmailSupplied() {
        return emailSupplied;
    }

    public String getMission() {
        return mission;
    }

    public void setMission(String mission) {
        this.mission = mission;
        this.missionSupplied = true;
    }

    public boolean isMissionSupplied() {
        return missionSupplied;
    }

    public List<String> getCauses() {
        return causes;
    }

    public void setCauses(List<String> causes) {
        this.causes = causes;
        this.causesSupplied = true;
    }

    public boolean isCausesSupplied() {
        return causesSupplied;
    }
}