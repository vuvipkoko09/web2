package com.rainbowforest.productcatalogservice.service;

import com.rainbowforest.productcatalogservice.entity.Brand;
import java.util.List;

public interface BrandService {
    List<Brand> getAllBrands();
    Brand saveBrand(Brand brand);
    Brand getBrandById(Integer id);
    
    // Đã đổi Long -> Integer
    void deleteBrand(Integer id); 
}