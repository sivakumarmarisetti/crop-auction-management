package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.CropRequest;
import com.cropmanagement.dto.CropResponse;

import java.util.List;

public interface CropService {

    ApiResponse<CropResponse> addCrop(CropRequest request);

    ApiResponse<CropResponse> getCropById(Long cropId);

    ApiResponse<List<CropResponse>> getMyCrops();

    ApiResponse<CropResponse> updateCrop(Long cropId,
                                         CropRequest request);

    ApiResponse<Void> deleteCrop(Long cropId);

    ApiResponse<List<CropResponse>> getAvailableCrops();

    ApiResponse<List<CropResponse>> searchByCropName(String cropName);

    ApiResponse<List<CropResponse>> searchByCategory(String category);

    ApiResponse<List<CropResponse>> searchByFarmer(String farmerName);
}