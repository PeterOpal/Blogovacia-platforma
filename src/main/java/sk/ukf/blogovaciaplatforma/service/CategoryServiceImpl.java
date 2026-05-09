package sk.ukf.blogovaciaplatforma.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import sk.ukf.blogovaciaplatforma.dao.CategoryRepository;
import sk.ukf.blogovaciaplatforma.entity.Category;

import java.util.List;
import java.util.Optional;

@Service
public class CategoryServiceImpl implements CategoryService {
    private CategoryRepository categoryRepository;

    @Autowired
    public CategoryServiceImpl(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    @Override
    @Transactional
    public List<Category> getAllCategories() { return categoryRepository.findAll(); }

    @Override
    public Optional<Category> getCategoryById(int id) {
        return categoryRepository.findById(id);
    }

    @Override
    @Transactional
    public Category saveCategory(Category category) {
        return categoryRepository.save(category);
    }

    @Override
    @Transactional
    public void deleteCategoryById(int id) {
        categoryRepository.deleteById(id);
    }

    @Override
    public String findCategoryNameById(int categoryId) {
        return categoryRepository.findCategoryNameById(categoryId);
    }
}
