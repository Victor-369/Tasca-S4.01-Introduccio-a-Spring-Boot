package cat.itacademy.s04.t01.userapi.controllers;

import cat.itacademy.s04.t01.userapi.dtos.CreateUserDto;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.ObjectMapper;

import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_EACH_TEST_METHOD)
public class UserControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private ResultActions postUser(String name, String email) throws Exception {
        return mockMvc.perform(post("/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateUserDto(name, email))));
    }

    @Test
    void getUsers_whenNoUsersExist_returnsEmptyList() throws Exception {
        mockMvc.perform(get("/users"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    @Test
    void createUser_givenValidUser_returnsUserWithId() throws Exception {
        postUser("John", "john@example.com")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"))
                .andExpect(jsonPath("$.id").exists());
    }

    @Test
    void getUserById_whenUserExists_returnsUser() throws Exception {
        MvcResult result = postUser("John", "john@example.com")
                .andExpect(status().isCreated())
                .andReturn();

        String id = JsonPath.read(result.getResponse().getContentAsString(), "$.id");

        mockMvc.perform(get("/users/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(id))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.email").value("john@example.com"));
    }

    @Test
    void getUserById_whenUserDoesNotExist_returnsNotFound() throws Exception {
        mockMvc.perform(get("/users/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void getUsers_givenNameParam_returnsMatchingUsers() throws Exception {
        postUser("John", "john@example.com").andExpect(status().isCreated());
        postUser("Ada", "ada@example.com").andExpect(status().isCreated());

        mockMvc.perform(get("/users").param("name", "jo"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("John"));
    }

    @Test
    void createUser_givenMissingEmail_returnsBadRequestAndKeepsAcceptingUsers() throws Exception {
        mockMvc.perform(post("/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"name": "Ada"}
                            """))
                .andExpect(status().isBadRequest());

        postUser("John", "john@example.com").andExpect(status().isCreated());
    }

    @Test
    void createUser_whenEmailAlreadyExists_returnsConflict() throws Exception {
        postUser("John", "john@example.com").andExpect(status().isCreated());

        postUser("Johnny", "JOHN@example.com").andExpect(status().isConflict());
    }

    @Test
    void createUser_givenInvalidEmail_returnsBadRequest() throws Exception {
        postUser("John", "not-an-email").andExpect(status().isBadRequest());
    }
}
