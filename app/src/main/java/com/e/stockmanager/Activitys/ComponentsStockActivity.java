package com.e.stockmanager.Activitys;

import android.os.Bundle;
import android.widget.AdapterView;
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
        toolbar.setSubtitle("Components Stock");
        dbHelperComponents = new DbHelperComponents(this);
        ArrayList<ListComponents> components = dbHelperComponents.getAllComponents();
        ListView listView = findViewById(R.id.list_view);
        listView.setAdapter(new AdapterComponents(this, components));
        showEmptyState(components.isEmpty(), R.string.no_components);
        listView.setOnItemClickListener((AdapterView<?> parent, android.view.View view,
                                         int position, long id) ->
                Toast.makeText(this, components.get(position).getPartNumber(),
                        Toast.LENGTH_SHORT).show());
    }

    @Override
    protected void onDestroy() {
        dbHelperComponents.close();
        super.onDestroy();
    }
}
