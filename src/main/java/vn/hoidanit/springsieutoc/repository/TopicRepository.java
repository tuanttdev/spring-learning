package vn.hoidanit.springsieutoc.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import vn.hoidanit.springsieutoc.model.Topic;

@Repository
public interface TopicRepository extends JpaRepository<Topic, Integer> {
	Optional<Topic> findByName(String name);

	Boolean existsByName(String name);

	Boolean existsByNameAndIdNot(String name, Integer id);

	Optional<Topic> findById(Integer id);

	Optional<Topic> findByIdOrName(Integer id, String name);
}
