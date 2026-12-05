/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.repository;

import com.orion.entity.StoreSetting;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author Aksara
 */
public interface StoreSettingRepository extends JpaRepository<StoreSetting, Integer> {
}
