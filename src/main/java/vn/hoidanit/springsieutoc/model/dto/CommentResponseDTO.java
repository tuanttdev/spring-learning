package vn.hoidanit.springsieutoc.model.dto;

import java.time.Instant;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import lombok.Setter;
import vn.hoidanit.springsieutoc.model.dto.PostResponseDTO.OutputTag;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentResponseDTO {
    private Long id;

    private String content;
    private boolean isApproved;
    private Instant createdAt;

    private Instant updatedAt;
    private int userId;
    private Long postId;

    private String userFullName;
    private String postTitle;

}
