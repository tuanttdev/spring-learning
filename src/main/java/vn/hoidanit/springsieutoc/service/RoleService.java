package vn.hoidanit.springsieutoc.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.exception.ResourceAlreadyExistsException;
import vn.hoidanit.springsieutoc.model.Role;
import vn.hoidanit.springsieutoc.repository.RoleRepository;

@Service
@RequiredArgsConstructor
public class RoleService {
    public final RoleRepository roleRepository;

    public Page<Role> fetchRoles(Pageable pageable) {

        Page<Role> roles = this.roleRepository.findAll(pageable).map(role -> {
            return new Role(role.getId(), role.getName(), role.getDescription(), null);
        });
        return roles;
    }

    public Role findRoleByName(String name) {
        return this.roleRepository.findByName(name)
                .orElseThrow(() -> new EntityNotFoundException("not found Role name = " + name));
    }

    public Role findRoleById(Long id) {
        return this.roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("not found Role id = " + id));
    }

    public Role createRole(Role inputRole) {
        if (this.roleRepository.existsByName(inputRole.getName())) {
            throw new ResourceAlreadyExistsException("Role name = " + inputRole.getName() + " is already exist.");
        }
        return this.roleRepository.save(inputRole);
    }

    public Role updateRole(Long id, Role updateRole) {

        Role roleInDB = this.roleRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("not found Role id = " + id));

        if (roleInDB.getName().equals(updateRole.getName())) {
            roleInDB.setDescription(updateRole.getDescription());
        } else {
            if (this.roleRepository.existsByNameAndIdNot(updateRole.getName(), id)) {
                throw new ResourceAlreadyExistsException("Role name = " + updateRole.getName() + " is already exist.");
            }
            roleInDB.setName(updateRole.getName());
            roleInDB.setDescription(updateRole.getDescription());
            roleInDB.setUsers(null);
        }

        return this.roleRepository.save(roleInDB);
    }

    public void deleteRole(Long id) {
        this.roleRepository.deleteById(id);
    }
}
