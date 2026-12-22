package edu.sst.volunteershifthub.dto;

import java.util.List;

public class VolunteerShiftPatchRequest {

    private String title;
    private boolean titleSupplied;

    private String description;
    private boolean descriptionSupplied;

    private List<String> tags;
    private boolean tagsSupplied;

    private Long ownerId;
    private boolean ownerIdSupplied;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
        this.titleSupplied = true;
    }

    public boolean isTitleSupplied() {
        return titleSupplied;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
        this.descriptionSupplied = true;
    }

    public boolean isDescriptionSupplied() {
        return descriptionSupplied;
    }

    public List<String> getTags() {
        return tags;
    }

    public void setTags(List<String> tags) {
        this.tags = tags;
        this.tagsSupplied = true;
    }

    public boolean isTagsSupplied() {
        return tagsSupplied;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public void setOwnerId(Long ownerId) {
        this.ownerId = ownerId;
        this.ownerIdSupplied = true;
    }

    public boolean isOwnerIdSupplied() {
        return ownerIdSupplied;
    }
}