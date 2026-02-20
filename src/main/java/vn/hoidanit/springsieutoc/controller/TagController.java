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
import vn.hoidanit.springsieutoc.service.TagService;
import vn.hoidanit.springsieutoc.model.Tag;
import java.util.List;

@RestController
public class TagController {
    private final TagService tagService;

    public TagController(TagService tagService) {
        this.tagService = tagService;
    }

    @GetMapping("/tags")
    public ResponseEntity<?> getAllTag(Pageable pageable) {
        Page<Tag> tags = this.tagService.fetchTags(pageable);
        return ApiResponse.success(PageResponse.from(tags));
    }

    // @GetMapping("/tags/{name}")
    // public ResponseEntity<ApiResponse<Tag>> findTagByName(@PathVariable String
    // name) {
    // Tag tag = this.tagService.findTagByName(name);
    // return ApiResponse.success(tag);
    // }

    @GetMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<Tag>> findTagById(@PathVariable Long id) {
        Tag tag = this.tagService.findTagById(id);
        return ApiResponse.success(tag);
    }

    @PostMapping("/tags")
    public ResponseEntity<ApiResponse<Tag>> createTag(@Valid @RequestBody Tag inputTag) {
        Tag tagInDB = this.tagService.createTag(inputTag);
        return ApiResponse.created(tagInDB);

    }

    @PutMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<Tag>> updateTag(@PathVariable Long id, @Valid @RequestBody Tag inputTag) {
        Tag tagInDB = this.tagService.updateTag(id, inputTag);
        return ApiResponse.success(tagInDB);

    }

    @DeleteMapping("/tags/{id}")
    public ResponseEntity<ApiResponse<String>> deleteTag(@PathVariable Long id) {
        this.tagService.deleteTag(id);
        return ApiResponse.success("OK");
    }

}
