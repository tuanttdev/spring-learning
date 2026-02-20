package vn.hoidanit.springsieutoc.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.Post;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.PostResponseDTO;
// import vn.hoidanit.springsieutoc.model.dto.PostResponseDTO.OutputTag;
import vn.hoidanit.springsieutoc.model.dto.PostResquestDTO;
import vn.hoidanit.springsieutoc.model.dto.RoleResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.UserResponseDTO;
import vn.hoidanit.springsieutoc.repository.PostRepository;
import vn.hoidanit.springsieutoc.repository.UserRepository;

import java.util.stream.Collectors;

import vn.hoidanit.springsieutoc.model.Tag;

@Service
@RequiredArgsConstructor
public class PostService {

    private final UserRepository userRepository;
    private final PostRepository postRepository;

    // PostService(UserRepository userRepository) {
    // this.userRepository = userRepository;
    // }

    public PostResponseDTO createPost(PostResquestDTO inputPost) {
        Post post = this.postRepository.save(convertDTOToPost(inputPost));
        return convertPostToDTO(post);

    }

    public PostResponseDTO convertPostToDTO(Post post) {
        PostResponseDTO dto = new PostResponseDTO();
        dto.setId(post.getId());
        dto.setTitle(post.getTitle());
        dto.setContent(post.getContent());

        dto.setAuthorName(post.getUser().getName());
        dto.setCreatedAt(post.getCreatedAt());
        dto.setUpdatedAt(post.getUpdatedAt());

        List<PostResponseDTO.OutputTag> tags = post.getTags().stream().map(tag -> {
            PostResponseDTO.OutputTag t = new PostResponseDTO.OutputTag();
            t.setId(tag.getId());
            t.setName(tag.getName());
            return t;
        }).collect(Collectors.toList());

        dto.setTags(tags);
        return dto;
    }

    public Post convertDTOToPost(PostResquestDTO dto) {
        Post p = new Post();
        p.setTitle(dto.getTitle());
        p.setContent(dto.getContent());

        List<Tag> tags = dto.getTags().stream().map(inputTag -> {
            return new Tag(inputTag.getId(), inputTag.getName(), null);
        }).collect(Collectors.toList());

        p.setTags(tags);

        User u = new User();
        u.setId(dto.getUser().getId());
        p.setUser(u);
        return p;

    }

    public Page<PostResponseDTO> fetchPost(Pageable pageable) {
        // return
        Page<PostResponseDTO> posts = this.postRepository.findAll(pageable)
                .map(post -> PostResponseDTO.builder()
                        .id(post.getId())
                        .content(post.getContent())
                        .title(post.getTitle())
                        .authorName(post.getUser().getName())
                        .createdAt(post.getCreatedAt())
                        .updatedAt(post.getUpdatedAt())
                        .tags(post.getTags().stream().map(
                                tag -> {
                                    return new PostResponseDTO.OutputTag(tag.getId(), tag.getName());

                                }).collect(Collectors.toList()))
                        .build());

        return posts;

    }

    public PostResponseDTO fetchPostById(Long id) {
        return this.convertPostToDTO(this.postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found post id = " + id)));
    }

    public PostResponseDTO updatePostById(Long id, PostResquestDTO updatePost) {
        Post postInDB = this.postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("not found post id = " + id));

        postInDB.setContent(updatePost.getContent());
        postInDB.setTitle(updatePost.getTitle());
        if (updatePost.getTags().size() > 0) {
            List<Tag> tags = updatePost.getTags().stream().map(inputTag -> {
                return new Tag(inputTag.getId(), inputTag.getName(), null);

            }).collect(Collectors.toList());
            postInDB.setTags(tags);
        }

        this.postRepository.save(postInDB);
        return convertPostToDTO(postInDB);
    }

    public void deletePostById(Long id) {
        this.postRepository.deleteById(id);
    }
}
