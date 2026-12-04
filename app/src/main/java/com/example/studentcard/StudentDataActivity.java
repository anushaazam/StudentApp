package com.example.studentcard;

import android.content.Intent;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.Arrays;

public class StudentDataActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    MaterialToolbar toolbar;
    TabLayout tabLayout;
    NavigationView navView;
    ListView listView;

    // DATA SOURCE: internal lists (sample data)
    ArrayList<String> courses = new ArrayList<>(Arrays.asList(
            "Mobile App Development",
            "Machine Learning",
            "Operating Systems",
            "Artificial Neural Networks",
            "Knowledge Representation & Reasoning"));

    ArrayList<String> attendance = new ArrayList<>(Arrays.asList(
            "Mobile App Development - 92%",
            "Machine Learning - 88%",
            "Operating Systems - 85%",
            "Artificial Neural Networks - 90%",
            "Knowledge Representation & Reasoning - 80%"));

    ArrayList<String> results = new ArrayList<>(Arrays.asList(
            "Mobile App Development - Assignment 1: 3/3",
            "Machine Learning - Quiz 1: 8/10",
            "Operating Systems - Quiz 1: 7/10",
            "Artificial Neural Networks - Quiz 1: 9/10"));

    ArrayList<ArrayList<String>> allLists = new ArrayList<>();
    ArrayAdapter<String> adapter;   // ADAPTER

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_data);

        drawerLayout = findViewById(R.id.drawerLayout);
        toolbar = findViewById(R.id.toolbar);
        tabLayout = findViewById(R.id.tabLayout);
        navView = findViewById(R.id.navView);
        listView = findViewById(R.id.listView);

        allLists.add(courses);
        allLists.add(attendance);
        allLists.add(results);

        // Toolbar + hamburger icon for the drawer
        setSupportActionBar(toolbar);
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar, R.string.open_drawer, R.string.close_drawer);
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();
        int blue = getResources().getColor(R.color.brand_blue, getTheme());
        toggle.getDrawerArrowDrawable().setColor(blue);
        if (toolbar.getOverflowIcon() != null) {
            toolbar.getOverflowIcon().setTint(blue);
        }

        // TABS
        tabLayout.addTab(tabLayout.newTab().setText("Courses"));
        tabLayout.addTab(tabLayout.newTab().setText("Attendance"));
        tabLayout.addTab(tabLayout.newTab().setText("Results"));

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                showTab(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) { }

            @Override
            public void onTabReselected(TabLayout.Tab tab) { }
        });

        // Open the tab that was tapped on the Dashboard
        int startTab = getIntent().getIntExtra("tab", 0);
        tabLayout.getTabAt(startTab).select();
        showTab(startTab);

        // CONTEXT MENU (long press on an item)
        registerForContextMenu(listView);

        // POPUP MENU (tap on an item)
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                showPopup(view, position);
            }
        });

        // NAVIGATION DRAWER clicks
        navView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(MenuItem item) {
                int id = item.getItemId();
                if (id == R.id.nav_dashboard) {
                    startActivity(new Intent(StudentDataActivity.this, MainActivity.class));
                } else if (id == R.id.nav_courses) {
                    tabLayout.getTabAt(0).select();
                } else if (id == R.id.nav_attendance) {
                    tabLayout.getTabAt(1).select();
                } else if (id == R.id.nav_results) {
                    tabLayout.getTabAt(2).select();
                } else if (id == R.id.nav_profile) {
                    startActivity(new Intent(StudentDataActivity.this, ProfileActivity.class));
                } else if (id == R.id.nav_logout) {
                    Intent i = new Intent(StudentDataActivity.this, LoginActivity.class);
                    i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(i);
                }
                drawerLayout.closeDrawers();
                return true;
            }
        });
    }

    // Show the list that belongs to the selected tab
    private void showTab(int position) {
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, allLists.get(position));
        listView.setAdapter(adapter);
    }

    //OPTIONS MENU
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.opt_add) {
            adapter.add("New Item " + (adapter.getCount() + 1));
        } else if (id == R.id.opt_clear) {
            adapter.clear();
        } else if (id == R.id.opt_about) {
            Toast.makeText(this, "Student Portal - Assignment 3", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    //CONTEXT MENU
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Choose action");
        getMenuInflater().inflate(R.menu.context_menu, menu);
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        int position = info.position;
        String text = adapter.getItem(position);

        if (item.getItemId() == R.id.ctx_delete) {
            adapter.remove(text);
            Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == R.id.ctx_duplicate) {
            adapter.insert(text + " (copy)", position + 1);
        }
        return true;
    }

    //POPUP MENU
    private void showPopup(View view, final int position) {
        PopupMenu popup = new PopupMenu(this, view);
        popup.getMenuInflater().inflate(R.menu.popup_menu, popup.getMenu());

        popup.setOnMenuItemClickListener(new PopupMenu.OnMenuItemClickListener() {
            @Override
            public boolean onMenuItemClick(MenuItem item) {
                String text = adapter.getItem(position);
                if (item.getItemId() == R.id.pop_details) {
                    Toast.makeText(StudentDataActivity.this, text, Toast.LENGTH_LONG).show();
                } else if (item.getItemId() == R.id.pop_important) {
                    adapter.remove(text);
                    adapter.insert("* " + text, position);
                }
                return true;
            }
        });
        popup.show();
    }
}