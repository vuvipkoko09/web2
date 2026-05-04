package com.rainbowforest.productcatalogservice.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "categories")
@Data
public class Category {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;

    private String description;

    // 👇 ĐÃ THÊM LINK ẢNH VÀO ĐÂY
    @Column(name = "image_path")
    private String imagePath;
}