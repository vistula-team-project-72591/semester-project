package pl.vistula.taskmanager;

import org.springframework.data.jpa.repository.JpaRepository;

/** Spring Data generates the SQL for findAll, findById, save and delete. */
public interface TaskRepository extends JpaRepository<Task, Long> {
}
