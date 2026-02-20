package vn.hoidanit.springsieutoc.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.helper.PageResponse;
import vn.hoidanit.springsieutoc.service.RoleService;
import vn.hoidanit.springsieutoc.model.Role;
import java.util.List;

@RestController
@RequiredArgsConstructor
public class RoleController {
    private final RoleService roleService;

    @GetMapping("/roles")
    public ResponseEntity<?> getAllRole(Pageable pageable) {

        Page<Role> roles = this.roleService.fetchRoles(pageable);
        return ApiResponse.success(PageResponse.from(roles));
    }

    // @GetMapping("/tags/{name}")
    // public ResponseEntity<ApiResponse<Tag>> findTagByName(@PathVariable String
    // name) {
    // Tag tag = this.tagService.findTagByName(name);
    // return ApiResponse.success(tag);
    // }

    @GetMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<Role>> findRoleById(@PathVariable long id) {
        Role role = this.roleService.findRoleById(id);
        return ApiResponse.success(role);
    }

    @PostMapping("/roles")
    public ResponseEntity<ApiResponse<Role>> createTag(@Valid @RequestBody Role inputRole) {
        Role roleInDB = this.roleService.createRole(inputRole);
        return ApiResponse.created(roleInDB);

    }

    @PutMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<Role>> updateRole(@PathVariable long id,
            @Valid @RequestBody Role inputRole) {
        Role roleInDB = this.roleService.updateRole(id, inputRole);
        return ApiResponse.success(roleInDB);

    }

    @DeleteMapping("/roles/{id}")
    public ResponseEntity<ApiResponse<String>> deleteRole(@PathVariable long id) {
        this.roleService.deleteRole(id);
        return ApiResponse.success(null);
    }

}
