package com.railse.hiring.workforcement.service;


import com.railse.hiring.workforcement.common.model.enums.Priority;
import com.railse.hiring.workforcement.dto.*;

import java.util.List;
public interface TaskManagementService {
    List<TaskManagementDto> createTasks(TaskCreateRequest request);
    List<TaskManagementDto> updateTasks(UpdateTaskRequest request);
    String assignByReference(AssignByReferenceRequest request);
    List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request);
    TaskManagementDto findTaskById(Long id);

    //f2 method
    TaskManagementDto updateTaskPriority(Long taskId, Priority priority);
    List<TaskManagementDto> getTasksByPriority(Priority priority);

    TaskManagementDto findTaskByIdWithHistory(Long id);
    TaskManagementDto addComment(Long taskId, String comment);
}
