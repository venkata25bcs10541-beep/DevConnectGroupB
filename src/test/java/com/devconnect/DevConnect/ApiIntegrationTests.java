package com.devconnect.DevConnect;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTests {

    @Autowired
    MockMvc mvc;

    private long createDeveloper(String email, String phone, String extra) throws Exception {
        String body = "{\"name\":\"Asha Rao\",\"email\":\"" + email + "\",\"phoneNumber\":\"" + phone
                + "\",\"bio\":\"Backend dev\",\"yearsOfExperience\":3" + extra + "}";
        MvcResult r = mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andReturn();
        return idOf(r.getResponse().getContentAsString());
    }

    private long idOf(String json) {
        Matcher m = Pattern.compile("\"id\":(\\d+)").matcher(json);
        m.find();
        return Long.parseLong(m.group(1));
    }

    @Test
    void developerLifecycle() throws Exception {
        long id = createDeveloper("asha@example.com", "9876543210", ",\"skills\":[\"Java\",\"Spring\"],\"gitHubUrl\":\"asha-r\"");

        mvc.perform(get("/api/v1/developers/" + id)).andExpect(status().isOk())
                .andExpect(jsonPath("$.skills[0]").value("Java"))
                .andExpect(jsonPath("$.createdAt").exists());
        mvc.perform(get("/api/v1/developers/99999")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/developers")).andExpect(status().isOk()).andExpect(jsonPath("$[0].id").exists());
        mvc.perform(get("/api/v1/developers/search?skill=java")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(id));
        mvc.perform(get("/api/v1/developers/search")).andExpect(status().isBadRequest());

        // duplicate email -> 409, invalid body -> 400
        mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"X Y\",\"email\":\"asha@example.com\",\"phoneNumber\":\"9000000001\",\"bio\":\"b\",\"yearsOfExperience\":1}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/developers").contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"\"}"))
                .andExpect(status().isBadRequest());

        // PATCH: omitted + explicit null unchanged, skills replaced
        mvc.perform(patch("/api/v1/developers/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"city\":\"Pune\",\"bio\":null,\"skills\":[\"Kotlin\"]}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.city").value("Pune"))
                .andExpect(jsonPath("$.bio").value("Backend dev"))
                .andExpect(jsonPath("$.name").value("Asha Rao"))
                .andExpect(jsonPath("$.skills[0]").value("Kotlin"));
        mvc.perform(patch("/api/v1/developers/99999").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isNotFound());

        // PUT: full replacement clears omitted optional fields
        mvc.perform(put("/api/v1/developers/" + id).contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"Asha R\",\"email\":\"asha@example.com\",\"phoneNumber\":\"9876543210\",\"bio\":\"New bio\",\"yearsOfExperience\":4}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha R"))
                .andExpect(jsonPath("$.city").doesNotExist())
                .andExpect(jsonPath("$.skills").isEmpty());
        mvc.perform(put("/api/v1/developers/" + id).contentType(MediaType.APPLICATION_JSON).content("{\"name\":\"Only name\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void projectLifecycle() throws Exception {
        long dev = createDeveloper("owner@example.com", "9123456780", "");

        MvcResult r = mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"DevConnect\",\"description\":\"Social network\",\"ownerId\":" + dev + ",\"skills\":[\"Java\"]}"))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.status").value("OPEN"))
                .andExpect(jsonPath("$.ownerId").value(dev))
                .andReturn();
        long pid = idOf(r.getResponse().getContentAsString());

        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"devconnect\",\"description\":\"dup\",\"ownerId\":" + dev + "}"))
                .andExpect(status().isConflict());
        mvc.perform(post("/api/v1/projects").contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"Ghost\",\"description\":\"d\",\"ownerId\":424242}"))
                .andExpect(status().isNotFound());

        mvc.perform(get("/api/v1/projects/" + pid)).andExpect(status().isOk());
        mvc.perform(get("/api/v1/projects/424242")).andExpect(status().isNotFound());
        mvc.perform(get("/api/v1/projects")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/projects/search?skill=JAVA")).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(pid));
        mvc.perform(get("/api/v1/projects/developer/" + dev)).andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(pid));
        mvc.perform(get("/api/v1/projects/developer/424242")).andExpect(status().isNotFound());

        mvc.perform(patch("/api/v1/projects/" + pid).contentType(MediaType.APPLICATION_JSON)
                .content("{\"status\":\"IN_PROGRESS\",\"title\":null}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("IN_PROGRESS"))
                .andExpect(jsonPath("$.title").value("DevConnect"));
        mvc.perform(put("/api/v1/projects/" + pid).contentType(MediaType.APPLICATION_JSON)
                .content("{\"title\":\"DevConnect 2\",\"description\":\"v2\",\"status\":\"COMPLETED\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("DevConnect 2"))
                .andExpect(jsonPath("$.skills").isEmpty());
        mvc.perform(put("/api/v1/projects/" + pid).contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\"}"))
                .andExpect(status().isBadRequest());
    }
}
