package com.e.stockmanager.Activitys;

import android.os.Bundle;
import android.widget.ListView;
import android.widget.Toast;

import com.e.stockmanager.DbHelpers.DbHelperComponents;
import com.e.stockmanager.R;
import com.e.stockmanager.Utils.AdapterComponents;
import com.e.stockmanager.Utils.ListComponents;

import java.util.ArrayList;

public class ComponentsStockActivity extends MainActivity {
    private DbHelperComponents dbHelperComponents;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        toolbar.setSubtitle(R.string.components_stock);
        dbHelperComponents = new DbHelperComponents(this);
        ArrayList<ListComponents> components = dbHelperComponents.getAllComponents();
        ListView listView = findViewById(R.id.list_view);
        listView.setAdapter(new AdapterComponents(this, components));
        showEmptyState(components.isEmpty(), R.string.no_components);
        listView.setOnItemClickListener((parent, view, position, id) ->
                Toast.makeText(this, components.get(position).getPartNumber(),
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        dbHelperComponents.close();
        super.onDestroy();
    }
}
