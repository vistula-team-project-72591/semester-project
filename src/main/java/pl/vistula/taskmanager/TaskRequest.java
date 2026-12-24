package pl.vistula.taskmanager;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** JSON body the client sends to create or update a task. */
public record TaskRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 200, message = "Title must be at most 200 characters")
        String title,

        @Size(max = 2000, message = "Description must be at most 2000 characters")
        String description,

        boolean completed,

        Priority priority,

        LocalDate dueDate) {

    /** Priority is optional in JSON; MEDIUM is the default. */
    public TaskRequest {
        if (priority == null) {
            priority = Priority.MEDIUM;
        }
    }
}
