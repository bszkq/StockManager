package com.e.stockmanager.Activitys;

import android.app.AlertDialog;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.LinearLayout;
import android.widget.Toast;

import com.e.stockmanager.DbHelpers.DbHelperComputers;
import com.e.stockmanager.R;
import com.e.stockmanager.Utils.AdapterComputers;
import com.e.stockmanager.Utils.ListComputers;

import java.util.ArrayList;

public class ComputersActivity extends MainActivity {
    private ArrayList<ListComputers> computers;
    private AdapterComputers adapter;
    private DbHelperComputers dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        toolbar.setSubtitle("Computers");
        dbHelper = new DbHelperComputers(this);
        ListView listView = findViewById(R.id.list_view);
        computers = dbHelper.getAllComputers();
        adapter = new AdapterComputers(this, computers);
        listView.setAdapter(adapter);
        showEmptyState(computers.isEmpty(), R.string.no_computers);
        listView.setOnItemClickListener((parent, view, position, id) ->
                showComputerOptions(computers.get(position)));
    }

    @Override
    public void OnBottomNavigation_Add() {
        showComputerDialog(null);
    }

    private void showComputerOptions(ListComputers computer) {
        new AlertDialog.Builder(this)
                .setTitle(computer.getName())
                .setItems(new CharSequence[]{"Edit", "Delete"},
                        (dialog, which) -> {
                            if (which == 0) {
                                showComputerDialog(computer);
                            } else {
                                confirmDelete(computer);
                            }
                        })
                .show();
    }

    private void confirmDelete(ListComputers computer) {
        new AlertDialog.Builder(this)
                .setTitle("Delete computer")
                .setMessage("Delete " + computer.getName() + "?")
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteComputer(computer.getId()) > 0) {
                        refreshComputers();
                        Toast.makeText(this, "Computer deleted",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Could not delete computer",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .show();
    }

    private void showComputerDialog(ListComputers existing) {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding / 2, padding, padding / 2);

        EditText name = createField("Name", InputType.TYPE_CLASS_TEXT);
        EditText model = createField("Model", InputType.TYPE_CLASS_TEXT);
        EditText serialNumber = createField("Serial number", InputType.TYPE_CLASS_TEXT);
        EditText description = createField("Description",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText quantity = createField("Quantity", InputType.TYPE_CLASS_NUMBER);

        container.addView(name);
        container.addView(model);
        container.addView(serialNumber);
        container.addView(description);
        container.addView(quantity);

        if (existing != null) {
            name.setText(existing.getName());
            model.setText(existing.getModel());
            serialNumber.setText(existing.getSerialNumber());
            description.setText(existing.getDescription());
            quantity.setText(String.valueOf(existing.getQuantity()));
        }

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Add Computer" : "Edit Computer")
                .setView(container)
                .setNegativeButton("Cancel", null)
                .setPositiveButton(existing == null ? "Add" : "Save", null)
                .create();

        dialog.setOnShowListener(showDialog -> {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(view -> {
                String nameValue = name.getText().toString().trim();
                String quantityValue = quantity.getText().toString().trim();
                if (nameValue.isEmpty()) {
                    name.setError("Name is required");
                    name.requestFocus();
                    return;
                }
                Long excludedId = existing == null ? null : existing.getId();
                if (dbHelper.computerExists(nameValue, excludedId)) {
                    name.setError("A computer with this name already exists");
                    name.requestFocus();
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
                    savedId = dbHelper.insertComputer(
                            nameValue,
                            model.getText().toString().trim(),
                            serialNumber.getText().toString().trim(),
                            description.getText().toString().trim(),
                            quantityNumber);
                } else {
                    savedId = dbHelper.updateComputer(
                            existing.getId(), nameValue,
                            model.getText().toString().trim(),
                            serialNumber.getText().toString().trim(),
                            description.getText().toString().trim(),
                            quantityNumber);
                }
                if (savedId == -1 || (existing != null && savedId == 0)) {
                    Toast.makeText(this, "Could not save computer",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                refreshComputers();
                dialog.dismiss();
                Toast.makeText(this,
                        existing == null ? "Computer added" : "Computer updated",
                        Toast.LENGTH_SHORT).show();
            });
        });
        dialog.show();
    }

    private EditText createField(String hint, int inputType) {
        EditText field = new EditText(this);
        field.setHint(hint);
        field.setInputType(inputType);
        field.setSingleLine((inputType & InputType.TYPE_TEXT_FLAG_MULTI_LINE) == 0);
        field.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        return field;
    }

    private void refreshComputers() {
        computers.clear();
        computers.addAll(dbHelper.getAllComputers());
        adapter.notifyDataSetChanged();
        showEmptyState(computers.isEmpty(), R.string.no_computers);
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }
}
