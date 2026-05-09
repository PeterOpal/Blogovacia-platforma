package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.blogovaciaplatforma.entity.Tag;

public interface TagRepository extends JpaRepository<Tag, Integer> {

    @Query("SELECT CASE WHEN COUNT(pt) > 0 THEN TRUE ELSE FALSE END " +
            "FROM PostTag pt WHERE pt.tag.id = :tagId")
    boolean existsTagInPosts(@Param("tagId") int tagId);
}
