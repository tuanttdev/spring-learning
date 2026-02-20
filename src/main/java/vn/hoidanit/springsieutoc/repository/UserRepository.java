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

package vn.hoidanit.springsieutoc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
// import org.springframework.data.jpa.repository.NativeQuery;
// import org.springframework.data.jpa.repository.Query;
// import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import vn.hoidanit.springsieutoc.model.User;

@Repository
public interface UserRepository extends JpaRepository<User, Integer>, JpaSpecificationExecutor<User> {
	Optional<User> findByName(String name);

	Optional<User> findById(Integer id);

	Optional<User> findByNameAndEmail(String name, String email);

	Boolean existsByEmail(String email);

	List<User> findByRole_Name(String roleName);

	Optional<User> findByEmail(String name);

	@EntityGraph(attributePaths = "role")
	Page<User> findAll(Specification<User> specs, Pageable pageable);

	// @Query("select u from User u")
	// List<User> findAllUsers();

	// @Query("""
	// select u from User u
	// where lower(u.username) like lower(concat('%', :kw, '%'))
	// """) // JPQL con lai giữa native sql và hướng đối tượng

	// List<User> searchByUsername(@Param("kw") String keyword);

	// @NativeQuery(value = " select * from users where status = :status")
	// List<User> searchByStatus(String status);
	// // native query cho hiệu năng tốt hơn query bằng hướng đối tượng, do hướng
	// đối
	// // tượng cần phải convert lại vể native query. Nhưng thằng native query thì
	// lại
	// // bị phụ thuộc vào từng loại dabase. còn thằng kia nó đã lo bằng thư viện
	// rồi.

}
