package com.rainbowforest.aiservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductDto {
    private Long id;
    private String productName;
    private BigDecimal price;
    private String discription; // Tên biến giống hệt Entity bên catalog để Feign map tự động
    private String imagePath;
    private Integer availability;
}
