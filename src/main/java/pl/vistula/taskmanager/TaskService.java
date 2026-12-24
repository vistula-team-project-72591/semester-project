package pl.vistula.taskmanager;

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

    public List<Task> findAll() {
        return repository.findAll(Sort.by("id"));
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
