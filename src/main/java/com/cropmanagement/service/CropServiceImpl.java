package com.cropmanagement.service;

import com.cropmanagement.dto.ApiResponse;
import com.cropmanagement.dto.CropRequest;
import com.cropmanagement.dto.CropResponse;
import com.cropmanagement.entity.Crop;
import com.cropmanagement.entity.CropStatus;
import com.cropmanagement.entity.User;
import com.cropmanagement.exception.BadRequestException;
import com.cropmanagement.exception.ResourceNotFoundException;
import com.cropmanagement.repository.CropRepository;
import com.cropmanagement.security.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
@Service
@RequiredArgsConstructor
public class CropServiceImpl implements CropService {
    private final CropRepository cropRepository;
    private final CurrentUserService currentUserService;

    @Override
    public ApiResponse<CropResponse> addCrop(
            CropRequest request) {

        User farmer = currentUserService.getCurrentUser();

        Crop crop = Crop.builder()
                .cropName(request.getCropName())
                .category(request.getCategory())
                .quantity(request.getQuantity())
                .expectedPrice(request.getExpectedPrice())
                .harvestDate(request.getHarvestDate())
                .description(request.getDescription())
                .status(CropStatus.AVAILABLE)
                .farmer(farmer)
                .build();

        Crop savedCrop = cropRepository.save(crop);

        return ApiResponse.<CropResponse>builder()
                .success(true)
                .message("Crop added successfully.")
                .data(mapToResponse(savedCrop))
                .build();
    }

    private CropResponse mapToResponse(Crop crop) {
        return CropResponse.builder()
                .id(crop.getId())
                .cropName(crop.getCropName())
                .category(crop.getCategory())
                .quantity(crop.getQuantity())
                .expectedPrice(crop.getExpectedPrice())
                .harvestDate(crop.getHarvestDate())
                .description(crop.getDescription())
                .status(crop.getStatus())
                .build();
    }

    @Override
    public ApiResponse<List<CropResponse>> getMyCrops() {

        User farmer = currentUserService.getCurrentUser();

        List<CropResponse> crops = cropRepository
                .findByFarmer(farmer)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<CropResponse>>builder()
                .success(true)
                .message("Crops fetched successfully.")
                .data(crops)
                .build();
    }

    @Override
    public ApiResponse<CropResponse> getCropById(Long cropId) {

        User currentFarmer = currentUserService.getCurrentUser();

        Crop crop = findCropById(cropId);

        validateCropOwnership(crop, currentFarmer);

        return ApiResponse.<CropResponse>builder()
                .success(true)
                .message("Crop fetched successfully.")
                .data(mapToResponse(crop))
                .build();
    }



    private Crop findCropById(Long cropId) {

        return cropRepository.findById(cropId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Crop not found."));
    }



    @Override
    public ApiResponse<CropResponse> updateCrop(
            Long cropId,
            CropRequest request) {

        User currentFarmer = currentUserService.getCurrentUser();

        Crop crop = findCropById(cropId);

        validateCropOwnership(crop, currentFarmer);

        crop.setCropName(request.getCropName());
        crop.setCategory(request.getCategory());
        crop.setQuantity(request.getQuantity());
        crop.setExpectedPrice(request.getExpectedPrice());
        crop.setHarvestDate(request.getHarvestDate());
        crop.setDescription(request.getDescription());

        Crop updatedCrop = cropRepository.save(crop);

        return ApiResponse.<CropResponse>builder()
                .success(true)
                .message("Crop updated successfully.")
                .data(mapToResponse(updatedCrop))
                .build();
    }

    @Override
    public ApiResponse<Void> deleteCrop(Long cropId) {

        User currentFarmer = currentUserService.getCurrentUser();

        Crop crop = findCropById(cropId);

        validateCropOwnership(crop, currentFarmer);
        cropRepository.delete(crop);

        return ApiResponse.<Void>builder()
                .success(true)
                .message("Crop deleted successfully.")
                .build();
    }

    @Override
    public ApiResponse<List<CropResponse>> getAvailableCrops() {
        List<CropResponse> crops = cropRepository
                .findByStatus(CropStatus.AVAILABLE)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<CropResponse>>builder()
                .success(true)
                .message("Available crops fetched successfully.")
                .data(crops)
                .build();
    }

    private void validateCropOwnership(Crop crop, User currentFarmer) {

        if (!crop.getFarmer().getId().equals(currentFarmer.getId())) {
            throw new BadRequestException(
                    "You are not authorized to access this crop.");
        }
    }

    @Override
    public ApiResponse<List<CropResponse>> searchByCropName(
            String cropName) {

        List<CropResponse> crops = cropRepository
                .findByStatusAndCropNameContainingIgnoreCase(
                        CropStatus.AVAILABLE,
                        cropName)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<CropResponse>>builder()
                .success(true)
                .message("Search completed successfully.")
                .data(crops)
                .build();
    }

    @Override
    public ApiResponse<List<CropResponse>> searchByCategory(String category) {
        List<CropResponse> crops = cropRepository
                .findByStatusAndCategoryContainingIgnoreCase(CropStatus.AVAILABLE,category)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<CropResponse>>builder()
                .success(true)
                .message("Search completed successfully.")
                .data(crops)
                .build();
    }

    @Override
    public ApiResponse<List<CropResponse>> searchByFarmer(String farmerName) {
        List<CropResponse> crops = cropRepository
                .findByStatusAndFarmer_NameContainingIgnoreCase(
                        CropStatus.AVAILABLE, farmerName)
                .stream()
                .map(this::mapToResponse)
                .toList();

        return ApiResponse.<List<CropResponse>>builder()
                .success(true)
                .message("Search completed successfully.")
                .data(crops)
                .build();
    }
}
