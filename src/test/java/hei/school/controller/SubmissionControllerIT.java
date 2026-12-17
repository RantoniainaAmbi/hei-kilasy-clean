package hei.school.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = WebEnvironment.MOCK)
class SubmissionControllerIT {

    @Autowired
    private WebApplicationContext context;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void submitAndGetAndGrade() throws Exception {
        MvcResult created = mockMvc.perform(post("/exercises/4/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":1,\"content\":\"public class ReservationAPI {}\"}"))
                .andExpect(status().isCreated())
                .andReturn();
        assertThat(created.getResponse().getContentAsString()).contains("API REST de r\u00e9servation");

        String body = created.getResponse().getContentAsString();
        Long id = Long.parseLong(body.replaceAll(".*\"id\":(\\d+).*", "$1"));

        mockMvc.perform(get("/submissions/" + id)).andExpect(status().isOk());

        mockMvc.perform(put("/submissions/" + id + "/grade")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"points\":15,\"feedback\":\"Bien\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.rawPoints").value(15.0))
                .andExpect(jsonPath("$.maxPoints").value(20.0))
                .andExpect(jsonPath("$.feedback").value("Bien"));
    }

    @Test
    void submitDuplicateReturnsConflict() throws Exception {
        mockMvc.perform(post("/exercises/4/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":1,\"content\":\"dup\"}"))
                .andExpect(status().isCreated());
        mockMvc.perform(post("/exercises/4/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":1,\"content\":\"dup\"}"))
                .andExpect(status().isConflict());
    }

    @Test
    void submitMissingContentReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/exercises/4/submissions")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"studentId\":1}"))
                .andExpect(status().isBadRequest());
    }
}
