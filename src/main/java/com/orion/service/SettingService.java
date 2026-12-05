/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.orion.service;

import com.orion.entity.StoreSetting;
import com.orion.repository.StoreSettingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
/**
 *
 * @author Aksara
 */
@Service
@RequiredArgsConstructor
public class SettingService {

    private final StoreSettingRepository storeSettingRepository;

    public StoreSetting getSetting() {
        return storeSettingRepository.findAll().stream().findFirst().orElseGet(() -> {
            StoreSetting defaultSetting = new StoreSetting();
            defaultSetting.setNamaToko("TOKO ATK SHERENA");
            defaultSetting.setAlamat("Jl. Regalia");
            defaultSetting.setNoTelp("0812-3456-7890");
            return storeSettingRepository.save(defaultSetting);
        });
    }

    public StoreSetting updateSetting(String namaToko, String alamat, String noTelp) {
        if (namaToko == null || namaToko.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama toko wajib diisi!");
        }
        StoreSetting setting = getSetting();
        setting.setNamaToko(namaToko.trim());
        setting.setAlamat(alamat != null ? alamat.trim() : "");
        setting.setNoTelp(noTelp != null ? noTelp.trim() : "");
        return storeSettingRepository.save(setting);
    }
}