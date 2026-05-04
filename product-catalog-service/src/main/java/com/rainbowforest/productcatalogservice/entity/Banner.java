package com.rainbowforest.productcatalogservice.entity;

import lombok.Data;
import javax.persistence.*;

@Entity
@Table(name = "banners")
@Data
public class Banner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String title;

    private String subtitle;

    @Column(name = "image_url", nullable = false)
    private String imageUrl;

    private String link;

    private Boolean active = true;

    // Sort order
    private Integer position = 0;
}
