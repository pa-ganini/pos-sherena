/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.repository;

import com.orion.entity.Category;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author Aksara
 */
public interface CategoryRepository extends JpaRepository<Category, Integer> {
}