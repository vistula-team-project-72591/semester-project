package pl.vistula.taskmanager;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** Runs the whole application against an in-memory database. */
@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:test;MODE=PostgreSQL")
@AutoConfigureMockMvc
class TaskApiTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private TaskRepository repository;

    @BeforeEach
    void cleanDatabase() {
        repository.deleteAll();
    }

    private Task savedTask(String title) {
        Task task = new Task();
        task.setTitle(title);
        return repository.save(task);
    }

    @Test
    void createsTaskAndListsIt() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Learn Spring\",\"description\":\"Read docs\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.completed").value(false));

        mvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Learn Spring"));
    }

    @Test
    void updatesTask() throws Exception {
        Long id = savedTask("Old").getId();

        mvc.perform(put("/api/tasks/" + id).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New\",\"completed\":true}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New"))
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deletesTask() throws Exception {
        Long id = savedTask("Remove me").getId();

        mvc.perform(delete("/api/tasks/" + id)).andExpect(status().isNoContent());
        mvc.perform(get("/api/tasks/" + id)).andExpect(status().isNotFound());
    }

    @Test
    void rejectsBlankTitle() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"  \"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Title is required"));
    }

    @Test
    void savesPriorityAndDueDate() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Exam\",\"priority\":\"HIGH\",\"dueDate\":\"2027-01-02\"}"))
                .andExpect(status().isCreated());

        mvc.perform(get("/api/tasks"))
                .andExpect(jsonPath("$[0].priority").value("HIGH"))
                .andExpect(jsonPath("$[0].dueDate").value("2027-01-02"));
    }

    @Test
    void usesMediumPriorityByDefault() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Simple\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.priority").value("MEDIUM"));
    }

    @Test
    void rejectsUnknownPriority() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Bad\",\"priority\":\"URGENT\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void searchesInTitleAndDescription() throws Exception {
        savedTask("Math EXAM");
        savedTask("Shopping");
        Task notes = savedTask("Notes");
        notes.setDescription("Prepare for the exam");
        repository.save(notes);

        mvc.perform(get("/api/tasks").param("search", "exam"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].title").value("Math EXAM"))
                .andExpect(jsonPath("$[1].title").value("Notes"));
    }

    @Test
    void filtersByStatusAndPriority() throws Exception {
        savedTask("Active medium");
        Task done = savedTask("Done high");
        done.setCompleted(true);
        done.setPriority(Priority.HIGH);
        repository.save(done);

        mvc.perform(get("/api/tasks").param("completed", "false"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Active medium"));

        mvc.perform(get("/api/tasks").param("priority", "HIGH"))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].title").value("Done high"));

        mvc.perform(get("/api/tasks").param("completed", "false").param("priority", "HIGH"))
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void countsTasksForStatistics() throws Exception {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        savedTask("No due date");

        Task late = savedTask("Late");
        late.setDueDate(yesterday);
        repository.save(late);

        Task done = savedTask("Done, so not overdue");
        done.setDueDate(yesterday);
        done.setCompleted(true);
        repository.save(done);

        mvc.perform(get("/api/tasks/stats"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(3))
                .andExpect(jsonPath("$.completed").value(1))
                .andExpect(jsonPath("$.active").value(2))
                .andExpect(jsonPath("$.overdue").value(1));
    }
}
