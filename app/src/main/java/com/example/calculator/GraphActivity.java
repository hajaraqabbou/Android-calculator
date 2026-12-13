
package com.example.calculator;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class GraphActivity extends AppCompatActivity {

    Spinner spinnerFunction;
    Button btnTracer;
    GraphView graphView;

    String[] functions = {
            "y = x",
            "y = x²",
            "y = sin(x)",
            "y = cos(x)"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_graph);

        spinnerFunction = findViewById(R.id.spinnerFunction);
        btnTracer = findViewById(R.id.btnTracer);
        FrameLayout container = findViewById(R.id.graphContainer);

        // Remplir la liste des fonctions
        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                functions
        );

        spinnerFunction.setAdapter(adapter);

        // Créer la zone du graphique
        graphView = new GraphView();
        container.addView(graphView);

        // Tracer la fonction sélectionnée
        btnTracer.setOnClickListener(v -> {
            int position = spinnerFunction.getSelectedItemPosition();
            graphView.setFunction(position);
        });
    }

    // View personnalisée pour dessiner le graphe
    private class GraphView extends View {

        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        int selectedFunction = 0;

        GraphView() {
            super(GraphActivity.this);
        }

        void setFunction(int position) {
            selectedFunction = position;
            invalidate();
        }

        // Calculer y selon x
        double calculateY(double x) {
            switch (selectedFunction) {
                case 0:
                    return x;

                case 1:
                    return x * x;

                case 2:
                    return Math.sin(x);

                case 3:
                    return Math.cos(x);

                default:
                    return 0;
            }
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float width = getWidth();
            float height = getHeight();

            if (width <= 0 || height <= 0) {
                return;
            }

            canvas.drawColor(Color.WHITE);

            float centerX = width / 2f;
            float centerY = height / 2f;

            // Échelle : 30 pixels pour une unité
            float scale = 30f;

            // Dessiner la grille
            paint.setColor(Color.LTGRAY);
            paint.setStrokeWidth(1f);
            paint.setStyle(Paint.Style.STROKE);

            for (float x = centerX; x < width; x += scale) {
                canvas.drawLine(x, 0, x, height, paint);
            }

            for (float x = centerX - scale; x >= 0; x -= scale) {
                canvas.drawLine(x, 0, x, height, paint);
            }

            for (float y = centerY; y < height; y += scale) {
                canvas.drawLine(0, y, width, y, paint);
            }

            for (float y = centerY - scale; y >= 0; y -= scale) {
                canvas.drawLine(0, y, width, y, paint);
            }

            // Dessiner les axes X et Y
            paint.setColor(Color.BLACK);
            paint.setStrokeWidth(3f);

            canvas.drawLine(0, centerY, width, centerY, paint);
            canvas.drawLine(centerX, 0, centerX, height, paint);

            // Dessiner la courbe
            paint.setColor(Color.BLUE);
            paint.setStrokeWidth(4f);
            paint.setStyle(Paint.Style.STROKE);

            Path path = new Path();
            boolean started = false;

            for (int pixelX = 0; pixelX < (int) width; pixelX++) {

                double x = (pixelX - centerX) / scale;
                double y = calculateY(x);

                float pixelY = centerY - (float) (y * scale);

                if (!Double.isFinite(y)) {
                    started = false;
                    continue;
                }

                if (!started) {
                    path.moveTo(pixelX, pixelY);
                    started = true;
                } else {
                    path.lineTo(pixelX, pixelY);
                }
            }

            canvas.drawPath(path, paint);
        }
    }
}
