package hei.school.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
class StudentControllerIT {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void listStudentsAndTranscript() throws Exception {
        mockMvc.perform(get("/students")).andExpect(status().isOk());
        mockMvc.perform(get("/students/1/transcript"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.student").value("Alice"))
                .andExpect(jsonPath("$.reference").value("STD24001"));
    }

    @Test
    void unknownStudentTranscriptReturnsNotFound() throws Exception {
        mockMvc.perform(get("/students/999/transcript")).andExpect(status().isNotFound());
    }
}
