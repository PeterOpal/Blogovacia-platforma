package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.blogovaciaplatforma.entity.Like;

import java.util.Optional;

public interface LikeRepository extends JpaRepository<Like, Integer> {
    Optional<Like> findByPostIdAndUserId(int postId, int userId);
}
