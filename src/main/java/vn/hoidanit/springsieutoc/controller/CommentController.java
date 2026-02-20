package vn.hoidanit.springsieutoc.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.helper.PageResponse;
import vn.hoidanit.springsieutoc.model.dto.CommentRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.CommentResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.PostResponseDTO;
import vn.hoidanit.springsieutoc.service.CommentService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequiredArgsConstructor
public class CommentController {
    private final CommentService commentService;

    @GetMapping("/comments")
    public ResponseEntity<?> getComments(Pageable pageable) {
        Page<CommentResponseDTO> comments = this.commentService.fetchComments(pageable);

        return ApiResponse.success(PageResponse.from(comments));
    }

    @PostMapping("comments")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> createComment(
            @Valid @RequestBody CommentRequestDTO inputComment) {

        CommentResponseDTO comment = this.commentService.createComment(inputComment);
        return ApiResponse.created(comment);
    }

    @GetMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> getCommentById(@PathVariable Long id) {
        CommentResponseDTO comment = this.commentService.getCommentById(id);

        return ApiResponse.success(comment);
    }

    @PutMapping("/comments/{id}")
    public ResponseEntity<ApiResponse<CommentResponseDTO>> updateCommentById(
            @Valid @RequestBody CommentRequestDTO updateComment, @PathVariable Long id) {
        CommentResponseDTO comment = this.commentService.updateCommentById(id, updateComment);

        return ApiResponse.success(comment);
    }
}
