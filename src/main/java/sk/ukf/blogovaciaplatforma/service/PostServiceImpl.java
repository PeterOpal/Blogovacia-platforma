package sk.ukf.blogovaciaplatforma.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.PostRepository;
import sk.ukf.blogovaciaplatforma.entity.Post;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

@Service
public class PostServiceImpl implements PostService {
    private PostRepository postRepository;

    @Autowired
    public PostServiceImpl(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    @Override
    public List<Post> getAllPosts() {
        return postRepository.findAll();
    }

    @Override
    public Optional<Post> getPostById(int id){
        return postRepository.findById(id);
    }

    @Override
    @Transactional
    public Post savePost(Post post) {
        return postRepository.save(post);
    }

    @Override
    @Transactional
    public void deletePost(int id) {
        postRepository.deleteById(id);
    }

    @Override
    public Page<Post> getActivePosts(int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return postRepository.findByActiveTrue(pageable);
        //return postRepository.findByActiveTrue();
    }

    @Override
    public Page<Post> findByCategoryId(int categoryId, int pageNumber, int pageSize) {
        Pageable pageable = PageRequest.of(pageNumber, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        //return postRepository.findByCategoryId(categoryId);
        return postRepository.findByCategoryId(categoryId, pageable);
    }

    @Override
    public List<Post> getRecommendedPosts(int categoryId, int excludePostId) {
        Pageable limit = PageRequest.of(0, 3);
        return postRepository.findByCategoryIdAndIdNot(categoryId, excludePostId, limit).getContent();
    }

    @Override
    public List<Post> getPostsByAuthorId(int authorId) {
        return postRepository.findByAuthorId(authorId);
    }

    @Override
    public boolean existsPostByCategoryId(int categoryId) {
        return postRepository.existsByCategoryId(categoryId);
    }

    @Override
    public List<Post> getActivePostsByAuthorId(int authorId) {
        return postRepository.findActivePostsByAuthorId(authorId);
    }

    @Override
    public Page<Post> searchByTitle(String keyword, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return postRepository.searchByTitle(keyword, pageable);
    }

    @Override
    public Page<Post> searchByTitleAndCategory(String keyword, int categoryId, int page, int pageSize){
        Pageable pageable = PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"));
        return postRepository.searchByTitleAndCategory(keyword, categoryId, pageable);
    }
}
