package com.boom.blog.mappers;

import com.boom.blog.domain.CreatePostRequest;
import com.boom.blog.domain.UpdatePostRequest;
import com.boom.blog.domain.dtos.AuthorDto;
import com.boom.blog.domain.dtos.CreatePostRequestDto;
import com.boom.blog.domain.dtos.PostDto;
import com.boom.blog.domain.dtos.UpdatePostRequestDto;
import com.boom.blog.domain.entities.Post;
import com.boom.blog.domain.entities.User;
import com.boom.blog.services.FollowService;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public abstract class PostMapper {

    @Autowired
    protected FollowService followService;

    @Mapping(target = "author", source = "author", qualifiedByName = "mapAuthorWithFollowers")
    @Mapping(target = "category", source = "category")
    @Mapping(target = "tags", source = "tags")
    public abstract PostDto toDto(Post post);

    public abstract CreatePostRequest toCreatePostRequest(CreatePostRequestDto dto);

    public abstract UpdatePostRequest toUpdatePostRequest(UpdatePostRequestDto dto);

    @Named("mapAuthorWithFollowers")
    protected AuthorDto mapAuthorWithFollowers(User author) {
        if (author == null) {
            return null;
        }
        return AuthorDto.builder()
                .id(author.getId())
                .name(author.getName())
                .followersCount(followService.getFollowersCount(author.getId()))
                .build();
    }
}
