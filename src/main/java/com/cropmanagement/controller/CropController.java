package com.cropmanagement.controller;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.CropRequest;
import com.cropmanagement.dto.CropResponse;
import com.cropmanagement.service.CropService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crops")
@RequiredArgsConstructor
public class CropController {

    private final CropService cropService;

    @PostMapping
    public ApiResponse<CropResponse> addCrop(
            @Valid @RequestBody CropRequest request) {

        return cropService.addCrop(request);
    }

    @GetMapping("/{id}")
    public ApiResponse<CropResponse> getCropById(
            @PathVariable Long id) {

        return cropService.getCropById(id);
    }

    @GetMapping("/my")
    public ApiResponse<List<CropResponse>> getMyCrops() {
        return cropService.getMyCrops();
    }

    @PutMapping("/{id}")
    public ApiResponse<CropResponse> updateCrop(
            @PathVariable Long id,
            @Valid @RequestBody CropRequest request) {
        return cropService.updateCrop(id, request);
    }

    @GetMapping("/available")
    public ApiResponse<List<CropResponse>> getAvailableCrops() {

        return cropService.getAvailableCrops();
    }

    @GetMapping("/search/name")
    public ApiResponse<List<CropResponse>> searchByCropName(
            @RequestParam String cropName) {

        return cropService.searchByCropName(cropName);
    }

    @GetMapping("/search/category")
    public ApiResponse<List<CropResponse>> searchByCategory(
            @RequestParam String category) {

        return cropService.searchByCategory(category);
    }

    @GetMapping("/search/farmer")
    public ApiResponse<List<CropResponse>> searchByFarmer(
            @RequestParam String farmerName) {

        return cropService.searchByFarmer(farmerName);
    }


    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteCrop(
            @PathVariable Long id) {

        return cropService.deleteCrop(id);
    }
}