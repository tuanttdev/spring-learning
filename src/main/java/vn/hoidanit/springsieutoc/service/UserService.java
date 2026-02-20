package vn.hoidanit.springsieutoc.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.helper.exception.ResourceAlreadyExistsException;
import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.Role;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.RegisterRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.RoleResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.UserFilterRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.UserResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.UserResquestDTO;
import vn.hoidanit.springsieutoc.repository.RoleRepository;
import vn.hoidanit.springsieutoc.repository.UserRepository;
import vn.hoidanit.springsieutoc.service.specification.UserSpecification;

@Service
@RequiredArgsConstructor
public class UserService {

	private final UserRepository userRepository;
	private final RoleRepository roleRepository;
	private final PasswordEncoder passwordEncoder;
	// annotation @RequiredArgsConstructor đã tự động tạo hàm tạo cho các tham số
	// final
	// public UserService(UserRepository userRepository) {
	// this.userRepository = userRepository;
	// }

	public List<UserResponseDTO> fetchUsersWithRole(String roleName) {

		List<UserResponseDTO> usersList = this.userRepository.findByRole_Name(roleName).stream()
				.map(user -> UserResponseDTO.builder()
						.id(user.getId())
						.name(user.getName())
						.address(user.getAddress())
						.role(new RoleResponseDTO(user.getRole().getId(), user.getRole().getName()))
						.build())
				.collect(Collectors.toList());

		return usersList;
	}

	public Page<UserResponseDTO> fetchUsers(Pageable pageable, UserFilterRequestDTO userFilter) {
		// build filter
		Specification<User> specs = Specification.allOf(
				UserSpecification.hasName(userFilter),
				UserSpecification.hasEmail(userFilter),
				UserSpecification.hasAddress(userFilter),
				UserSpecification.hasRoleName(userFilter));

		// specs.and(UserSpecification.hasName(userFilter));

		Page<UserResponseDTO> usersList = this.userRepository.findAll(specs, pageable)
				.map(user -> UserResponseDTO.builder()
						.id(user.getId())
						.name(user.getName())
						.email(user.getEmail())
						.address(user.getAddress())
						.role(new RoleResponseDTO(user.getRole().getId(), user.getRole().getName()))
						.build());

		return usersList;
	}

	public UserResponseDTO convertUserToDTO(User user) {

		return UserResponseDTO.builder()
				.name(user.getName())
				.id(user.getId())
				.email(user.getEmail())
				.address(user.getAddress())
				.role(new RoleResponseDTO(user.getRole().getId(), user.getRole().getName())).build();

	}

	public UserResponseDTO createUser(User user) {
		// check email
		if (this.userRepository.existsByEmail(user.getEmail())) {
			throw new ResourceAlreadyExistsException("Email đã tồn tại: " + user.getEmail());
		}

		// check role
		// todo
		Long roleId = user.getRole().getId();
		String roleName = user.getRole().getName();

		Role roleInDB = this.roleRepository.findByIdOrName(roleId, roleName)
				.orElseThrow(() -> new ResourceNotFoundException("Role không tồn tại" + roleName));

		// hash password
		String hashPassword = this.passwordEncoder.encode(user.getPassword());
		user.setPassword(hashPassword);
		user.setRole(roleInDB);
		// save user to database
		// orm

		return convertUserToDTO(this.userRepository.save(user));

	}

	public void registerNewUser(RegisterRequestDTO inputUser) {
		// check email
		if (this.userRepository.existsByEmail(inputUser.getEmail())) {
			throw new ResourceAlreadyExistsException("Email đã tồn tại: " + inputUser.getEmail());
		}

		// hardcode role = USER
		Role userRole = this.roleRepository.findByIdOrName(null, "USER")
				.orElseThrow(() -> new ResourceNotFoundException("USER Role not found"));
		// check role
		// todo

		// hash password
		String hashPassword = this.passwordEncoder.encode(inputUser.getPassword());

		User user = new User();

		user.setPassword(hashPassword);
		user.setRole(userRole);
		user.setName(inputUser.getName());
		user.setEmail(inputUser.getEmail());
		user.setAddress(inputUser.getAddress());

		// save user to database
		// orm

		this.userRepository.save(user);

	}

	public UserResponseDTO findUserById(int id) {
		User userInDB = this.userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("user not found with id = " + id));
		return convertUserToDTO(userInDB);
	}

	public void updateUser(int id, UserResquestDTO inputUser) {
		User userInDB = this.userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("user not found with id = " + id));

		if (inputUser.getRole() != null) {
			// update role
			userInDB.setRole(inputUser.getRole());
		}
		userInDB.setName(inputUser.getName());
		userInDB.setAddress(inputUser.getAddress());

		this.userRepository.save(userInDB);

	}

	public void deleteUserById(int id) {
		User userInDB = this.userRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("User not found"));
		if (userInDB.getEmail().equals("admin@example.com") || userInDB.getEmail().equals("user@example.com")) {
			throw new ResourceNotFoundException("Xóa rồi lấy gì mà test @.@:" + userInDB.getEmail());
		}
		this.userRepository.deleteById(id);
	}

	public User findUserByEmail(String email) {
		return this.userRepository.findByEmail(email)
				.orElseThrow(() -> new ResourceNotFoundException("Email not found by service."));
	}

}
