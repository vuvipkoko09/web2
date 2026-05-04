package com.rainbowforest.productcatalogservice.repository;

import com.rainbowforest.productcatalogservice.entity.Product;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.math.BigDecimal;
import java.util.List;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    public List<Product> findAllByCategory(String category);
    public List<Product> findAllByProductName(String name);
    List<Product> findAllByCategory_Id(Integer categoryId);
    List<Product> findAllByBrand_Id(Integer brandId);
    List<Product> findAllByProductNameContainingIgnoreCase(String name);

    // AI Query method: Tìm sản phẩm theo keyword trong tên hoặc mô tả, lọc theo giá và còn hàng
    @Query("SELECT p FROM Product p WHERE p.availability > 0 " +
           "AND (LOWER(p.productName) LIKE LOWER(CONCAT('%', :keyword, '%')) " +
           "OR LOWER(p.discription) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND p.price <= :maxPrice")
    List<Product> findForAI(@Param("keyword") String keyword, @Param("maxPrice") BigDecimal maxPrice, Pageable pageable);
}
