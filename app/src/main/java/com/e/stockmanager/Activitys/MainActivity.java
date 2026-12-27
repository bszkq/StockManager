package com.e.stockmanager.Activitys;

import static com.e.stockmanager.R.id.navi_compenents;
import static com.e.stockmanager.R.id.navi_computers;
import static com.e.stockmanager.R.id.navi_componets_stock;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;

import com.e.stockmanager.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.navigation.NavigationView;

public class MainActivity extends AppCompatActivity {
    protected Toolbar toolbar;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private BottomNavigationView bottomNavigationView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        hideStatusBar();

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
        Toast.makeText(this, "Please Select Database!", Toast.LENGTH_SHORT).show();
    }

    private void hideStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().getInsetsController().hide(
                    android.view.WindowInsets.Type.statusBars());
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_FULLSCREEN);
        }
    }
}