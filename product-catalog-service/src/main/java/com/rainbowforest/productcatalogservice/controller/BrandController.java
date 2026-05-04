package com.rainbowforest.productcatalogservice.controller;

import com.rainbowforest.productcatalogservice.entity.Brand;
import com.rainbowforest.productcatalogservice.service.BrandService;
import com.rainbowforest.productcatalogservice.http.header.HeaderGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/brands")
public class BrandController {

    @Autowired
    private BrandService brandService;

    @Autowired
    private HeaderGenerator headerGenerator;

    // --- XEM DANH SÁCH ---
    @GetMapping
    public ResponseEntity<List<Brand>> getAllBrands() {
        List<Brand> brands = brandService.getAllBrands();
        return new ResponseEntity<>(brands, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    // --- THÊM MỚI ---
    @PostMapping
    public ResponseEntity<Brand> addBrand(@RequestBody Brand brand) {
        try {
            Brand savedBrand = brandService.saveBrand(brand);
            return new ResponseEntity<>(savedBrand, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // --- CẬP NHẬT ---
    @PutMapping("/{id}")
    public ResponseEntity<Brand> updateBrand(@PathVariable("id") Integer id, @RequestBody Brand brandDetails) {
        try {
            Brand existingBrand = brandService.getBrandById(id);
            if (existingBrand != null) {
                // Cập nhật từng trường để không bị đè mất dữ liệu
                existingBrand.setName(brandDetails.getName());
                existingBrand.setDescription(brandDetails.getDescription());
                
                Brand updatedBrand = brandService.saveBrand(existingBrand); 
                return new ResponseEntity<>(updatedBrand, HttpStatus.OK);
            }
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // --- XÓA ---
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBrand(@PathVariable("id") Integer id) {
        try {
            brandService.deleteBrand(id); 
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}