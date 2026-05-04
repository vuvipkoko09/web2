package com.rainbowforest.productcatalogservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.rainbowforest.productcatalogservice.entity.Brand;

public interface BrandRepository extends JpaRepository<Brand, Integer> { }