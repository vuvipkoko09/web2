package com.rainbowforest.productcatalogservice.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "brands")
@Data
public class Brand {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;

    // Bổ sung thêm mô tả để Vue lưu được dữ liệu
    private String description; 

    // Bạn đang để logoUrl, mình cứ giữ nguyên nhé (Nếu sau này up ảnh Brand thì dùng)
    @Column(name = "logo_url")
    private String logoUrl; 
}