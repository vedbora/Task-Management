package com.smarttaskmanager.dto;

import com.smarttaskmanager.model.TaskPriority;
import com.smarttaskmanager.model.TaskStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class TaskResponse {
    private Long id;
    private String title;
    private String description;
    private TaskStatus status;
    private TaskPriority priority;
    private String priorityReasoning;
}
