package vn.hoidanit.springsieutoc.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.hoidanit.springsieutoc.model.Post;
import vn.hoidanit.springsieutoc.model.Tag;
import vn.hoidanit.springsieutoc.model.User;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findByTagsContains(Tag tag);

    @EntityGraph(attributePaths = "tags")
    Page<Post> findAll(Pageable pageable);

}
