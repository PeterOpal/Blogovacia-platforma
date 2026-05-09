package sk.ukf.blogovaciaplatforma.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import sk.ukf.blogovaciaplatforma.entity.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer> {

    @Query("SELECT c.categoryName FROM Category c WHERE c.id = :categoryId")
    String findCategoryNameById(@Param("categoryId") int categoryId);

}
