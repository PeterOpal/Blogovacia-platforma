package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.blogovaciaplatforma.entity.Comment;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Integer> {

    @Query("SELECT CASE WHEN COUNT(c) > 0 THEN true ELSE false END FROM Comment c WHERE c.user.id = :userId AND c.post.id = :postId")
    boolean existsByUserIdAndPostId(@Param("userId") int userId, @Param("postId") int postId);

    @Query("SELECT c FROM Comment c WHERE c.user.id = :readerId ORDER BY c.created_at DESC")
    List<Comment> getCommentsByReaderId(@Param("readerId") int readerId, Pageable pageable);
}
