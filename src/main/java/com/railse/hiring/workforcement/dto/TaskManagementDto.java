package com.railse.hiring.workforcement.dto;

import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import com.railse.hiring.workforcement.common.model.enums.ReferenceType;
import com.railse.hiring.workforcement.common.model.enums.Priority;
import com.railse.hiring.workforcement.common.model.enums.Task;
import com.railse.hiring.workforcement.common.model.enums.TaskStatus;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class TaskManagementDto {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private Long taskDeadlineTime;
    private Priority priority;
    private List<String> activityHistory = new ArrayList<>();
    private List<String> comments = new ArrayList<>();

}
