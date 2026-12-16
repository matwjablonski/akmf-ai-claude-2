package com.taskflow.task;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.taskflow.project.ProjectRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@AutoConfigureMockMvc
class TaskApiTest {
    @Autowired
    MockMvc mvc;

    @Autowired
    ProjectRepository projects;

    @Test
    void createsEditsAndDeletesTask() throws Exception {
        String location = mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Nowe zadanie","description":"Opis"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.title").value("Nowe zadanie"))
                .andExpect(jsonPath("$.status").value("TODO"))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Zmienione\",\"description\":\"Nowy opis\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Zmienione"));

        mvc.perform(patch(location + "/status").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        mvc.perform(delete(location)).andExpect(status().isNoContent());
        mvc.perform(delete(location)).andExpect(status().isNotFound());
    }

    @Test
    void filtersTasksByStatus() throws Exception {
        mvc.perform(get("/api/tasks?status=DONE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].status").value("DONE"));
    }

    @Test
    @Transactional
    void createsTaskInProjectAndPreservesAssignmentOnEdit() throws Exception {
        long migrationId = projects.findAllByOrderByNameAsc().getFirst().getId();
        mvc.perform(get("/api/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Migracja"))
                .andExpect(jsonPath("$[0].id").value((int) migrationId));

        String location = mvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Nowa próba","projectId":%d}
                                """.formatted(migrationId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.projectId").value((int) migrationId))
                .andReturn().getResponse().getHeader("Location");

        mvc.perform(put(location).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Zmieniona próba"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value((int) migrationId));

        mvc.perform(get("/api/tasks").param("projectId", Long.toString(migrationId))
                        .param("status", "TODO"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].title").value("Przejrzeć checklistę"))
                .andExpect(jsonPath("$[1].title").value("Zmieniona próba"));
    }

    @Test
    void rejectsCreationInUnknownProject() throws Exception {
        mvc.perform(post("/api/tasks").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"title":"Nie zapisywać","projectId":999999}
                                """))
                .andExpect(status().isNotFound());
    }
}
