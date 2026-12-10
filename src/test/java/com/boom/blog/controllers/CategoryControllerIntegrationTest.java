package com.boom.blog.controllers;

import com.boom.blog.domain.Role;
import com.boom.blog.domain.dtos.CreateCategoryRequest;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.ResultActions;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CategoryControllerIntegrationTest extends AbstractIntegrationTest {

    private ResultActions createCategory(String name, String authorizationHeader) throws Exception {
        var request = post("/api/v1/categories")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(new CreateCategoryRequest(name)));
        if (authorizationHeader != null) {
            request.header(HttpHeaders.AUTHORIZATION, authorizationHeader);
        }
        return mockMvc.perform(request);
    }

    @Test
    @DisplayName("GET /categories is public")
    void listCategories_isPublic() throws Exception {
        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    @DisplayName("POST /categories without a token is rejected")
    void createCategory_rejectsAnonymous() throws Exception {
        createCategory("Java", null).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /categories as a regular USER is forbidden")
    void createCategory_rejectsRegularUser() throws Exception {
        String token = bearerTokenFor(createUser(Role.USER));

        createCategory("Java", token).andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("POST /categories as ADMIN creates the category and it shows up in the list")
    void createCategory_asAdmin_createsCategory() throws Exception {
        String token = bearerTokenFor(createUser(Role.ADMIN));

        createCategory("Spring Boot", token)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.name").value("Spring Boot"))
                .andExpect(jsonPath("$.postCount").value(0));

        mockMvc.perform(get("/api/v1/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'Spring Boot')]").isNotEmpty());
    }

    @Test
    @DisplayName("POST /categories with a duplicate name returns 400")
    void createCategory_duplicateName_returnsBadRequest() throws Exception {
        String token = bearerTokenFor(createUser(Role.ADMIN));
        createCategory("Docker", token).andExpect(status().isCreated());

        createCategory("docker", token).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("POST /categories with an invalid name returns 400 with field errors")
    void createCategory_invalidName_returnsValidationErrors() throws Exception {
        String token = bearerTokenFor(createUser(Role.ADMIN));

        createCategory("", token)
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.errors[0].field").value("name"));
    }
}
