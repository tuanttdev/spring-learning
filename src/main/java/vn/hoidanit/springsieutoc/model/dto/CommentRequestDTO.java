package vn.hoidanit.springsieutoc.model.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import vn.hoidanit.springsieutoc.model.dto.PostResquestDTO.InputUser;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CommentRequestDTO {

    @NotBlank(message = "content không được để trống")
    private String content;

    private Boolean isApproved;

    @NotNull(message = "user không được để trống")
    @Valid
    private InputUser user;

    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InputUser {
        @NotNull(message = "user.id không được để trống")
        private int id;

    }

    @NotNull(message = "post không được để trống")
    @Valid
    private InputPost post;

    @Setter
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    public static class InputPost {
        @NotNull(message = "post.id không được để trống")
        private Long id;
    }

}
