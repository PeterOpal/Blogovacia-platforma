package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import sk.ukf.blogovaciaplatforma.entity.PostTag;

public interface PostTagRepository extends JpaRepository<PostTag, Integer> {
}
