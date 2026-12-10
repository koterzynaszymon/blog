package com.boom.blog.services.impl;

import com.boom.blog.domain.entities.Category;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.repositories.CategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository categoryRepository;

    @InjectMocks
    private CategoryServiceImpl categoryService;

    private Category category(UUID id, String name) {
        Category category = new Category();
        category.setId(id);
        category.setName(name);
        return category;
    }

    @Test
    @DisplayName("createCategory saves a category with a unique name")
    void createCategory_savesWhenNameIsUnique() {
        Category toCreate = category(null, "Java");
        when(categoryRepository.existsByNameIgnoreCase("Java")).thenReturn(false);
        when(categoryRepository.save(toCreate)).thenReturn(toCreate);

        Category result = categoryService.createCategory(toCreate);

        assertThat(result.getName()).isEqualTo("Java");
        verify(categoryRepository).save(toCreate);
    }

    @Test
    @DisplayName("createCategory rejects a duplicate name and does not save")
    void createCategory_throwsWhenNameExists() {
        Category toCreate = category(null, "Java");
        when(categoryRepository.existsByNameIgnoreCase("Java")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.createCategory(toCreate))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("already exists");

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateCategory throws when the category does not exist")
    void updateCategory_throwsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.updateCategory(id, "New"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    @DisplayName("updateCategory rejects a name taken by another category")
    void updateCategory_throwsWhenNameTakenByAnotherCategory() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.of(category(id, "Java")));
        when(categoryRepository.existsByNameIgnoreCase("Spring")).thenReturn(true);

        assertThatThrownBy(() -> categoryService.updateCategory(id, "Spring"))
                .isInstanceOf(IllegalArgumentException.class);

        verify(categoryRepository, never()).save(any());
    }

    @Test
    @DisplayName("updateCategory allows changing only the letter case of its own name")
    void updateCategory_allowsRenameToSameNameDifferentCase() {
        UUID id = UUID.randomUUID();
        Category existing = category(id, "java");
        when(categoryRepository.findById(id)).thenReturn(Optional.of(existing));
        when(categoryRepository.existsByNameIgnoreCase("Java")).thenReturn(true);
        when(categoryRepository.save(existing)).thenReturn(existing);

        Category result = categoryService.updateCategory(id, "Java");

        assertThat(result.getName()).isEqualTo("Java");
    }

    @Test
    @DisplayName("deleteCategory refuses to delete a category that still has posts")
    void deleteCategory_throwsWhenCategoryHasPosts() {
        UUID id = UUID.randomUUID();
        Category withPosts = category(id, "Java");
        withPosts.setPosts(List.of(new Post()));
        when(categoryRepository.findById(id)).thenReturn(Optional.of(withPosts));

        assertThatThrownBy(() -> categoryService.deleteCategory(id))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("has posts");

        verify(categoryRepository, never()).deleteById(any());
    }

    @Test
    @DisplayName("deleteCategory deletes an empty category")
    void deleteCategory_deletesEmptyCategory() {
        UUID id = UUID.randomUUID();
        Category empty = category(id, "Java");
        empty.setPosts(List.of());
        when(categoryRepository.findById(id)).thenReturn(Optional.of(empty));

        categoryService.deleteCategory(id);

        verify(categoryRepository).deleteById(id);
    }

    @Test
    @DisplayName("getCategoryById throws when the category does not exist")
    void getCategoryById_throwsWhenNotFound() {
        UUID id = UUID.randomUUID();
        when(categoryRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> categoryService.getCategoryById(id))
                .isInstanceOf(EntityNotFoundException.class);
    }
}
