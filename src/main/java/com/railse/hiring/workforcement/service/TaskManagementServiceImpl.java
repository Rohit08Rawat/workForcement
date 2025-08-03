package com.railse.hiring.workforcement.service;

import com.railse.hiring.workforcement.common.exception.ResourceNotFoundException;
import com.railse.hiring.workforcement.common.model.enums.Priority;
import com.railse.hiring.workforcement.dto.*;
import com.railse.hiring.workforcement.mapper.ITaskManagementMapper;
import com.railse.hiring.workforcement.common.model.TaskManagement;
import com.railse.hiring.workforcement.common.model.enums.Task;
import com.railse.hiring.workforcement.common.model.enums.TaskStatus;
import com.railse.hiring.workforcement.repository.TaskRepository;
import org.springframework.stereotype.Service;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;



@Service

public class TaskManagementServiceImpl implements TaskManagementService {



    private final TaskRepository taskRepository;

    private final ITaskManagementMapper taskMapper;



    public TaskManagementServiceImpl(TaskRepository taskRepository, ITaskManagementMapper taskMapper) {

        this.taskRepository = taskRepository;

        this.taskMapper = taskMapper;

    }

    @Override

    public TaskManagementDto findTaskById(Long id) {

        TaskManagement task = taskRepository.findById(id)

                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));

        return taskMapper.modelToDto(task);

    }
    @Override

    public List<TaskManagementDto> createTasks(TaskCreateRequest createRequest) {
        List<TaskManagement> createdTasks = new ArrayList<>();
        for (TaskCreateRequest.RequestItem item : createRequest.getRequests()) {
            TaskManagement newTask = new TaskManagement();
            newTask.getActivityHistory().add("Task created by user at " + LocalDateTime.now());
            createdTasks.add(taskRepository.save(newTask));
        }
        return taskMapper.modelListToDtoList(createdTasks);
    }

    @Override
    public TaskManagementDto updateTaskPriority(Long taskId, Priority priority) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));
        task.setPriority(priority);

        task.getActivityHistory().add("Priority changed to " + priority.toString() + " at " + LocalDateTime.now());

        TaskManagement updatedTask = taskRepository.save(task);
        return taskMapper.modelToDto(updatedTask);
    }



    @Override

    public List<TaskManagementDto> updateTasks(UpdateTaskRequest updateRequest) {

        List<TaskManagement> updatedTasks = new ArrayList<>();

        for (UpdateTaskRequest.RequestItem item : updateRequest.getRequests()) {

            TaskManagement task = taskRepository.findById(item.getTaskId())

                    .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + item.getTaskId()));

            if (item.getTaskStatus() != null) {

                task.setStatus(item.getTaskStatus());

            }

            if (item.getDescription() != null) {

                task.setDescription(item.getDescription());

            }

            updatedTasks.add(taskRepository.save(task));

        }

        return taskMapper.modelListToDtoList(updatedTasks);

    }



    @Override

    public String assignByReference(AssignByReferenceRequest request) {

        List<Task> applicableTasks = Task.getTasksByReferenceType(request.getReferenceType());

        List<TaskManagement> existingTasks = taskRepository.findByReferenceIdAndReferenceType(request.getReferenceId(), request.getReferenceType());



        for (Task taskType : applicableTasks) {

            List<TaskManagement> tasksOfType = existingTasks.stream()

                    .filter(t -> t.getTask() == taskType && t.getStatus() != TaskStatus.COMPLETED)

                    .collect(Collectors.toList());



// BUG #1 Before Correction code
            /*if (!tasksOfType.isEmpty()) {
                for (TaskManagement taskToUpdate : tasksOfType) {
                    taskToUpdate.setAssigneeld(request.getAssigneeld());
                    taskRepository.save(taskToUpdate);
                }
            }*/


  //BUG #1 After Correction code

            if (!tasksOfType.isEmpty()) {

                TaskManagement taskToUpdate = tasksOfType.get(0);

                taskToUpdate.setAssigneeId(request.getAssigneeId());

                taskRepository.save(taskToUpdate);


                for (int i = 1; i < tasksOfType.size(); i++) {

                    TaskManagement oldTask = tasksOfType.get(i);

                    oldTask.setStatus(TaskStatus.CANCELLED);

                    taskRepository.save(oldTask);

                }



            } else {



                TaskManagement newTask = new TaskManagement();

                newTask.setReferenceId(request.getReferenceId());

                newTask.setReferenceType(request.getReferenceType());

                newTask.setTask(taskType);

                newTask.setAssigneeId(request.getAssigneeId());

                newTask.setStatus(TaskStatus.ASSIGNED);

                taskRepository.save(newTask);

            }


        }

        return "Tasks assigned successfully for reference " + request.getReferenceId();

    }

//BUG #2

    /* List<TaskManagement> filteredTasks = tasks.stream()
        .filter(task -> {

            return true;
        })
        .collect(Collectors.toList()); */

    @Override
    public List<TaskManagementDto> fetchTasksByDate(TaskFetchByDateRequest request) {
        List<TaskManagement> tasks = taskRepository.findByAssigneeIdIn(request.getAssignee_ids());

        LocalDate startDate = request.getStart_date();
        LocalDate endDate = request.getEnd_date();

        List<TaskManagement> filteredTasks = tasks.stream()
                .filter(task -> {
                    LocalDate taskStartDate = Instant.ofEpochMilli(task.getTaskDeadlineTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                    boolean startedInRange = (taskStartDate.isEqual(startDate) || taskStartDate.isAfter(startDate)) &&
                            (taskStartDate.isEqual(endDate) || taskStartDate.isBefore(endDate));
                    boolean startedBeforeRangeAndNotCompleted = taskStartDate.isBefore(startDate) &&
                            task.getStatus() != TaskStatus.COMPLETED;

                    return startedInRange || startedBeforeRangeAndNotCompleted;
                })
                .collect(Collectors.toList());

        return taskMapper.modelListToDtoList(filteredTasks);
    }
    @Override
    public List<TaskManagementDto> getTasksByPriority(Priority priority) {
        List<TaskManagement> tasks = taskRepository.findAll().stream()
                .filter(task -> task.getPriority() == priority)
                .collect(Collectors.toList());
        return taskMapper.modelListToDtoList(tasks);
    }

    @Override
    public TaskManagementDto findTaskByIdWithHistory(Long id) {
        TaskManagement task = taskRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + id));
        return taskMapper.modelToDto(task);
    }

    @Override
    public TaskManagementDto addComment(Long taskId, String comment) {
        TaskManagement task = taskRepository.findById(taskId)
                .orElseThrow(() -> new ResourceNotFoundException("Task not found with id: " + taskId));

        task.getComments().add(comment);
        // Log the comment activity
        task.getActivityHistory().add("Comment added by user at " + LocalDateTime.now());

        TaskManagement updatedTask = taskRepository.save(task);
        return taskMapper.modelToDto(updatedTask);
    }

}

