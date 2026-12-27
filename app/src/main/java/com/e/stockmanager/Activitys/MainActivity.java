package com.e.stockmanager.Activitys;

import static com.e.stockmanager.R.id.navi_compenents;
import static com.e.stockmanager.R.id.navi_computers;
import static com.e.stockmanager.R.id.navi_componets_stock;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.ListView;
import android.widget.Toast;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.e.stockmanager.R;
import com.e.stockmanager.Utils.ThemeManager;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {
    protected Toolbar toolbar;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbar = findViewById(R.id.tool_Bar);
        setSupportActionBar(toolbar);
        drawerLayout = findViewById(R.id.drawerlayout);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.open, R.string.close);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        navigationView = findViewById(R.id.navigation_view);
        navigationView.setNavigationItemSelectedListener(this::onNavigationItemSelected_NavigationView);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        bottomNavigationView.setOnItemSelectedListener(this::onNavigationItemSelected_BottomView);

        toolbar.setSubtitle(R.string.app_name);
    }

    public boolean onNavigationItemSelected_NavigationView(@NonNull MenuItem menuItem) {
       if(menuItem.getItemId() == navi_compenents){
           startActivity(new Intent(this, ComponentsActivity.class));
           finish();
      }else if(menuItem.getItemId() == navi_computers){
           startActivity(new Intent(this, ComputersActivity.class));
           finish();
      }else if(menuItem.getItemId() == navi_componets_stock){
           startActivity(new Intent(this, ComponentsStockActivity.class));
           finish();
       }
        drawerLayout.closeDrawer(GravityCompat.START);
        return true;
    }

    public boolean onNavigationItemSelected_BottomView(@NonNull MenuItem menuItem) {
       if(menuItem.getItemId() == R.id.bottom_nav_setting){
           startActivity(new Intent(this, SettingActivity.class));
       }else if(menuItem.getItemId() == R.id.bottom_nav_home){
          if (getClass() == MainActivity.class) {
              finishAffinity();
          } else {
              startActivity(new Intent(this, MainActivity.class));
              finish();
          }
       }else if(menuItem.getItemId() == R.id.bottom_nav_add){
           OnBottomNavigation_Add();
       }
        return true;
    }

    public void OnBottomNavigation_Add(){
        Toast.makeText(this, R.string.please_select_database, Toast.LENGTH_SHORT).show();
    }

    protected void showEmptyState(boolean empty, int messageResId) {
        TextView emptyView = findViewById(R.id.list_empty);
        ListView listView = findViewById(R.id.list_view);
        if (emptyView == null || listView == null) {
            return;
        }
        emptyView.setText(messageResId);
        emptyView.setVisibility(empty ? View.VISIBLE : View.GONE);
        listView.setVisibility(empty ? View.GONE : View.VISIBLE);
    }
}