package com.e.stockmanager.Activitys;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.sqlite.SQLiteException;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.PickVisualMediaRequest;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.core.content.FileProvider;

import com.e.stockmanager.DbHelpers.DbHelperComponents;
import com.e.stockmanager.R;
import com.e.stockmanager.Utils.AdapterComponents;
import com.e.stockmanager.Utils.ListComponents;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.UUID;

public class ComponentsActivity extends MainActivity {
    private static final int MENU_OPEN_DATA_SHEET = 1;
    private static final int MENU_EDIT_COMPONENT = 2;
    private static final int MENU_DELETE_COMPONENT = 3;
    private static final String STATE_IMAGE_PATH = "state_image_path";
    private static final String STATE_CAMERA_FILE = "state_camera_file";
    private static final int MAX_IMAGE_DIMENSION = 1024;
    private static final long MAX_IMAGE_FILE_SIZE = 20L * 1024 * 1024;

    private ListView listView;
    private ArrayList<ListComponents> components;
    private AdapterComponents adapterComponents;
    private DbHelperComponents dbHelperComponents;
    private ActivityResultLauncher<String> pdfPicker;
    private ActivityResultLauncher<PickVisualMediaRequest> imagePicker;
    private ActivityResultLauncher<Uri> cameraLauncher;
    private String selectedDataSheetUri = "";
    private String selectedImagePath = "";
    private File pendingCameraFile;
    private ImageView dialogImageView;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        toolbar.setSubtitle(R.string.components);
        dbHelperComponents = new DbHelperComponents(this);
        if (savedInstanceState != null) {
            selectedImagePath = savedInstanceState.getString(STATE_IMAGE_PATH, "");
            String cameraPath = savedInstanceState.getString(STATE_CAMERA_FILE);
            if (cameraPath != null) {
                pendingCameraFile = new File(cameraPath);
            }
        }
        pdfPicker = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    if (uri != null) {
                        selectedDataSheetUri = uri.toString();
                        try {
                            getContentResolver().takePersistableUriPermission(
                                    uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                        } catch (SecurityException exception) {
                            // The selected URI may not support persistable permissions.
                        }
                    }
                });
        imagePicker = registerForActivityResult(
                new ActivityResultContracts.PickVisualMedia(),
                this::onGalleryImageSelected);
        cameraLauncher = registerForActivityResult(
                new ActivityResultContracts.TakePicture(),
                this::onCameraPhotoTaken);
        listView = findViewById(R.id.list_view);
        listShow();
        adapterComponents = new AdapterComponents(this, components);
        listView.setAdapter(adapterComponents);
        showEmptyState(components.isEmpty(), R.string.no_components);
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            showComponentOptions(view, components.get(position));
            return true;
        });
    }

    @Override
    public void OnBottomNavigation_Add() {
        showComponentDialog(null);
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putString(STATE_IMAGE_PATH, selectedImagePath);
        if (pendingCameraFile != null) {
            outState.putString(STATE_CAMERA_FILE, pendingCameraFile.getAbsolutePath());
        }
        super.onSaveInstanceState(outState);
    }

    private void showComponentOptions(View anchor, ListComponents component) {
        PopupMenu popupMenu = new PopupMenu(this, anchor);
        if (component.getDataSheetPath() != null
                && !component.getDataSheetPath().isEmpty()) {
            popupMenu.getMenu().add(Menu.NONE, MENU_OPEN_DATA_SHEET, Menu.NONE,
                    getString(R.string.open_data_sheet));
        }
        popupMenu.getMenu().add(Menu.NONE, MENU_EDIT_COMPONENT, Menu.NONE,
                getString(R.string.edit_component));
        popupMenu.getMenu().add(Menu.NONE, MENU_DELETE_COMPONENT, Menu.NONE,
                getString(R.string.delete_component));
        popupMenu.setOnMenuItemClickListener(item -> {
            if (item.getItemId() == MENU_OPEN_DATA_SHEET) {
                openDataSheet(component.getDataSheetPath());
            } else if (item.getItemId() == MENU_EDIT_COMPONENT) {
                showComponentDialog(component);
            } else if (item.getItemId() == MENU_DELETE_COMPONENT) {
                confirmDelete(component);
            }
            return true;
        });
        popupMenu.show();
    }

    private void openDataSheet(String uriValue) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriValue));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception exception) {
            Toast.makeText(this, R.string.data_sheet_open_failed,
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(ListComponents component) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.delete_component)
                .setMessage(getString(R.string.confirm_delete_component,
                        component.getPartNumber()))
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete_component, (dialog, which) -> {
                    try {
                        if (dbHelperComponents.deleteComponent(component.getId()) > 0) {
                            deleteImageIfUnreferenced(component.getImagePath(), "");
                            refreshComponents();
                            Toast.makeText(this, R.string.component_deleted,
                                    Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, R.string.component_delete_failed,
                                    Toast.LENGTH_SHORT).show();
                        }
                    } catch (SQLiteException exception) {
                        Toast.makeText(this, R.string.component_delete_failed,
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showComponentDialog(ListComponents existing) {
        selectedDataSheetUri = "";
        selectedImagePath = existing == null || existing.getImagePath() == null
                ? "" : existing.getImagePath();
        String originalImagePath = selectedImagePath;
        View dialogView = getLayoutInflater().inflate(R.layout.component_layout_add, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? R.string.add_component : R.string.edit_component)
                .setView(dialogView)
                .create();

        EditText partNumber = dialogView.findViewById(
                R.id.components_layout_add_edittext_part);
        EditText type = dialogView.findViewById(
                R.id.components_layout_add_edittext_type);
        EditText packageName = dialogView.findViewById(
                R.id.components_layout_add_edittext_package);
        EditText packageBeside = dialogView.findViewById(
                R.id.components_layout_add_edittext_package_beside);
        EditText description = dialogView.findViewById(
                R.id.components_layout_add_edittext_description);
        EditText quantity = dialogView.findViewById(
                R.id.components_layout_add_edittext_qty);
        dialogImageView = dialogView.findViewById(R.id.components_layout_add_image);
        if (existing != null) {
            partNumber.setText(existing.getPartNumber());
            type.setText(existing.getType());
            packageName.setText(existing.getPackageName());
            packageBeside.setText(existing.getPackage_Beside());
            description.setText(existing.getDescription());
            quantity.setText(String.valueOf(existing.getQty()));
            selectedDataSheetUri = existing.getDataSheetPath();
        }
        Button addButton = dialogView.findViewById(
                R.id.components_layout_add_btn_Add);
        if (existing != null) {
            addButton.setText(R.string.update);
        }
        showComponentImage(selectedImagePath);

        dialogImageView.setOnClickListener(view -> showImageSourceChoices());
        boolean[] imageSaved = {false};
        dialog.setOnDismissListener(dismissed -> {
            if (!imageSaved[0]) {
                deleteImageIfUnreferenced(selectedImagePath, originalImagePath);
                selectedImagePath = originalImagePath;
            }
            dialogImageView = null;
        });

        dialogView.findViewById(R.id.components_layout_add_btn_cancel)
                .setOnClickListener(view -> dialog.dismiss());
        dialogView.findViewById(R.id.components_layout_add_btn_selectpdf)
                .setOnClickListener(view -> pdfPicker.launch("application/pdf"));
        addButton
                .setOnClickListener(view -> {
                    String partNumberValue = partNumber.getText().toString().trim();
                    String typeValue = type.getText().toString().trim();
                    String quantityValue = quantity.getText().toString().trim();

                    if (partNumberValue.isEmpty()) {
                        partNumber.setError("Part number is required");
                        partNumber.requestFocus();
                        return;
                    }
                    if (typeValue.isEmpty()) {
                        type.setError("Type is required");
                        type.requestFocus();
                        return;
                    }
                    if (existing == null
                            ? dbHelperComponents.componentExists(partNumberValue)
                            : dbHelperComponents.componentExists(
                                    partNumberValue, existing.getId())) {
                        partNumber.setError("A component with this part number already exists");
                        partNumber.requestFocus();
                        return;
                    }
                    int quantityNumber;
                    try {
                        quantityNumber = Integer.parseInt(quantityValue);
                        if (quantityNumber < 0) {
                            throw new NumberFormatException();
                        }
                    } catch (NumberFormatException exception) {
                        quantity.setError("Enter a valid quantity");
                        quantity.requestFocus();
                        return;
                    }

                    long savedId;
                    try {
                        if (existing == null) {
                            savedId = dbHelperComponents.insertComponent(
                                    partNumberValue,
                                    typeValue,
                                    packageName.getText().toString().trim(),
                                    packageBeside.getText().toString().trim(),
                                    description.getText().toString().trim(),
                                    selectedImagePath,
                                    selectedDataSheetUri,
                                    quantityNumber);
                        } else {
                            savedId = dbHelperComponents.updateComponent(
                                    existing.getId(), partNumberValue, typeValue,
                                    packageName.getText().toString().trim(),
                                    packageBeside.getText().toString().trim(),
                                    description.getText().toString().trim(),
                                    selectedImagePath, selectedDataSheetUri, quantityNumber);
                        }
                    } catch (SQLiteException exception) {
                        Toast.makeText(this, R.string.component_save_failed,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (savedId == -1 || (existing != null && savedId == 0)) {
                        Toast.makeText(this, R.string.component_save_failed,
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    imageSaved[0] = true;
                    deleteImageIfUnreferenced(originalImagePath, selectedImagePath);
                    refreshComponents();
                    dialog.dismiss();
                    Toast.makeText(this,
                            existing == null ? "Component added" : "Component updated",
                            Toast.LENGTH_SHORT).show();
                });
        dialog.show();
    }

    private void showImageSourceChoices() {
        CharSequence[] choices = selectedImagePath.isEmpty()
                ? new CharSequence[]{
                        getString(R.string.choose_from_gallery),
                        getString(R.string.take_photo)
                }
                : new CharSequence[]{
                        getString(R.string.choose_from_gallery),
                        getString(R.string.take_photo),
                        getString(R.string.remove_image)
                };
        new AlertDialog.Builder(this)
                .setItems(choices, (dialog, which) -> {
                    if (which == 0) {
                        imagePicker.launch(new PickVisualMediaRequest.Builder()
                                .setMediaType(
                                        ActivityResultContracts.PickVisualMedia.ImageOnly.INSTANCE)
                                .build());
                    } else if (which == 1) {
                        takePhoto();
                    } else {
                        String previousImagePath = selectedImagePath;
                        selectedImagePath = "";
                        deleteImageIfUnreferenced(previousImagePath, "");
                        dialogImageView.setImageResource(R.drawable.ic_component_placeholder);
                    }
                })
                .show();
    }

    private void onGalleryImageSelected(Uri uri) {
        if (uri == null || dialogImageView == null) {
            return;
        }

        File imageFile = null;
        try (InputStream input = getContentResolver().openInputStream(uri)) {
            if (input == null) {
                throw new IOException("Unable to open selected image");
            }
            imageFile = createImageFile();
            try (FileOutputStream output = new FileOutputStream(imageFile)) {
                byte[] buffer = new byte[8192];
                int bytesRead;
                long totalBytes = 0;
                while ((bytesRead = input.read(buffer)) != -1) {
                    totalBytes += bytesRead;
                    if (totalBytes > MAX_IMAGE_FILE_SIZE) {
                        throw new IOException("Selected image is too large");
                    }
                    output.write(buffer, 0, bytesRead);
                }
            }

            Bitmap preview = decodeSampledBitmap(
                    imageFile, MAX_IMAGE_DIMENSION, MAX_IMAGE_DIMENSION);
            if (preview == null) {
                throw new IOException("Selected file is not a supported image");
            }
            useSelectedImage(imageFile, preview);
        } catch (IOException | SecurityException exception) {
            if (imageFile != null) {
                imageFile.delete();
            }
            showImageError();
        }
    }

    private void takePhoto() {
        try {
            pendingCameraFile = File.createTempFile("camera_", ".img", getImageDirectory());
            Uri outputUri = FileProvider.getUriForFile(
                    this, getPackageName() + ".fileprovider", pendingCameraFile);
            cameraLauncher.launch(outputUri);
        } catch (ActivityNotFoundException exception) {
            deletePendingCameraFile();
            Toast.makeText(this, R.string.camera_unavailable, Toast.LENGTH_SHORT).show();
        } catch (IOException | IllegalArgumentException exception) {
            deletePendingCameraFile();
            showImageError();
        }
    }

    private void onCameraPhotoTaken(Boolean captured) {
        File cameraFile = pendingCameraFile;
        pendingCameraFile = null;
        if (cameraFile == null) {
            return;
        }
        if (!Boolean.TRUE.equals(captured)) {
            cameraFile.delete();
            return;
        }
        boolean tooLarge = cameraFile.length() > MAX_IMAGE_FILE_SIZE;
        if (dialogImageView == null || tooLarge) {
            cameraFile.delete();
            if (tooLarge) {
                showImageError();
            }
            return;
        }

        Bitmap preview = decodeSampledBitmap(
                cameraFile, MAX_IMAGE_DIMENSION, MAX_IMAGE_DIMENSION);
        if (preview == null) {
            cameraFile.delete();
            showImageError();
            return;
        }

        File savedFile = new File(getFilesDir(),
                "component_images/" + UUID.randomUUID() + ".img");
        if (!cameraFile.renameTo(savedFile)) {
            cameraFile.delete();
            showImageError();
            return;
        }
        useSelectedImage(savedFile, preview);
    }

    private void useSelectedImage(File imageFile, Bitmap preview) {
        String previousImagePath = selectedImagePath;
        selectedImagePath = imageFile.getName();
        if (dialogImageView != null) {
            dialogImageView.setImageBitmap(preview);
        }
        deleteImageIfUnreferenced(previousImagePath, selectedImagePath);
    }

    private File createImageFile() throws IOException {
        return File.createTempFile("component_", ".img", getImageDirectory());
    }

    private File getImageDirectory() throws IOException {
        File directory = new File(getFilesDir(), "component_images");
        if (!directory.exists() && !directory.mkdirs()) {
            throw new IOException("Unable to create image storage");
        }
        return directory;
    }

    private Bitmap decodeSampledBitmap(File imageFile, int requestedWidth,
                                       int requestedHeight) {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(imageFile.getAbsolutePath(), bounds);
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null;
        }

        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inSampleSize = calculateSampleSize(
                bounds.outWidth, bounds.outHeight, requestedWidth, requestedHeight);
        return BitmapFactory.decodeFile(imageFile.getAbsolutePath(), options);
    }

    private int calculateSampleSize(int width, int height,
                                    int requestedWidth, int requestedHeight) {
        int sampleSize = 1;
        while (width / sampleSize > requestedWidth
                || height / sampleSize > requestedHeight) {
            sampleSize *= 2;
        }
        return sampleSize;
    }

    private void showComponentImage(String imagePath) {
        if (dialogImageView == null) {
            return;
        }
        if (imagePath == null || imagePath.isEmpty()) {
            dialogImageView.setImageResource(R.drawable.ic_component_placeholder);
            return;
        }
        if (!imagePath.equals(new File(imagePath).getName())) {
            showImageError();
            return;
        }
        File imageFile = new File(getFilesDir(), "component_images/" + imagePath);
        Bitmap bitmap = decodeSampledBitmap(
                imageFile, MAX_IMAGE_DIMENSION, MAX_IMAGE_DIMENSION);
        if (bitmap == null) {
            dialogImageView.setImageResource(R.drawable.ic_component_placeholder);
            showImageError();
            return;
        }
        dialogImageView.setImageBitmap(bitmap);
    }

    private void deleteImageIfUnreferenced(String imagePath, String retainedPath) {
        if (imagePath == null || imagePath.isEmpty() || imagePath.equals(retainedPath)
                || !imagePath.equals(new File(imagePath).getName())) {
            return;
        }
        try {
            if (dbHelperComponents.isImagePathInUse(imagePath)) {
                return;
            }
        } catch (SQLiteException exception) {
            Toast.makeText(this, R.string.image_cleanup_failed,
                    Toast.LENGTH_SHORT).show();
            return;
        }
        new File(getFilesDir(), "component_images/" + imagePath).delete();
    }

    private void deletePendingCameraFile() {
        if (pendingCameraFile != null) {
            pendingCameraFile.delete();
            pendingCameraFile = null;
        }
    }

    private void showImageError() {
        Toast.makeText(this, R.string.image_load_failed, Toast.LENGTH_SHORT).show();
    }

    private void refreshComponents() {
        components.clear();
        components.addAll(dbHelperComponents.getAllComponents());
        adapterComponents.notifyDataSetChanged();
        showEmptyState(components.isEmpty(), R.string.no_components);
    }

    private void listShow() {
        components = dbHelperComponents.getAllComponents();
        if (adapterComponents != null) {
            adapterComponents.notifyDataSetChanged();
        }
    }

    @Override
    protected void onDestroy() {
        dbHelperComponents.close();
        super.onDestroy();
    }
}
