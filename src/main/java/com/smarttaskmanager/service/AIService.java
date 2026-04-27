package com.smarttaskmanager.service;

import com.smarttaskmanager.dto.AIPriorityResponse;
import com.smarttaskmanager.model.TaskPriority;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * AI-powered priority suggestion service.
 * Currently uses a keyword-based heuristic as a mock implementation.
 * Can be replaced with a real OpenAI API call by modifying only this class.
 */
@Slf4j
@Service
public class AIService {

    public AIPriorityResponse suggestPriority(String title, String description) {
        String content = (title + " " + (description != null ? description : "")).toLowerCase();

        TaskPriority priority;
        String reasoning;

        if (containsAny(content, "urgent", "critical", "blocker", "emergency", "immediate", "asap")) {
            priority = TaskPriority.HIGH;
            reasoning = "Task contains high-urgency keywords indicating immediate attention is needed.";
        } else if (containsAny(content, "important", "significant", "deadline", "review", "update")) {
            priority = TaskPriority.MEDIUM;
            reasoning = "Task contains keywords suggesting moderate importance.";
        } else {
            priority = TaskPriority.LOW;
            reasoning = "No urgency indicators detected. Classified as a routine task.";
        }

        log.info("AI analysis — Priority: {} | Reasoning: {}", priority, reasoning);
        return new AIPriorityResponse(priority, reasoning);
    }

    private boolean containsAny(String content, String... keywords) {
        for (String keyword : keywords) {
            if (content.contains(keyword)) {
                return true;
            }
        }
        return false;
    }
}
