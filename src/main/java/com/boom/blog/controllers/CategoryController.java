package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.CategoryDto;
import com.boom.blog.domain.dtos.CreateCategoryRequest;
import com.boom.blog.domain.entities.Category;
import com.boom.blog.mappers.CategoryMapper;
import com.boom.blog.services.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    private final CategoryMapper categoryMapper;

    @GetMapping
    public ResponseEntity<List<CategoryDto>> listCategories() {
       List<CategoryDto> categories = categoryService.listCategories()
               .stream().map(category -> categoryMapper.toDto(category))
               .toList();

       return ResponseEntity.ok(categories);
    }

    @PostMapping
    public ResponseEntity<CategoryDto> createCategory(
            @Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
    Category categoryToCreate = categoryMapper.toEntity(createCategoryRequest);
    Category savedCategory = categoryService.createCategory(categoryToCreate);
    return new ResponseEntity<>(
            categoryMapper.toDto(savedCategory),
            HttpStatus.CREATED);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<CategoryDto> updateCategory(
            @PathVariable UUID id,
            @Valid @RequestBody CreateCategoryRequest updateCategoryRequest) {
        Category updatedCategory = categoryService.updateCategory(id, updateCategoryRequest.getName());
        return ResponseEntity.ok(categoryMapper.toDto(updatedCategory));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id) {
        categoryService.deleteCategory(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
