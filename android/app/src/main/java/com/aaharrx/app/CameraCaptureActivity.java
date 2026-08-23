package com.aaharrx.app;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.core.content.ContextCompat;

import com.aaharrx.app.databinding.ActivityCameraCaptureBinding;
import com.aaharrx.app.model.InteractionResponse;
import com.aaharrx.app.network.ApiClient;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * CameraCaptureActivity implementing the stateful dual-mode capture workflow:
 * Step 1: Capture Food (Indian / Regional meal plate)
 * Step 2: Capture Medicine (Pill strip / Prescription box)
 * Step 3: Check Safety (Multipart AI evaluation via Gemini)
 */
public class CameraCaptureActivity extends AppCompatActivity {

    private static final String TAG = "AaharRx.CameraCapture";

    // Stateful capture stages
    private enum CaptureStep {
        FOOD,       // Step 1: Ready to capture food
        MEDICINE,   // Step 2: Ready to capture medicine
        READY       // Both captured, ready for Check Safety
    }

    private ActivityCameraCaptureBinding binding;
    private ImageCapture imageCapture;

    private CaptureStep currentStep = CaptureStep.FOOD;
    private File tempFoodFile;
    private File tempMedicineFile;

    private String currentLanguage = "en"; // "en" or "hi"

    // Multi-permission request launcher
    private final ActivityResultLauncher<String[]> permissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), result -> {
                boolean cameraGranted = Boolean.TRUE.equals(result.get(Manifest.permission.CAMERA));
                if (cameraGranted) {
                    startCamera();
                } else {
                    Toast.makeText(this, R.string.camera_permission_required, Toast.LENGTH_LONG).show();
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCameraCaptureBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        checkAndRequestPermissions();
        setupClickListeners();
        updateUIState();
    }

    private void checkAndRequestPermissions() {
        List<String> permissions = new ArrayList<>();
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.CAMERA);
        }
        if (Build.VERSION.SDK_INT <= Build.VERSION_CODES.S_V2 &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                        != PackageManager.PERMISSION_GRANTED) {
            permissions.add(Manifest.permission.READ_EXTERNAL_STORAGE);
        }

        if (permissions.isEmpty()) {
            startCamera();
        } else {
            permissionLauncher.launch(permissions.toArray(new String[0]));
        }
    }

    private void setupClickListeners() {
        // Main Shutter / Capture Button
        binding.fabShutter.setOnClickListener(v -> takePhoto());

        // Retake Button
        binding.btnRetake.setOnClickListener(v -> resetToFoodStep());

        // Check Safety Button
        binding.btnCheckSafety.setOnClickListener(v -> performSafetyCheck());

        // Language Toggle Button
        binding.btnLanguageToggle.setOnClickListener(v -> toggleLanguage());

        // Retake on Thumbnail Click
        binding.cardFoodThumbnail.setOnClickListener(v -> {
            tempFoodFile = null;
            binding.cardFoodThumbnail.setVisibility(View.GONE);
            currentStep = CaptureStep.FOOD;
            updateUIState();
        });

        binding.cardMedicineThumbnail.setOnClickListener(v -> {
            tempMedicineFile = null;
            binding.cardMedicineThumbnail.setVisibility(View.GONE);
            currentStep = CaptureStep.MEDICINE;
            updateUIState();
        });
    }

    /**
     * Initializes CameraX with PreviewView and ImageCapture use case.
     */
    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture =
                ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                ProcessCameraProvider cameraProvider = cameraProviderFuture.get();

                Preview preview = new Preview.Builder().build();
                preview.setSurfaceProvider(binding.previewView.getSurfaceProvider());

                imageCapture = new ImageCapture.Builder()
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MAXIMIZE_QUALITY)
                        .build();

                CameraSelector cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA;

                cameraProvider.unbindAll();
                cameraProvider.bindToLifecycle(this, cameraSelector, preview, imageCapture);

            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "CameraX initialization failed", e);
                Toast.makeText(this, "Camera initialization failed", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    /**
     * Captures a photo and saves it to a temporary cache file.
     */
    private void takePhoto() {
        if (imageCapture == null) {
            Toast.makeText(this, "Camera not ready", Toast.LENGTH_SHORT).show();
            return;
        }

        String fileName = (currentStep == CaptureStep.FOOD)
                ? "temp_food_" + System.currentTimeMillis() + ".jpg"
                : "temp_medicine_" + System.currentTimeMillis() + ".jpg";

        File photoFile = new File(getCacheDir(), fileName);
        ImageCapture.OutputFileOptions outputOptions =
                new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        imageCapture.takePicture(
                outputOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults results) {
                        handleImageSaved(photoFile);
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        Log.e(TAG, "Image capture failed", exception);
                        Toast.makeText(CameraCaptureActivity.this, R.string.capture_failed, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }

    /**
     * Processes captured image and advances state machine.
     */
    private void handleImageSaved(File file) {
        Bitmap bitmap = BitmapFactory.decodeFile(file.getAbsolutePath());

        if (currentStep == CaptureStep.FOOD) {
            tempFoodFile = file;
            binding.ivFoodThumbnail.setImageBitmap(bitmap);
            binding.cardFoodThumbnail.setVisibility(View.VISIBLE);
            Toast.makeText(this, R.string.food_captured, Toast.LENGTH_SHORT).show();

            // Advance to Step 2: Medicine Capture
            currentStep = CaptureStep.MEDICINE;
        } else if (currentStep == CaptureStep.MEDICINE) {
            tempMedicineFile = file;
            binding.ivMedicineThumbnail.setImageBitmap(bitmap);
            binding.cardMedicineThumbnail.setVisibility(View.VISIBLE);
            Toast.makeText(this, R.string.medicine_captured, Toast.LENGTH_SHORT).show();

            // Advance to Step 3: Ready for Check Safety
            currentStep = CaptureStep.READY;
        }

        updateUIState();
    }

    /**
     * Updates header texts, button visibilities, and indicators based on current step.
     */
    private void updateUIState() {
        switch (currentStep) {
            case FOOD:
                binding.tvStepTitle.setText(R.string.step1_title);
                binding.tvStepSubtitle.setText(R.string.step1_instruction);
                binding.fabShutter.setVisibility(View.VISIBLE);
                binding.fabShutter.setContentDescription(getString(R.string.capture_food));
                binding.fabShutter.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary));
                binding.btnRetake.setVisibility(View.GONE);
                binding.btnCheckSafety.setVisibility(View.GONE);
                break;

            case MEDICINE:
                binding.tvStepTitle.setText(R.string.step2_title);
                binding.tvStepSubtitle.setText(R.string.step2_instruction);
                binding.fabShutter.setVisibility(View.VISIBLE);
                binding.fabShutter.setContentDescription(getString(R.string.capture_medicine));
                binding.fabShutter.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.secondary));
                binding.btnRetake.setVisibility(View.VISIBLE);
                binding.btnCheckSafety.setVisibility(View.GONE);
                break;

            case READY:
                binding.tvStepTitle.setText(R.string.check_safety);
                binding.tvStepSubtitle.setText(R.string.ready_to_analyze);
                binding.fabShutter.setVisibility(View.GONE);
                binding.btnRetake.setVisibility(View.VISIBLE);
                binding.btnCheckSafety.setVisibility(View.VISIBLE);
                break;
        }
    }

    /**
     * Dispatches multipart request to Spring Boot backend.
     */
    private void performSafetyCheck() {
        if (tempFoodFile == null || tempMedicineFile == null) {
            Toast.makeText(this, R.string.both_images_required, Toast.LENGTH_SHORT).show();
            return;
        }

        showLoading(true);

        RequestBody foodBody = RequestBody.create(tempFoodFile, MediaType.parse("image/jpeg"));
        MultipartBody.Part foodPart = MultipartBody.Part.createFormData("meal_image", tempFoodFile.getName(), foodBody);

        RequestBody medicineBody = RequestBody.create(tempMedicineFile, MediaType.parse("image/jpeg"));
        MultipartBody.Part medicinePart = MultipartBody.Part.createFormData("medicine_image", tempMedicineFile.getName(), medicineBody);

        RequestBody languageBody = RequestBody.create(currentLanguage, MediaType.parse("text/plain"));

        ApiClient.getApiService().analyzeInteraction(foodPart, medicinePart, languageBody)
                .enqueue(new Callback<InteractionResponse>() {
                    @Override
                    public void onResponse(@NonNull Call<InteractionResponse> call,
                                           @NonNull Response<InteractionResponse> response) {
                        showLoading(false);
                        if (response.isSuccessful() && response.body() != null) {
                            showResults(response.body());
                        } else {
                            Log.e(TAG, "Backend analysis returned error code: " + response.code());
                            Toast.makeText(CameraCaptureActivity.this, R.string.analysis_failed, Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<InteractionResponse> call, @NonNull Throwable t) {
                        showLoading(false);
                        Log.e(TAG, "Network failure during analysis", t);
                        Toast.makeText(CameraCaptureActivity.this, R.string.network_error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    /**
     * Presents the BottomSheet Dialog or opens ResultActivity.
     */
    private void showResults(InteractionResponse response) {
        ResultBottomSheetDialog dialog = ResultBottomSheetDialog.newInstance(response);
        dialog.setOnDismissListener(this::resetToFoodStep);
        dialog.show(getSupportFragmentManager(), ResultBottomSheetDialog.TAG);
    }

    private void toggleLanguage() {
        if ("en".equalsIgnoreCase(currentLanguage)) {
            currentLanguage = "hi";
            binding.btnLanguageToggle.setText(R.string.lang_code_hi);
        } else {
            currentLanguage = "en";
            binding.btnLanguageToggle.setText(R.string.lang_code_en);
        }
    }

    private void resetToFoodStep() {
        tempFoodFile = null;
        tempMedicineFile = null;
        binding.cardFoodThumbnail.setVisibility(View.GONE);
        binding.cardMedicineThumbnail.setVisibility(View.GONE);
        currentStep = CaptureStep.FOOD;
        updateUIState();
    }

    private void showLoading(boolean show) {
        binding.loadingOverlay.setVisibility(show ? View.VISIBLE : View.GONE);
        binding.btnCheckSafety.setEnabled(!show);
        binding.fabShutter.setEnabled(!show);
        binding.btnRetake.setEnabled(!show);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        binding = null;
    }
}
