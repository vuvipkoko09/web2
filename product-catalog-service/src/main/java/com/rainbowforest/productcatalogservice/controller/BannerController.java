package com.rainbowforest.productcatalogservice.controller;

import com.rainbowforest.productcatalogservice.entity.Banner;
import com.rainbowforest.productcatalogservice.service.BannerService;
import com.rainbowforest.productcatalogservice.http.header.HeaderGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/banners")
public class BannerController {

    @Autowired
    private BannerService bannerService;

    @Autowired
    private HeaderGenerator headerGenerator;

    // Lấy tất cả (Dùng cho Admin)
    @GetMapping("/admin")
    public ResponseEntity<List<Banner>> getAllBanners() {
        return new ResponseEntity<>(bannerService.getAllBanners(), HttpStatus.OK);
    }

    // Lấy banner đang hoạt động (Dùng cho Client)
    @GetMapping
    public ResponseEntity<List<Banner>> getActiveBanners() {
        List<Banner> banners = bannerService.getActiveBanners();
        return new ResponseEntity<>(banners, headerGenerator.getHeadersForSuccessGetMethod(), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<Banner> addBanner(@RequestBody Banner banner) {
        return new ResponseEntity<>(bannerService.saveBanner(banner), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Banner> updateBanner(@PathVariable Integer id, @RequestBody Banner banner) {
        Banner existing = bannerService.getBannerById(id);
        if (existing != null) {
            banner.setId(id);
            return new ResponseEntity<>(bannerService.saveBanner(banner), HttpStatus.OK);
        }
        return new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBanner(@PathVariable Integer id) {
        bannerService.deleteBanner(id);
        return new ResponseEntity<>(HttpStatus.OK);
    }
}
