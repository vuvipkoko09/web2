package com.rainbowforest.productcatalogservice.service;

import java.util.List;

import com.rainbowforest.productcatalogservice.entity.Product;

public interface ProductService {
    public List<Product> getAllProduct();
    public List<Product> getAllProductByCategory(String category);
    public Product getProductById(Long id);
    public List<Product> getAllProductsByName(String name);
    public Product addProduct(Product product);
    public void deleteProduct(Long productId);
    List<Product> getAllProductByCategoryId(Integer categoryId);
    List<Product> getAllProductsByBrandId(Integer brandId);
    void reduceStock(Long productId, int quantity);
    List<Product> findForAI(String keyword, java.math.BigDecimal budget, org.springframework.data.domain.Pageable pageable);
}
