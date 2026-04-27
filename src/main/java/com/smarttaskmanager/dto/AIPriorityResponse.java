package com.smarttaskmanager.dto;

import com.smarttaskmanager.model.TaskPriority;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AIPriorityResponse {
    private TaskPriority priority;
    private String reasoning;
}
