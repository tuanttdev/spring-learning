package vn.hoidanit.springsieutoc.controller;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import vn.hoidanit.springsieutoc.helper.ApiResponse;
import vn.hoidanit.springsieutoc.helper.PageResponse;
import vn.hoidanit.springsieutoc.service.TopicService;
import vn.hoidanit.springsieutoc.model.Topic;
import java.util.List;

@RestController
public class TopicController {
    private final TopicService topicService;

    public TopicController(TopicService topicService) {
        this.topicService = topicService;
    }

    @GetMapping("/topics")
    public ResponseEntity<?> getAllTopic(Pageable pageable) {
        Page<Topic> topics = this.topicService.fetchTopics(pageable);
        return ApiResponse.success(PageResponse.from(topics));
    }

    // @GetMapping("/topics/{name}")
    // public ResponseEntity<ApiResponse<Topic>> findTopicByName(@PathVariable
    // String
    // name) {
    // Topic tag = this.topicService.findTopicByName(name);
    // return ApiResponse.success(tag);
    // }

    @GetMapping("/topics/{id}")
    public ResponseEntity<ApiResponse<Topic>> findTopicById(@PathVariable Integer id) {
        Topic tag = this.topicService.findTopicById(id);
        return ApiResponse.success(tag);
    }

    @PostMapping("/topics")
    public ResponseEntity<ApiResponse<Topic>> createTopic(@Valid @RequestBody Topic inputTopic) {
        Topic tagInDB = this.topicService.createTopic(inputTopic);
        return ApiResponse.created(tagInDB);

    }

    @PutMapping("/topics/{id}")
    public ResponseEntity<ApiResponse<Topic>> updateTopic(@PathVariable Integer id,
            @Valid @RequestBody Topic inputTopic) {
        Topic tagInDB = this.topicService.updateTopic(id, inputTopic);
        return ApiResponse.success(tagInDB);

    }

    @DeleteMapping("/topics/{id}")
    public ResponseEntity<ApiResponse<String>> deleteTopic(@PathVariable Integer id) {
        this.topicService.deleteTopic(id);
        return ApiResponse.success("OK");
    }

}
