package hei.school.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
class ExerciseControllerIT {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listAndCreateAndGetExercise() throws Exception {
        mockMvc.perform(get("/exercises")).andExpect(status().isOk());

        mockMvc.perform(post("/exercises")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Recherche dichotomique\",\"maxPoints\":20,\"deadline\":\"2027-03-01\",\"teacherId\":1}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Recherche dichotomique"));
    }

    @Test
    void startNonTimedExerciseReturnsError() throws Exception {
        mockMvc.perform(post("/exercises/4/start")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":1}"))
                .andExpect(status().isBadRequest());
    }
}
