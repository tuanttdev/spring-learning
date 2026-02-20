/*
 * Author: Hỏi Dân IT - @hoidanit 
 *
 * This source code is developed for the course
 * "Java Spring Siêu Tốc - Tự Học Java Spring Từ Số 0 Dành Cho Beginners từ A tới Z".
 * It is intended for educational purposes only.
 * Unauthorized distribution, reproduction, or modification is strictly prohibited.
 *
 * Copyright (c) 2025 Hỏi Dân IT. All Rights Reserved.
 */

package vn.hoidanit.springsieutoc.controller;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.UserFilterRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.UserResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.UserResquestDTO;
import vn.hoidanit.springsieutoc.service.UserService;
import org.springframework.web.bind.annotation.PutMapping;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.helper.PageResponse;

@RestController
@RequiredArgsConstructor
public class UserController {

	// unit test
	private final UserService userService;

	@PostMapping("/users")
	public ResponseEntity<ApiResponse<UserResponseDTO>> createUser(@Valid @RequestBody User inputUser) {
		// System.out.println(inputUser);
		UserResponseDTO userInDB = this.userService.createUser(inputUser);
		return ApiResponse.created(userInDB);
	}

	@GetMapping("/users")
	// @PreAuthorize("hasRole('ADMIN')")
	public ResponseEntity<?> getAllUsers(
			UserFilterRequestDTO userFilter,
			Pageable pageable) {
		// System.out.println(inputUser);
		// Sort s = Sort.by(Sort.Direction.DESC, "id");
		// Pageable pageable = PageRequest.of(page - 1, size, s);

		Page<UserResponseDTO> users = null;
		System.out.println(userFilter);
		users = this.userService.fetchUsers(pageable, userFilter);
		return ApiResponse.success(PageResponse.from(users));
	}

	@GetMapping("/users/{id}")
	public ResponseEntity<ApiResponse<UserResponseDTO>> getUserById(@PathVariable int id) {

		UserResponseDTO user = this.userService.findUserById(id);
		return ApiResponse.success(user);
	}

	@PutMapping("users/{id}")
	public ResponseEntity<ApiResponse<String>> updateUserById(
			@PathVariable int id,
			@RequestBody UserResquestDTO inputUser) {

		this.userService.updateUser(id, inputUser);

		return ApiResponse.success("Update success");
	}

	@DeleteMapping("users/{id}")
	public ResponseEntity<ApiResponse<String>> deleteUserById(
			@PathVariable int id) {

		this.userService.deleteUserById(id);
		return ApiResponse.success(null, "Delete success");

	}

}
