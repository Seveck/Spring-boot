package com.taskflow.api.services;

import com.taskflow.api.dto.CategoryRequestDTO;
import com.taskflow.api.dto.CategoryResponseDTO;
import com.taskflow.api.exception.DuplicateResourceException;
import com.taskflow.api.exception.ResourceNotFoundException;
import com.taskflow.api.model.Category;
import com.taskflow.api.repository.CategoryRepository;
import org.hibernate.exception.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository){
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryResponseDTO> getAllCategorys(){
        return categoryRepository.findAll().stream().map(CategoryResponseDTO::fromEntity).toList();
    }

    public CategoryResponseDTO createCategory(CategoryRequestDTO requestDTO){
        String name = requestDTO.name();
        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw duplicateCategory();
        }

        return saveCategory(new Category(name, requestDTO.description()));
    }

    @Transactional
    public CategoryResponseDTO updateCategory(Long id, CategoryRequestDTO requestDTO) {
        Category category = findCategory(id);
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(requestDTO.name(), id)) {
            throw duplicateCategory();
        }

        category.setName(requestDTO.name());
        category.setDescription(requestDTO.description());
        return saveCategory(category);
    }

    @Transactional
    public void deleteCategory(Long id) {
        categoryRepository.delete(findCategory(id));
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No se encontró la categoría con ID " + id));
    }

    private CategoryResponseDTO saveCategory(Category category) {
        try {
            return CategoryResponseDTO.fromEntity(categoryRepository.saveAndFlush(category));
        } catch (DataIntegrityViolationException ex) {
            // La restricción única también cubre solicitudes simultáneas.
            if (ex.getCause() instanceof ConstraintViolationException violation
                    && violation.getKind() == ConstraintViolationException.ConstraintKind.UNIQUE) {
                throw duplicateCategory();
            }
            throw ex;
        }
    }

    private DuplicateResourceException duplicateCategory() {
        return new DuplicateResourceException("Ya existe una categoría con ese nombre");
    }
}
