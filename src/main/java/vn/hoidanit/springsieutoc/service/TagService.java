package vn.hoidanit.springsieutoc.service;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import vn.hoidanit.springsieutoc.repository.PostRepository;
import vn.hoidanit.springsieutoc.repository.TagRepository;
import vn.hoidanit.springsieutoc.helper.exception.ResourceAlreadyExistsException;
import vn.hoidanit.springsieutoc.helper.exception.ResourceNotFoundException;
import vn.hoidanit.springsieutoc.model.Post;
import vn.hoidanit.springsieutoc.model.Tag;

@Service
@RequiredArgsConstructor
public class TagService {
    public final TagRepository tagRepository;
    public final PostRepository postRepository;

    public Page<Tag> fetchTags(Pageable pageable) {
        Page<Tag> tags = this.tagRepository.findAll(pageable).map(tag -> {
            return new Tag(tag.getId(), tag.getName(), null);
        });
        return tags;
    }

    public Tag findTagByName(String name) {
        return this.tagRepository.findByNameTrimmed(name)
                .orElseThrow(() -> new EntityNotFoundException("not found Tag name = " + name));
    }

    public Tag findTagById(long id) {
        return this.tagRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("not found Tag id = " + id));
    }

    public Tag createTag(Tag inputTag) {
        // Optional<Tag> tagInDB =
        // this.tagRepository.findByNameTrimmed(inputTag.getName());
        // tagInDB.isPresent()
        if (this.tagRepository.existsByName(inputTag.getName())) {
            throw new ResourceAlreadyExistsException("Tag name = " + inputTag.getName() + " is already exist.");
        }

        return this.tagRepository.save(inputTag);
    }

    public Tag updateTag(long id, Tag inputTag) {
        if (this.tagRepository.existsByName(inputTag.getName())) {
            throw new ResourceAlreadyExistsException("Tag name = " + inputTag.getName() + " is already exist.");
        }
        Tag tagInDB = this.tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag id = " + id + " is not exist."));

        // update tag
        tagInDB.setName(inputTag.getName());
        return this.tagRepository.save(tagInDB);

    }

    public void deleteTag(long id) {

        Tag tagToDelete = this.tagRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Tag không tồn tại với id =" + id));
        List<Post> postsToUpdate = this.postRepository.findByTagsContains(tagToDelete);

        for (Post post : postsToUpdate) {
            post.getTags().remove(tagToDelete);

            this.postRepository.save(post);
        }
        this.tagRepository.deleteById(id);
    }

}
