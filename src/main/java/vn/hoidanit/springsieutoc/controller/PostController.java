package vn.hoidanit.springsieutoc.controller;

import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.helper.PageResponse;
import vn.hoidanit.springsieutoc.service.PostService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import vn.hoidanit.springsieutoc.model.dto.PostResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.PostResquestDTO;

import java.lang.module.ResolutionException;
import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;

@RestController
@RequiredArgsConstructor
public class PostController {
    private final PostService postService;

    @GetMapping("/posts")
    public ResponseEntity<?> getPosts(Pageable pageable) {
        Page<PostResponseDTO> posts = this.postService.fetchPost(pageable);

        return ApiResponse.success(PageResponse.from(posts));
    }

    @GetMapping("/posts/{id}")
    public ResponseEntity<ApiResponse<PostResponseDTO>> getPost(@PathVariable Long id) {
        PostResponseDTO post = this.postService.fetchPostById(id);

        return ApiResponse.success(post);
    }

    @PostMapping("/posts")
    public ResponseEntity<ApiResponse<PostResponseDTO>> createPost(@Valid @RequestBody PostResquestDTO inputPost) {

        PostResponseDTO post = this.postService.createPost(inputPost);
        return ApiResponse.created(post);
    }

    @PutMapping("posts/{id}")
    public ResponseEntity<ApiResponse<PostResponseDTO>> updatePost(@PathVariable Long id,
            @Valid @RequestBody PostResquestDTO updatePost) {
        PostResponseDTO post = this.postService.updatePostById(id, updatePost);

        return ApiResponse.success(post);
    }

    @DeleteMapping("posts/{id}")
    public ResponseEntity<ApiResponse<String>> deletePost(@PathVariable Long id) {
        this.postService.deletePostById(id);

        return ApiResponse.success("Ok");
    }

}
