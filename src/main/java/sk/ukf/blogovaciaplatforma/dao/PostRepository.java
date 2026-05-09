package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.blogovaciaplatforma.entity.Post;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Integer> {

    @Query("SELECT p FROM Post p WHERE p.activePost = true")
    Page<Post> findByActiveTrue(Pageable pageable);

    @Query("SELECT p FROM Post p WHERE p.activePost = true AND p.category.id = :categoryId")
    Page<Post> findByCategoryId(@Param("categoryId") int categoryId, Pageable pageable);

    //recommended posts
    @Query(value = "SELECT p FROM Post p WHERE p.activePost=true AND p.category.id = :categoryId AND p.id != :excludePostId ORDER BY RAND()")
    Page<Post> findByCategoryIdAndIdNot(@Param("categoryId") int categoryId, @Param("excludePostId") int excludePostId, Pageable pageable);

    List<Post> findByAuthorId(int authorId);

    @Query("SELECT CASE WHEN COUNT(p) > 0 THEN TRUE ELSE FALSE END FROM Post p WHERE p.category.id = :categoryId")
    boolean existsByCategoryId(@Param("categoryId") int categoryId);

    @Query("SELECT p FROM Post p WHERE p.author.id = :authorId AND p.activePost = true")
    List<Post> findActivePostsByAuthorId(@Param("authorId") int authorId);

    //searchBar
    @Query("SELECT p FROM Post p WHERE p.activePost = true AND LOWER(p.postTitle) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Post> searchByTitle(@Param("keyword") String keyword, Pageable pageable);

    //searchBar (category)
    @Query("SELECT p FROM Post p WHERE p.activePost = true AND LOWER(p.postTitle) LIKE LOWER(CONCAT('%', :keyword, '%')) AND p.category.id = :catId")
    Page<Post> searchByTitleAndCategory(@Param("keyword") String keyword, @Param("catId") int catId, Pageable pageable);
}
