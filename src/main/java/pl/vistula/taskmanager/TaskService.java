package pl.vistula.taskmanager;

import java.time.LocalDate;
import java.util.List;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

/** Business logic between the controller (HTTP) and the repository (database). */
@Service
public class TaskService {

    private final TaskRepository repository;

    public TaskService(TaskRepository repository) {
        this.repository = repository;
    }

    /** A filter that is empty or null is ignored. */
    public List<Task> findAll(String search, Boolean completed, Priority priority) {
        String text = search.trim().toLowerCase();
        return repository.findAll(Sort.by("id")).stream()
                .filter(task -> contains(task.getTitle(), text) || contains(task.getDescription(), text))
                .filter(task -> completed == null || task.isCompleted() == completed)
                .filter(task -> priority == null || task.getPriority() == priority)
                .toList();
    }

    /** Counts all tasks, regardless of the filters. */
    public TaskStats stats() {
        List<Task> tasks = repository.findAll();
        LocalDate today = LocalDate.now();

        long total = tasks.size();
        long completed = tasks.stream().filter(Task::isCompleted).count();
        long overdue = tasks.stream()
                .filter(task -> !task.isCompleted())
                .filter(task -> task.getDueDate() != null && task.getDueDate().isBefore(today))
                .count();

        return new TaskStats(total, completed, total - completed, overdue);
    }

    private boolean contains(String value, String text) {
        return value != null && value.toLowerCase().contains(text);
    }

    public Task findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
    }

    public Task create(TaskRequest request) {
        return save(new Task(), request);
    }

    public Task update(Long id, TaskRequest request) {
        return save(findById(id), request);
    }

    public void delete(Long id) {
        repository.delete(findById(id));
    }

    private Task save(Task task, TaskRequest request) {
        task.setTitle(request.title().trim());
        task.setDescription(request.description());
        task.setCompleted(request.completed());
        task.setPriority(request.priority());
        task.setDueDate(request.dueDate());
        return repository.save(task);
    }
}
