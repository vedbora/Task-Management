package com.smarttaskmanager.service;

import com.smarttaskmanager.dto.AIPriorityResponse;
import com.smarttaskmanager.dto.TaskCreateRequest;
import com.smarttaskmanager.dto.TaskResponse;
import com.smarttaskmanager.exception.ResourceNotFoundException;
import com.smarttaskmanager.model.Task;
import com.smarttaskmanager.model.TaskStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TaskService {

    private final Map<Long, Task> taskStorage = new ConcurrentHashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);
    private final AIService aiService;

    public TaskResponse createTask(TaskCreateRequest request) {
        AIPriorityResponse aiSuggestion = aiService.suggestPriority(request.getTitle(), request.getDescription());

        Task task = Task.builder()
                .id(idGenerator.getAndIncrement())
                .title(request.getTitle())
                .description(request.getDescription())
                .status(TaskStatus.PENDING)
                .priority(aiSuggestion.getPriority())
                .priorityReasoning(aiSuggestion.getReasoning())
                .build();

        taskStorage.put(task.getId(), task);
        log.info("Created task [id={}] with AI-suggested priority: {}", task.getId(), task.getPriority());
        return mapToResponse(task);
    }

    public List<TaskResponse> getAllTasks() {
        log.info("Fetching all tasks. Total count: {}", taskStorage.size());
        return taskStorage.values().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public TaskResponse completeTask(Long id) {
        Task task = taskStorage.get(id);
        if (task == null) {
            throw new ResourceNotFoundException("Task not found with id: " + id);
        }
        task.setStatus(TaskStatus.COMPLETED);
        log.info("Marked task [id={}] as COMPLETED", id);
        return mapToResponse(task);
    }

    private TaskResponse mapToResponse(Task task) {
        return TaskResponse.builder()
                .id(task.getId())
                .title(task.getTitle())
                .description(task.getDescription())
                .status(task.getStatus())
                .priority(task.getPriority())
                .priorityReasoning(task.getPriorityReasoning())
                .build();
    }
}
