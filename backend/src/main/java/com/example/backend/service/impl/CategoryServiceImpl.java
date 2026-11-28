package com.example.backend.service.impl;

import com.example.backend.dao.CategoryDao;
import com.example.backend.dao.TaskDao;
import com.example.backend.dto.category.CategoryRequest;
import com.example.backend.dto.category.CategoryResponse;
import com.example.backend.entity.Category;
import com.example.backend.entity.Task;
import com.example.backend.entity.User;
import com.example.backend.exception.BusinessException;
import com.example.backend.exception.ResourceNotFoundException;
import com.example.backend.service.facade.AuthService;
import com.example.backend.service.facade.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryDao categoryDao;
    private final TaskDao taskDao;
    private final AuthService authService;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> findAllForCurrentUser() {
        User currentUser = authService.getCurrentUser();
        return categoryDao.findByUserIdOrderByNameAsc(currentUser.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CategoryResponse findById(Long id) {
        Category category = getOwnedCategory(id);
        return toResponse(category);
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        User currentUser = authService.getCurrentUser();
        String trimmedName = request.getName().trim();
        if (categoryDao.existsByNameIgnoreCaseAndUserId(trimmedName, currentUser.getId())) {
            throw new BusinessException("Category with this name already exists", HttpStatus.CONFLICT);
        }

        Category category = Category.builder()
                .name(trimmedName)
                .color(request.getColor())
                .description(request.getDescription())
                .user(currentUser)
                .build();

        return toResponse(categoryDao.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = getOwnedCategory(id);
        String trimmedName = request.getName().trim();
        if (!category.getName().equalsIgnoreCase(trimmedName)
                && categoryDao.existsByNameIgnoreCaseAndUserId(trimmedName, category.getUser().getId())) {
            throw new BusinessException("Category with this name already exists", HttpStatus.CONFLICT);
        }

        category.setName(trimmedName);
        category.setColor(request.getColor());
        category.setDescription(request.getDescription());
        return toResponse(categoryDao.save(category));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Category category = getOwnedCategory(id);
        List<Task> linkedTasks = taskDao.findByUserIdAndCategoryIdOrderByCreatedAtDesc(
                category.getUser().getId(),
                category.getId()
        );
        for (Task task : linkedTasks) {
            task.setCategory(null);
        }
        taskDao.saveAll(linkedTasks);
        categoryDao.delete(category);
    }

    private Category getOwnedCategory(Long id) {
        User currentUser = authService.getCurrentUser();
        return categoryDao.findByIdAndUserId(id, currentUser.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category", "id", id));
    }

    private CategoryResponse toResponse(Category category) {
        int taskCount = category.getTasks() != null ? category.getTasks().size() : 0;
        return CategoryResponse.builder()
                .id(category.getId())
                .name(category.getName())
                .color(category.getColor())
                .description(category.getDescription())
                .taskCount(taskCount)
                .createdAt(category.getCreatedAt())
                .updatedAt(category.getUpdatedAt())
                .build();
    }
}
