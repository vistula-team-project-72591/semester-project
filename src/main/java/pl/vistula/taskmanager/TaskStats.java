package pl.vistula.taskmanager;

/** Numbers shown above the task list. */
public record TaskStats(long total, long completed, long active, long overdue) {
}
