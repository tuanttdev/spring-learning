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

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import vn.hoidanit.springsieutoc.config.JwtService;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.model.RefreshToken;
import vn.hoidanit.springsieutoc.model.User;
import vn.hoidanit.springsieutoc.model.dto.ExchangeTokenResponse;
import vn.hoidanit.springsieutoc.model.dto.LoginRequestDTO;
import vn.hoidanit.springsieutoc.model.dto.LoginResponseDTO;
import vn.hoidanit.springsieutoc.model.dto.RegisterRequestDTO;
import vn.hoidanit.springsieutoc.service.RefreshTokenService;
import vn.hoidanit.springsieutoc.service.UserService;

import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;

@RestController
@RequiredArgsConstructor
@Slf4j
public class AuthController {

	// private static final Logger log =
	// LoggerFactory.getLogger(AuthController.class); // lombok tự sinh ra đoạn này

	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	private final UserService userService;
	private final RefreshTokenService refreshTokenService;

	@Value("${hoidanit.jwt.refresh-token-validity-in-seconds}")
	private Long refreshTokenExpiration;

	@PostMapping("/auth/login")
	public ResponseEntity<?> postLogin(@Valid @RequestBody LoginRequestDTO dto) {

		UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(dto.getUsername(),
				dto.getPassword());

		log.error("hello world with username = {} and password = {} ", dto.getUsername(), dto.getPassword());

		Authentication authentication = authenticationManager.authenticate(authToken);

		User currentUser = this.userService.findUserByEmail(authentication.getName());

		String accessToken = this.jwtService.createAccessToken(authentication, currentUser.getId());
		String refreshToken = this.jwtService.createRefreshToken(currentUser);
		LoginResponseDTO res = new LoginResponseDTO();
		res.setAccessToken(accessToken);
		res.setUser(new LoginResponseDTO.UserLogin(currentUser.getId(), authentication.getName(),
				this.jwtService.getScope(authentication)));
		res.setRefreshToken(refreshToken);

		// set cookie
		ResponseCookie resCookies = ResponseCookie
				.from("refreshToken", refreshToken)
				.httpOnly(true)
				.secure(true) // bật nếu bạn dùng HTTPS
				.path("/") // cookie gửi mọi request
				.maxAge(refreshTokenExpiration)
				// .sameSite("None") // nếu FE/BE khác domain → cần "None"
				.build();
		ApiResponse<LoginResponseDTO> finalData = new ApiResponse<>(HttpStatus.OK, "", res, "");

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, resCookies.toString()).body(finalData);

	}

	@PostMapping("auth/refresh")
	public ResponseEntity<?> postRefreshToken(@RequestParam("token") String refreshToken) {
		// TODO: process POST request

		ExchangeTokenResponse res = this.jwtService.handleExchangeToken(refreshToken);
		return ApiResponse.success(res);
	}

	@PostMapping("/auth/refresh-with-cookie")
	public ResponseEntity<?> postRefreshTokenWithCookie(@CookieValue(required = false) String refreshToken) {
		// TODO: process POST request

		ExchangeTokenResponse res = this.jwtService.handleExchangeToken(refreshToken);

		// set cookie
		ResponseCookie resCookies = ResponseCookie
				.from("refreshToken", res.getRefreshToken())
				.httpOnly(true)
				.secure(true) // bật nếu bạn dùng HTTPS
				.path("/") // cookie gửi mọi request
				.maxAge(refreshTokenExpiration)
				// .sameSite("None") // nếu FE/BE khác domain → cần "None"
				.build();

		ApiResponse<ExchangeTokenResponse> finalData = new ApiResponse<>(HttpStatus.OK, "", res, "");

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, resCookies.toString()).body(finalData);

	}

	@GetMapping("/auth/account")
	public ResponseEntity<?> getAccount() {

		Authentication auth = SecurityContextHolder.getContext().getAuthentication();

		Jwt jwt = (Jwt) auth.getPrincipal();

		String userId = jwt.getClaimAsString("id");
		String username = jwt.getSubject();
		String role = jwt.getClaimAsString("scope");

		LoginResponseDTO.UserLogin user = new LoginResponseDTO.UserLogin();
		user.setId(Integer.valueOf(userId));
		user.setUsername(username);
		user.setRole(role);
		return ApiResponse.success(user);
	}

	@PostMapping("/auth/logout")
	public ResponseEntity<?> postLogout(@AuthenticationPrincipal Jwt jwt,
			@CookieValue(required = false) String refreshToken) {
		// TODO: process POST request
		String userId = jwt.getClaimAsString("id");
		String username = jwt.getSubject();

		// remove refresh token in database

		RefreshToken currentTokenInDB = this.refreshTokenService.findByToken(refreshToken);

		this.refreshTokenService.deleteById(currentTokenInDB.getId());

		// remove refresh token cookie
		ResponseCookie deleteSpringCookie = ResponseCookie.from("refreshToken", null)
				.httpOnly(true)
				.secure(true)
				.path("/")
				.maxAge(0)
				.build();

		ApiResponse<String> finalData = new ApiResponse<>(HttpStatus.OK, "", "ok", "");

		return ResponseEntity.ok().header(HttpHeaders.SET_COOKIE, deleteSpringCookie.toString()).body(finalData);

	}

	@PostMapping("/auth/register")
	public ResponseEntity<?> postRegister(@Valid @RequestBody RegisterRequestDTO inputUser) {
		// TODO: process POST request
		this.userService.registerNewUser(inputUser);
		return ApiResponse.success("ok");

	}
}
