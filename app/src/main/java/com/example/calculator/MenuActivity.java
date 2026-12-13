
package com.example.calculator;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.widget.Toolbar;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_menu);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
    }

    // Afficher le menu ⋮
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {

        getMenuInflater().inflate(R.menu.main_menu, menu);

        return true;
    }

    // Gérer les clics sur les options du menu
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {

        int id = item.getItemId();

        if (id == R.id.menu_standard) {

            Intent intent = new Intent(
                    MenuActivity.this,
                    MainActivity.class
            );

            startActivity(intent);
            return true;
        }

        else if (id == R.id.menu_scientifique) {

            Intent intent = new Intent(
                    MenuActivity.this,
                    ScientificActivity.class
            );

            startActivity(intent);
            return true;
        }

        else if (id == R.id.menu_graphique) {

            Intent intent = new Intent(
                    MenuActivity.this,
                    GraphActivity.class
            );

            startActivity(intent);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
