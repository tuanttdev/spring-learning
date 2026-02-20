package vn.hoidanit.springsieutoc.model.dto;

import vn.hoidanit.springsieutoc.model.Role;
import vn.hoidanit.springsieutoc.model.dto.RoleResponseDTO;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserResquestDTO {
    @NotBlank(message = "name không được để trống")
    private String name;

    @NotBlank(message = "address không được để trống")
    private String address;

    private Role role;

}
