package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.entity.Tag;


import java.util.List;
import java.util.Optional;

public interface TagService {
    List<Tag> getAllTags();
    List<Tag> getTagsByIds(List<Integer> tagIds);
    Optional<Tag> getTagById(int tagId);
    Tag saveTag(Tag tag);
    boolean existsTagInPosts(int tagId);
    void deleteTag(int tagId);
}
