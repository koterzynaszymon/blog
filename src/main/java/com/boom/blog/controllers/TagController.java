package com.boom.blog.controllers;

import com.boom.blog.domain.dtos.CreateTagsRequest;
import com.boom.blog.domain.dtos.TagDto;
import com.boom.blog.domain.dtos.UpdateTagRequest;
import com.boom.blog.domain.entities.Tag;
import com.boom.blog.mappers.TagMapper;
import com.boom.blog.services.TagService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping(path = "/api/v1/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;
    private final TagMapper tagMapper;

    @GetMapping
    public ResponseEntity<List<TagDto>> getAllTags() {
       List<Tag> tags = tagService.getTags();
       List<TagDto> tagRespons = tags.stream().map(tagMapper::toTagResponse).toList();
       return ResponseEntity.ok(tagRespons);
    }

    @PostMapping
    public ResponseEntity<List<TagDto>> createTags(@RequestBody CreateTagsRequest createTagsRequest) {
     List<Tag> savedTags = tagService.createTags(createTagsRequest.getNames());

      List<TagDto> createdTagDto = savedTags.stream().map(tag -> tagMapper.toTagResponse(tag)).toList();
      return new ResponseEntity<>(
              createdTagDto, HttpStatus.CREATED);
    }

    @PutMapping(path = "/{id}")
    public ResponseEntity<TagDto> updateTag(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateTagRequest updateTagRequest) {
        Tag updatedTag = tagService.updateTag(id, updateTagRequest.getName());
        return ResponseEntity.ok(tagMapper.toTagResponse(updatedTag));
    }

    @DeleteMapping(path = "/{id}")
    public ResponseEntity<Void> deleteTag(@PathVariable UUID id) {
        tagService.deleteTag(id);
        return ResponseEntity.noContent().build();
    }
}
