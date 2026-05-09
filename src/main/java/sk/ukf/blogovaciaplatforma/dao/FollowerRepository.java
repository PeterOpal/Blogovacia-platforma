package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.entity.Follower;
import sk.ukf.blogovaciaplatforma.entity.User;

import java.util.List;

public interface FollowerRepository extends JpaRepository<Follower, Integer> {

    @Query("SELECT CASE WHEN COUNT(f) > 0 THEN TRUE ELSE FALSE END " +
            "FROM Follower f WHERE f.user.id = :userId AND f.followingUser.id = :authorId")
    boolean existsByUserIdAndAuthorId(int userId, int authorId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Follower f WHERE f.user.id = :userId AND f.followingUser.id = :authorId")
    void deleteByUserIdAndAuthorId(@Param("userId") int userId, @Param("authorId") int authorId);

    @Query("SELECT f.followingUser FROM Follower f WHERE f.user.id = :userId")
    List<User> getAuthorsFollowedByUser(@Param("userId") int userId);

    @Query("SELECT f.user FROM Follower f WHERE f.followingUser.id = :authorId")
    List<User> getReadersFollowingAuthor(@Param("authorId") int authorId);

    @Query("SELECT COUNT(f) FROM Follower f WHERE f.followingUser.id = :authorId")
    int countUsersFollowingAuthor(@Param("authorId") int authorId);
}
