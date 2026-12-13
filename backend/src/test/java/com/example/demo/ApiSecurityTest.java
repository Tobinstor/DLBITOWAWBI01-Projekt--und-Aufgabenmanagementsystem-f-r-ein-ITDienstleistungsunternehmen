package com.example.demo;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.example.demo.repository.ProjectRepository;
import com.example.demo.repository.TaskRepository;

@SpringBootTest
@AutoConfigureMockMvc
class ApiSecurityTest {

    @Autowired
    private MockMvc mvc;

    @Autowired
    private ProjectRepository projects;

    @Autowired
    private TaskRepository tasks;

    @Test
    void ohneLoginIst401() throws Exception {
        mvc.perform(get("/api/me")).andExpect(status().isUnauthorized());
    }

    @Test
    void falschesPasswortIst401() throws Exception {
        mvc.perform(get("/api/me").with(httpBasic("admin", "falsch")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void adminKannSichAnmelden() throws Exception {
        mvc.perform(get("/api/me").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void mitarbeiterDarfKeinProjektAnlegen() throws Exception {
        mvc.perform(post("/api/projects").with(httpBasic("karl.roth", "karl123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Verboten\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void projektleitungDarfProjektAnlegen() throws Exception {
        mvc.perform(post("/api/projects").with(httpBasic("anna.berg", "anna123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"Testprojekt\",\"description\":\"x\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Testprojekt"))
                .andExpect(jsonPath("$.progressPercent").value(0));
    }

    @Test
    void leererProjektnameLiefert400MitFeldfehler() throws Exception {
        mvc.perform(post("/api/projects").with(httpBasic("anna.berg", "anna123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists());
    }

    @Test
    void mitarbeiterSiehtNurEigeneProjekte() throws Exception {
        mvc.perform(get("/api/projects").with(httpBasic("karl.roth", "karl123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Website-Relaunch"));
    }

    @Test
    void projektEinerFremdenOrganisationIstNichtSichtbar() throws Exception {
        Long fremdId = projects.findAll().stream()
                .filter(p -> p.getName().equals("Fremdprojekt"))
                .findFirst().orElseThrow().getId();
        mvc.perform(get("/api/projects/" + fremdId).with(httpBasic("anna.berg", "anna123")))
                .andExpect(status().isNotFound());
    }

    @Test
    void nurAdminDarfBenutzerlisteSehen() throws Exception {
        mvc.perform(get("/api/users").with(httpBasic("karl.roth", "karl123")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/users").with(httpBasic("admin", "admin123")))
                .andExpect(status().isOk());
    }

    @Test
    void mitarbeiterKannAufgabenstatusAendern() throws Exception {
        Long taskId = tasks.findAll().stream()
                .filter(t -> t.getTitle().equals("Testplan"))
                .findFirst().orElseThrow().getId();
        mvc.perform(put("/api/tasks/" + taskId + "/status")
                        .with(httpBasic("karl.roth", "karl123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }
}