package com.example.backend.service.facade;

import com.example.backend.dto.category.CategoryRequest;
import com.example.backend.dto.category.CategoryResponse;

import java.util.List;

public interface CategoryService {

    List<CategoryResponse> findAllForCurrentUser();

    CategoryResponse findById(Long id);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);

    void delete(Long id);
}
