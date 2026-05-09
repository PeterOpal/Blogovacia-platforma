package sk.ukf.blogovaciaplatforma.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.query.Param;
import sk.ukf.blogovaciaplatforma.entity.Post;

import java.util.List;
import java.util.Optional;

public interface PostService {
    List<Post> getAllPosts();
    Optional<Post> getPostById(int id);
    Post savePost(Post post);
    void deletePost(int id);

    Page<Post> getActivePosts(int pageNumber, int pageSize);
    Page<Post> findByCategoryId(int categoryId, int pageNumber, int pageSize);
    List<Post> getRecommendedPosts(int categoryId, int excludePostId);
    List<Post> getPostsByAuthorId(int authorId);
    List<Post> getActivePostsByAuthorId(int authorId);
    boolean existsPostByCategoryId(int catId);
    Page<Post> searchByTitle(String keyword, int page, int pageSize);
    Page<Post> searchByTitleAndCategory(String keyword, int categoryId, int page, int pageSize);
}
