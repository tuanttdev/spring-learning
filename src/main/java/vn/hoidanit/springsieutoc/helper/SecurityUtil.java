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

package vn.hoidanit.springsieutoc.helper;

import java.util.Optional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.jwt.Jwt;

public class SecurityUtil {

	public static Optional<String> getCurrentUsernameLogin() {
		Authentication authentication = getAuthentication();
		return Optional.ofNullable(extractUsername(authentication));
	}

	public static Optional<Integer> getCurrentIdLogin() {
		Authentication authentication = getAuthentication();
		return extractUserId(authentication);
	}

	private static Authentication getAuthentication() {
		return SecurityContextHolder.getContext().getAuthentication();
	}

	private static String extractUsername(Authentication authentication) {
		if (authentication == null) {
			return null;
		}

		Object principal = authentication.getPrincipal();

		if (principal instanceof UserDetails springSecurityUser) {
			return springSecurityUser.getUsername();
		}

		if (principal instanceof Jwt jwt) {
			return jwt.getSubject();
		}

		if (principal instanceof String s) {
			return s;
		}

		return null;
	}

	private static Optional<Integer> extractUserId(Authentication authentication) {
		if (authentication == null) {
			return Optional.empty();
		}

		Object principal = authentication.getPrincipal();

		if (principal instanceof Jwt jwt) {
			String idClaim = jwt.getClaimAsString("id");
			if (idClaim == null) {
				return Optional.empty();
			}
			try {
				return Optional.of(Integer.parseInt(idClaim));
			} catch (NumberFormatException ex) {
				return Optional.empty();
			}
		}

		return Optional.empty();
	}
}
