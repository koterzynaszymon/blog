package com.boom.blog.controllers;

import com.boom.blog.domain.PostStatus;
import com.boom.blog.domain.Role;
import com.boom.blog.domain.dtos.CreatePostRequestDto;
import com.boom.blog.domain.dtos.UpdatePostRequestDto;
import com.boom.blog.domain.entities.Category;
import com.boom.blog.domain.entities.User;
import com.boom.blog.repositories.CategoryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;

import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class PostControllerIntegrationTest extends AbstractIntegrationTest {

    @Autowired
    private CategoryRepository categoryRepository;

    private Category category;

    @BeforeEach
    void createCategory() {
        category = new Category();
        category.setName("Integration tests");
        category = categoryRepository.save(category);
    }

    private CreatePostRequestDto validPost(String title, PostStatus status) {
        return CreatePostRequestDto.builder()
                .title(title)
                .content("This is a perfectly valid post body used in tests.")
                .categoryId(category.getId())
                .tagIds(Set.of())
                .status(status)
                .build();
    }

    /** Creates a post through the HTTP API and returns its id. */
    private UUID createPostAs(User author, CreatePostRequestDto body) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/v1/posts")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(author))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(body)))
                .andExpect(status().isCreated())
                .andReturn();
        String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
        return UUID.fromString(id);
    }

    @Test
    @DisplayName("GET /posts is public")
    void getPosts_isPublic() throws Exception {
        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray());
    }

    @Test
    @DisplayName("POST /posts without a token is rejected")
    void createPost_rejectsAnonymous() throws Exception {
        mockMvc.perform(post("/api/v1/posts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(validPost("Anonymous post", PostStatus.PUBLISHED))))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("an authenticated user can publish a post and everybody can read it")
    void createPost_thenReadItPublicly() throws Exception {
        User author = createUser(Role.USER);

        UUID postId = createPostAs(author, validPost("My first post", PostStatus.PUBLISHED));

        mockMvc.perform(get("/api/v1/posts/{id}", postId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("My first post"))
                .andExpect(jsonPath("$.status").value("PUBLISHED"))
                .andExpect(jsonPath("$.readingTime").value(1))
                .andExpect(jsonPath("$.author.id").value(author.getId().toString()))
                .andExpect(jsonPath("$.category.name").value("Integration tests"));

        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.title == 'My first post')]").isNotEmpty());
    }

    @Test
    @DisplayName("drafts are hidden from the public list but visible in the author's drafts")
    void draftPost_isOnlyVisibleInDrafts() throws Exception {
        User author = createUser(Role.USER);
        createPostAs(author, validPost("Secret draft", PostStatus.DRAFT));

        mockMvc.perform(get("/api/v1/posts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[?(@.title == 'Secret draft')]").isEmpty());

        mockMvc.perform(get("/api/v1/posts/drafts")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(author)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.title == 'Secret draft')]").isNotEmpty());
    }

    @Test
    @DisplayName("POST /posts with an invalid body returns 400")
    void createPost_invalidBody_returnsBadRequest() throws Exception {
        CreatePostRequestDto invalid = validPost("ab", PostStatus.PUBLISHED); // title too short

        mockMvc.perform(post("/api/v1/posts")
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(createUser(Role.USER)))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalid)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0].field").value("title"));
    }

    @Test
    @DisplayName("only the author can edit a post (others get 409)")
    void updatePost_onlyAuthorCanEdit() throws Exception {
        User author = createUser(Role.USER);
        User stranger = createUser(Role.USER);
        UUID postId = createPostAs(author, validPost("Original title", PostStatus.PUBLISHED));

        UpdatePostRequestDto update = UpdatePostRequestDto.builder()
                .id(postId)
                .title("Edited title")
                .content("Edited content that is long enough to pass validation.")
                .categoryId(category.getId())
                .tagIds(Set.of())
                .status(PostStatus.PUBLISHED)
                .build();
        String body = objectMapper.writeValueAsString(update);

        mockMvc.perform(put("/api/v1/posts/{id}", postId)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(stranger))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict());

        mockMvc.perform(put("/api/v1/posts/{id}", postId)
                        .header(HttpHeaders.AUTHORIZATION, bearerTokenFor(author))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Edited title"));
    }
}
