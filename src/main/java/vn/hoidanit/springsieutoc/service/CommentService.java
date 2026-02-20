package vn.hoidanit.springsieutoc.service;

import java.util.List;
import java.util.stream.Collectors;

import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.Comment;
import vn.hoidanit.springsieutoc.model.Post;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.CommentRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.CommentResponseDTO;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.repository.CommentRepository;

@Service
@RequiredArgsConstructor
public class CommentService {
    private final CommentRepository commentRepository;

    public CommentResponseDTO convertCommentToDTO(Comment comment) {
        CommentResponseDTO dto = new CommentResponseDTO();
        dto.setId(comment.getId());
        // dto.setApproved(comment.get());
        dto.setContent(comment.getContent());
        dto.setUserId(comment.getUser().getId());
        dto.setPostId(comment.getPost().getId());
        dto.setCreatedAt(comment.getCreatedAt());
        dto.setUpdatedAt(comment.getUpdatedAt());
        dto.setApproved(comment.isApproved());
        dto.setUserFullName(comment.getUser().getName());
        dto.setPostTitle(comment.getPost().getTitle());
        return dto;
    }

    public Comment convertDTOToComment(CommentRequestDTO dto) {
        Comment cmt = new Comment();
        cmt.setContent(dto.getContent());

        // cmt.setApproved(dto.get);
        User userComment = new User();

        userComment.setId(dto.getUser().getId());
        cmt.setUser(userComment);

        Post postComment = new Post();
        postComment.setId(dto.getPost().getId());
        cmt.setPost(postComment);

        return cmt;
    }

    public Page<CommentResponseDTO> fetchComments(Pageable pageable) {

        Page<CommentResponseDTO> comments = this.commentRepository.findAll(pageable)
                .map(cmt -> CommentResponseDTO.builder()
                        .id(cmt.getId())
                        .content(cmt.getContent())
                        .postId(cmt.getPost().getId())
                        .postTitle(cmt.getPost().getTitle())
                        .createdAt(cmt.getCreatedAt())
                        .updatedAt(cmt.getUpdatedAt())
                        .userId(cmt.getUser().getId())
                        .userFullName(cmt.getUser().getName())
                        .build());
        return comments;

    }

    public CommentResponseDTO createComment(CommentRequestDTO inputComment) {
        Comment cmt = this.commentRepository.save(convertDTOToComment(inputComment));
        return convertCommentToDTO(cmt);

    }

    public CommentResponseDTO getCommentById(Long id) {

        return this.convertCommentToDTO(this.commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found comment id = " + id)));
    }

    public CommentResponseDTO updateCommentById(Long id, CommentRequestDTO dto) {
        Comment cmtInDB = this.commentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Not found comment id = " + id));
        cmtInDB.setContent(dto.getContent());
        cmtInDB.setApproved(dto.getIsApproved());
        return this.convertCommentToDTO(this.commentRepository.save(cmtInDB));

    }

}
