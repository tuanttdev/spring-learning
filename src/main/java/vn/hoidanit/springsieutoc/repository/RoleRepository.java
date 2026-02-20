package vn.hoidanit.springsieutoc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.hoidanit.springsieutoc.model.Role;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
	Optional<Role> findByName(String name);

	Boolean existsByName(String name);

	Boolean existsByNameAndIdNot(String name, long id);

	Optional<Role> findById(Long id);

	Optional<Role> findByIdOrName(Long id, String name);
}
