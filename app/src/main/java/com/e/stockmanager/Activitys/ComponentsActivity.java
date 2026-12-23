package com.e.stockmanager.Activitys;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;

import com.e.stockmanager.DbHelpers.DbHelperComponents;
import com.e.stockmanager.R;
import com.e.stockmanager.Utils.AdapterComponents;
import com.e.stockmanager.Utils.ListComponents;

import java.util.ArrayList;

public class ComponentsActivity extends MainActivity {
    private ListView listView;
    private ArrayList<ListComponents> components;
    private AdapterComponents adapterComponents;
    private DbHelperComponents dbHelperComponents;
    private ActivityResultLauncher<String> pdfPicker;
    private String selectedDataSheetUri = "";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        toolbar.setSubtitle("Components");
        dbHelperComponents = new DbHelperComponents(this);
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
        listView = findViewById(R.id.list_view);
        listShow();
        adapterComponents = new AdapterComponents(this, components);
        listView.setAdapter(adapterComponents);
        listView.setOnItemClickListener((parent, view, position, id) ->
                showComponentOptions(components.get(position)));
    }

    @Override
    public void OnBottomNavigation_Add() {
        showComponentDialog(null);
    }

    private void showComponentOptions(ListComponents component) {
        CharSequence[] options = component.getDataSheetPath() == null
                || component.getDataSheetPath().isEmpty()
                ? new CharSequence[]{"Edit", "Delete"}
                : new CharSequence[]{"Open data sheet", "Edit", "Delete"};

        new AlertDialog.Builder(this)
                .setTitle(component.getPartNumber())
                .setItems(options, (dialog, which) -> {
                    if (options[which].equals("Open data sheet")) {
                        openDataSheet(component.getDataSheetPath());
                    } else if (options[which].equals("Edit")) {
                        showComponentDialog(component);
                    } else {
                        confirmDelete(component);
                    }
                })
                .show();
    }

    private void openDataSheet(String uriValue) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uriValue));
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(intent);
        } catch (Exception exception) {
            Toast.makeText(this, "Could not open data sheet",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(ListComponents component) {
        new AlertDialog.Builder(this)
                .setTitle("Delete component")
                .setMessage("Delete " + component.getPartNumber() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelperComponents.deleteComponent(component.getId()) > 0) {
                        refreshComponents();
                        Toast.makeText(this, "Component deleted",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Could not delete component",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showComponentDialog(ListComponents existing) {
        selectedDataSheetUri = "";
        View dialogView = getLayoutInflater().inflate(R.layout.component_layout_add, null);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Component" : "Edit Component")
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
        if (existing != null) {
            partNumber.setText(existing.getPartNumber());
            type.setText(existing.getType());
            packageName.setText(existing.getPackageName());
            packageBeside.setText(existing.getPackage_Beside());
            description.setText(existing.getDescription());
            quantity.setText(String.valueOf(existing.getQty()));
            selectedDataSheetUri = existing.getDataSheetPath();
        }

        dialogView.findViewById(R.id.components_layout_add_btn_cancel)
                .setOnClickListener(view -> dialog.dismiss());
        dialogView.findViewById(R.id.components_layout_add_btn_selectpdf)
                .setOnClickListener(view -> pdfPicker.launch("application/pdf"));
        dialogView.findViewById(R.id.components_layout_add_btn_Add)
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
                    if (existing == null) {
                        savedId = dbHelperComponents.insertComponent(
                            partNumberValue,
                            typeValue,
                            packageName.getText().toString().trim(),
                            packageBeside.getText().toString().trim(),
                            description.getText().toString().trim(),
                            "",
                            selectedDataSheetUri,
                            quantityNumber);
                    } else {
                        savedId = dbHelperComponents.updateComponent(
                                existing.getId(), partNumberValue, typeValue,
                                packageName.getText().toString().trim(),
                                packageBeside.getText().toString().trim(),
                                description.getText().toString().trim(),
                                "", selectedDataSheetUri, quantityNumber);
                    }
                    if (savedId == -1 || (existing != null && savedId == 0)) {
                        Toast.makeText(this, "Could not save component",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }
                    refreshComponents();
                    dialog.dismiss();
                    Toast.makeText(this,
                            existing == null ? "Component added" : "Component updated",
                            Toast.LENGTH_SHORT).show();
                });
        dialog.show();
    }

    private void refreshComponents() {
        components.clear();
        components.addAll(dbHelperComponents.getAllComponents());
        adapterComponents.notifyDataSetChanged();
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
