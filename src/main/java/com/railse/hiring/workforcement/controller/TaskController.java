package com.railse.hiring.workforcement.controller;

import com.railse.hiring.workforcement.common.model.enums.Priority;
import com.railse.hiring.workforcement.dto.*;
import com.railse.hiring.workforcement.common.model.response.Response;
import com.railse.hiring.workforcement.service.TaskManagementService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/task-mgmt")
public class TaskController {

    private final TaskManagementService taskManagementService;

    public TaskController(TaskManagementService taskManagementService) {
        this.taskManagementService = taskManagementService;
    }

    @GetMapping("/{id}")
    public Response<TaskManagementDto> getTaskById(@PathVariable Long id) {
        return new Response<>(taskManagementService.findTaskById(id));
    }
    //f1 end point
    @GetMapping("/by-date")
    public ResponseEntity<List<TaskManagementDto>> fetchTasksByDate(@RequestBody TaskFetchByDateRequest request) {
        List<TaskManagementDto> tasks = taskManagementService.fetchTasksByDate(request);
        return ResponseEntity.ok(tasks);
    }

    @PostMapping("/create")
    public Response<List<TaskManagementDto>> createTasks(@RequestBody TaskCreateRequest request) {
        return new Response<>(taskManagementService.createTasks(request));
    }

    @PostMapping("/update")
    public Response<List<TaskManagementDto>> updateTasks(@RequestBody UpdateTaskRequest request) {
        return new Response<>(taskManagementService.updateTasks(request));
    }

    @PostMapping("/assign-by-ref")
    public Response<String> assignByReference(@RequestBody AssignByReferenceRequest request) {
        return new Response<>(taskManagementService.assignByReference(request));
    }

    @PostMapping("/fetch-by-date/v2")
    public Response<List<TaskManagementDto>> fetchByDate(@RequestBody TaskFetchByDateRequest request) {
        return new Response<>(taskManagementService.fetchTasksByDate(request));
    }

    //f2 endpoints
    @PatchMapping("/{taskId}/priority")
    public ResponseEntity<TaskManagementDto> updateTaskPriority(@PathVariable Long taskId, @RequestParam Priority priority) {
        TaskManagementDto updatedTask = taskManagementService.updateTaskPriority(taskId, priority);
        return ResponseEntity.ok(updatedTask);
    }

    // f2 endPoints
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<TaskManagementDto>> getTasksByPriority(@PathVariable Priority priority) {
        List<TaskManagementDto> tasks = taskManagementService.getTasksByPriority(priority);
        return ResponseEntity.ok(tasks);
    }

    //f3 endpoint
    @PostMapping("/{taskId}/comment")
    public ResponseEntity<TaskManagementDto> addComment(@PathVariable Long taskId, @RequestBody String comment) {
        TaskManagementDto updatedTask = taskManagementService.addComment(taskId, comment);
        return ResponseEntity.ok(updatedTask);
    }


    @GetMapping("/{id}/with-history")
    public ResponseEntity<TaskManagementDto> findTaskByIdWithHistory(@PathVariable Long id) {
        TaskManagementDto taskDto = taskManagementService.findTaskByIdWithHistory(id);
        return ResponseEntity.ok(taskDto);
    }

}