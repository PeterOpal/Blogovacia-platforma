package sk.ukf.blogovaciaplatforma.service;

import sk.ukf.blogovaciaplatforma.entity.Category;

import java.util.List;
import java.util.Optional;

public interface CategoryService {
    List<Category> getAllCategories();
    Optional<Category> getCategoryById(int id);
    Category saveCategory(Category category);
    void deleteCategoryById(int id);
    String findCategoryNameById(int categoryId);
}
