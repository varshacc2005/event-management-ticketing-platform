package com.varsha.assignment8;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class GradeControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GradeService.AuditRepository auditRepository;

    @Test
    void getGrade_shouldReturnDistinctionFor75() throws Exception {
        mockMvc.perform(get("/api/grades/75"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.marks").value(75))
                .andExpect(jsonPath("$.grade").value("DISTINCTION"));
    }
}
