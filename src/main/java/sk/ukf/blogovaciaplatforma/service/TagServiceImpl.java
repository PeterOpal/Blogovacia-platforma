package sk.ukf.blogovaciaplatforma.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.TagRepository;
import sk.ukf.blogovaciaplatforma.entity.Tag;

import java.util.List;
import java.util.Optional;

@Service
public class TagServiceImpl implements TagService {

    private TagRepository tagRepository;

    @Autowired
    public TagServiceImpl(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    @Override
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    @Override
    public List<Tag> getTagsByIds(List<Integer> tagIds){
        return tagRepository.findAllById(tagIds);
    }

    @Override
    public Optional<Tag> getTagById(int tagId) {
        return tagRepository.findById(tagId);
    }

    @Override
    @Transactional
    public Tag saveTag(Tag tag) {
        return tagRepository.save(tag);
    }

    @Override
    public boolean existsTagInPosts(int tagId) {
        return tagRepository.existsTagInPosts(tagId);
    }

    @Override
    @Transactional
    public void deleteTag(int tagId) {
        tagRepository.deleteById(tagId);
    }
}
