package vn.hoidanit.springsieutoc.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.repository.LessonRepository;
import vn.hoidanit.springsieutoc.repository.PostRepository;
import vn.hoidanit.springsieutoc.repository.TopicRepository;
import vn.hoidanit.springsieutoc.helper.exception.ResourceAlreadyExistsException;
import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.Lesson;
import vn.hoidanit.springsieutoc.model.Post;
import vn.hoidanit.springsieutoc.model.Topic;

@Service
@RequiredArgsConstructor
public class TopicService {
    public final TopicRepository topicRepository;
    public final LessonRepository lessonRepository;

    public Page<Topic> fetchTopics(Pageable pageable) {
        Page<Topic> topics = this.topicRepository.findAll(pageable).map(topic -> {
            return new Topic(topic.getId(), topic.getName(), topic.getDescription(), null);
        });
        return topics;
    }

    // public Topic findTopicByName(String name) {
    // return this.topicRepository.findByNameTrimmed(name)
    // .orElseThrow(() -> new EntityNotFoundException("not found Topic name = " +
    // name));
    // }

    public Topic findTopicById(int id) {
        return this.topicRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("not found Topic id = " +
                        id));
    }

    public Topic createTopic(Topic inputTopic) {
        if (this.topicRepository.existsByName(inputTopic.getName())) {
            throw new ResourceAlreadyExistsException("Topic name = " + inputTopic.getName() + " is already exist.");
        }

        return this.topicRepository.save(inputTopic);
    }

    public Topic updateTopic(int id, Topic inputTopic) {
        if (this.topicRepository.existsByName(inputTopic.getName())) {
            throw new ResourceAlreadyExistsException("Topic name = " + inputTopic.getName() + " is already exist.");
        }
        Topic topicInDB = this.topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic id = " + id + " is not exist."));

        // update topic
        topicInDB.setName(inputTopic.getName());
        topicInDB.setDescription(inputTopic.getDescription());
        return this.topicRepository.save(topicInDB);

    }

    public void deleteTopic(int id) {

        Topic topicToDelete = this.topicRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Topic không tồn tại với id =" + id));
        List<Lesson> lessonsToUpdate = this.lessonRepository.findByTopicId(topicToDelete.getId());

        for (Lesson lesson : lessonsToUpdate) {
            lesson.setTopic(null);

            this.lessonRepository.save(lesson);
        }
        this.topicRepository.deleteById(id);
    }

}
