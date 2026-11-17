package com.chris.prototipo_beta;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class SubMenuActivity extends AppCompatActivity {

    public static final String EXTRA_OPCIONES = "OPCIONES_SUBMENU";
    public static final String EXTRA_IMAGENES = "IMAGENES_SUBMENU";

    private String emergenciaSeleccionada;
    private boolean navegando = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sub_menu);

        emergenciaSeleccionada = getIntent().getStringExtra(InstruccionesActivity.EXTRA_EMERGENCIA);
        String[] opciones = getIntent().getStringArrayExtra(EXTRA_OPCIONES);
        int[] imagenes = getIntent().getIntArrayExtra(EXTRA_IMAGENES);

        if (emergenciaSeleccionada == null) {
            emergenciaSeleccionada = "Primeros auxilios";
        }
        if (opciones == null || opciones.length < 4) {
            opciones = new String[]{"Opción 1", "Opción 2", "Opción 3", "Opción 4"};
        }

        TextView txtTitulo = findViewById(R.id.txtTituloSubMenu);
        txtTitulo.setText(emergenciaSeleccionada);

        ImageButton btnRegresar = findViewById(R.id.btnRegresarSubMenu);
        btnRegresar.setOnClickListener(v -> finish());

        View[] cards = {
                findViewById(R.id.cardOpcion1),
                findViewById(R.id.cardOpcion2),
                findViewById(R.id.cardOpcion3),
                findViewById(R.id.cardOpcion4)
        };

        View[] fills = {
                findViewById(R.id.fillOpcion1),
                findViewById(R.id.fillOpcion2),
                findViewById(R.id.fillOpcion3),
                findViewById(R.id.fillOpcion4)
        };

        ImageView[] imageViews = {
                findViewById(R.id.imgOpcion1),
                findViewById(R.id.imgOpcion2),
                findViewById(R.id.imgOpcion3),
                findViewById(R.id.imgOpcion4)
        };

        TextView[] textos = {
                findViewById(R.id.txtOpcion1),
                findViewById(R.id.txtOpcion2),
                findViewById(R.id.txtOpcion3),
                findViewById(R.id.txtOpcion4)
        };

        for (int i = 0; i < 4; i++) {
            final String opcionElegida = opciones[i];
            int imgId = (imagenes != null && imagenes.length > i) ? imagenes[i] : 0;

            if (imgId != 0) {
                imageViews[i].setImageResource(imgId);
                textos[i].setVisibility(View.GONE);
            } else {
                textos[i].setText(opcionElegida);
                textos[i].setVisibility(View.VISIBLE);
            }

            configurarBotonAnimado(cards[i], fills[i], textos[i], imgId != 0, () -> abrirInstrucciones(opcionElegida));
        }

        Boton911Helper.configurar(findViewById(android.R.id.content));
    }

    @Override
    protected void onResume() {
        super.onResume();
        navegando = false;
    }

    private void abrirInstrucciones(String subcategoria) {
        if (navegando) return;
        navegando = true;

        Intent intent = new Intent(SubMenuActivity.this, InstruccionesActivity.class);
        intent.putExtra(InstruccionesActivity.EXTRA_EMERGENCIA, emergenciaSeleccionada);
        intent.putExtra(InstruccionesActivity.EXTRA_GRUPO, subcategoria.replace("\n", " "));
        startActivity(intent);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void configurarBotonAnimado(View card, View fillView, TextView textView, boolean tieneImagen, Runnable accion) {
        int colorRojoVino = ContextCompat.getColor(this, R.color.rojo_vino);

        card.post(() -> {
            fillView.setTranslationY(card.getHeight());
            fillView.setVisibility(View.VISIBLE);
        });

        card.setOnTouchListener((v, event) -> {
            if (navegando) return true;

            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    v.animate()
                            .scaleX(0.92f)
                            .scaleY(0.92f)
                            .setDuration(110)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();

                    fillView.animate()
                            .translationY(0f)
                            .setDuration(160)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();

                    if (!tieneImagen) textView.setTextColor(Color.WHITE);
                    return true;

                case MotionEvent.ACTION_UP:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(220)
                            .setInterpolator(new OvershootInterpolator(2.2f))
                            .start();

                    v.postDelayed(() -> {
                        accion.run();
                        fillView.animate()
                                .translationY(v.getHeight())
                                .setDuration(180)
                                .start();
                        if (!tieneImagen) textView.setTextColor(colorRojoVino);
                    }, 160);
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    fillView.animate().translationY(v.getHeight()).setDuration(120).start();
                    if (!tieneImagen) textView.setTextColor(colorRojoVino);
                    return true;
            }
            return false;
        });
    }
}