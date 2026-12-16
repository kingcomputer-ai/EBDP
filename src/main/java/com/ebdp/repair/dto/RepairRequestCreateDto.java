package com.ebdp.repair.dto;

import com.ebdp.repair.entity.enums.ServiceMode;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDateTime;

/**
 * Form data for submitting a new repair request.
 */
public class RepairRequestCreateDto {

    @NotNull(message = "{validation.repair.category}")
    private Long categoryId;

    private Long technicianId;

    @NotNull(message = "{validation.repair.mode}")
    private ServiceMode serviceMode;

    private String serviceLocation;

    private Long selectedWorkshopTechnicianId;

    private String problemTitle;

    @NotBlank(message = "{validation.repair.description}")
    @Size(min = 10, max = 1000, message = "{validation.repair.description.size}")
    private String description;

    @NotNull(message = "{validation.repair.datetime}")
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime preferredDatetime;

    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }

    public Long getTechnicianId() { return technicianId; }
    public void setTechnicianId(Long technicianId) { this.technicianId = technicianId; }

    public ServiceMode getServiceMode() { return serviceMode; }
    public void setServiceMode(ServiceMode serviceMode) { this.serviceMode = serviceMode; }

    public String getServiceLocation() { return serviceLocation; }
    public void setServiceLocation(String serviceLocation) { this.serviceLocation = serviceLocation; }

    public Long getSelectedWorkshopTechnicianId() { return selectedWorkshopTechnicianId; }
    public void setSelectedWorkshopTechnicianId(Long selectedWorkshopTechnicianId) { this.selectedWorkshopTechnicianId = selectedWorkshopTechnicianId; }

    public String getProblemTitle() { return problemTitle; }
    public void setProblemTitle(String problemTitle) { this.problemTitle = problemTitle; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getPreferredDatetime() { return preferredDatetime; }
    public void setPreferredDatetime(LocalDateTime preferredDatetime) { this.preferredDatetime = preferredDatetime; }
}
