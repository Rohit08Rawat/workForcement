package com.railse.hiring.workforcement.common.model;

import com.railse.hiring.workforcement.common.model.enums.ReferenceType;
import com.railse.hiring.workforcement.common.model.enums.Priority;
import com.railse.hiring.workforcement.common.model.enums.Task;
import com.railse.hiring.workforcement.common.model.enums.TaskStatus;
import lombok.Data;
import java.util.ArrayList;
import java.util.List;

@Data
public class TaskManagement {
    private Long id;
    private Long referenceId;
    private ReferenceType referenceType;
    private Task task;
    private String description;
    private TaskStatus status;
    private Long assigneeId;
    private Long taskDeadlineTime;
    private Priority priority;
    // Feature 3 के लिए नए फ़ील्ड
    private List<String> activityHistory = new ArrayList<>();
    private List<String> comments = new ArrayList<>();



}