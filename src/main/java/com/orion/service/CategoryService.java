/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.service;

import com.orion.entity.Category;
import com.orion.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import com.orion.event.DataChangedEvent;
import org.springframework.context.ApplicationEventPublisher;

import java.util.List;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ApplicationEventPublisher eventPublisher;

    public List<Category> getAllCategories() {
        return categoryRepository.findAll();
    }

    public Category saveCategory(Integer id_categories, String namaKategori) {
        if (namaKategori == null || namaKategori.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kategori tidak boleh kosong!");
        }

        String cleanName = namaKategori.trim();
        Category category;
        category = (id_categories == null)
                ? new Category()
                : categoryRepository.findById(id_categories)
                        .orElseThrow(() -> new IllegalArgumentException("Kategori tidak ditemukan."));

        category.setNamaKategori(cleanName);
        Category saved = categoryRepository.save(category);
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.CATEGORY));
        eventPublisher.publishEvent(new DataChangedEvent(this, DataChangedEvent.Type.PRODUCT));
        return saved;
    }
}
