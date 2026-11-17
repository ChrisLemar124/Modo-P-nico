package com.chris.prototipo_beta;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private GridLayout gridBotones;
    private EditText etBuscar;
    private boolean navegando = false;

    private static final String[] GRUPOS_EDAD = {
            "Niños",
            "Mujeres\nembarazadas",
            "Jóvenes\ny adultos",
            "Adultos\nmayores"
    };

    private static final String[] ZONAS_FRACTURA = {
            "Brazo o pierna",
            "Cabeza, cuello\no espalda",
            "Costillas\no cadera",
            "Fractura expuesta\n(con sangre)"
    };

    private final Emergencia[] emergencias = {
            new Emergencia("Atragantamiento", GRUPOS_EDAD),
            new Emergencia("Ataque al corazón", GRUPOS_EDAD),
            new Emergencia("Intoxicación", GRUPOS_EDAD),
            new Emergencia("Fracturas", ZONAS_FRACTURA),
            new Emergencia("Heridas abiertas", null),
            new Emergencia("Quemaduras", null),
            new Emergencia("Golpes de calor", null),
            new Emergencia("Crisis de ansiedad o pánico", null),
            new Emergencia("Picaduras de insectos", null),
            new Emergencia("Contusiones", null)
    };

    private final ActivityResultLauncher<Intent> vozLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> resultados = result.getData()
                            .getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (resultados != null && !resultados.isEmpty()) {
                        String textoDictado = resultados.get(0);
                        etBuscar.setText(textoDictado);
                        etBuscar.setSelection(textoDictado.length());
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        gridBotones = findViewById(R.id.gridBotones);
        etBuscar = findViewById(R.id.etBuscar);
        View btnVoz = findViewById(R.id.btnVoz);

        mostrarBotonesFiltrados("");

        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                mostrarBotonesFiltrados(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        btnVoz.setOnClickListener(v -> {
            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(150)
                            .setInterpolator(new OvershootInterpolator(2.0f)).start()
            ).start();

            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, new Locale("es", "MX"));
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Di la emergencia que necesitas...");

            try {
                vozLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Búsqueda por voz no disponible", Toast.LENGTH_SHORT).show();
            }
        });

        Button btn911 = findViewById(R.id.btn911);
        btn911.setOnClickListener(v -> {
            if (navegando) return;
            navegando = true;

            v.animate().scaleX(0.9f).scaleY(0.9f).setDuration(80).withEndAction(() ->
                    v.animate().scaleX(1f).scaleY(1f).setDuration(160)
                            .setInterpolator(new OvershootInterpolator(2.0f)).withEndAction(() -> {
                                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"));
                                startActivity(intent);
                            }).start()
            ).start();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        navegando = false;
    }

    private void mostrarBotonesFiltrados(String consulta) {
        gridBotones.removeAllViews();
        String filtroLimpio = quitarAcentos(consulta.toLowerCase().trim());
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Emergencia emergencia : emergencias) {
            String titulo = emergencia.getTitulo();
            String tituloLimpio = quitarAcentos(titulo.toLowerCase());

            if (filtroLimpio.isEmpty() || tituloLimpio.contains(filtroLimpio)) {
                View itemView = inflater.inflate(R.layout.item_boton_emergencia, gridBotones, false);
                View fillView = itemView.findViewById(R.id.fillBoton);
                TextView txtView = itemView.findViewById(R.id.txtBoton);

                txtView.setText(titulo);

                GridLayout.LayoutParams params = (GridLayout.LayoutParams) itemView.getLayoutParams();
                params.width = 0;
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                itemView.setLayoutParams(params);

                configurarBotonAnimado(itemView, fillView, txtView, () -> navegarSegunEmergencia(emergencia));

                gridBotones.addView(itemView);
            }
        }
    }

    private void navegarSegunEmergencia(Emergencia emergencia) {
        if (navegando) return;
        navegando = true;

        Intent intent;
        if (emergencia.tieneSubmenu()) {
            intent = new Intent(MainActivity.this, SubMenuActivity.class);
            intent.putExtra(InstruccionesActivity.EXTRA_EMERGENCIA, emergencia.getTitulo());
            intent.putExtra(SubMenuActivity.EXTRA_OPCIONES, emergencia.getOpcionesSubmenu());
        } else {
            intent = new Intent(MainActivity.this, InstruccionesActivity.class);
            intent.putExtra(InstruccionesActivity.EXTRA_EMERGENCIA, emergencia.getTitulo());
            intent.putExtra(InstruccionesActivity.EXTRA_GRUPO, "Protocolo general");
        }
        startActivity(intent);
    }

    private String quitarAcentos(String texto) {
        String normalizado = Normalizer.normalize(texto, Normalizer.Form.NFD);
        return normalizado.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }

    @SuppressLint("ClickableViewAccessibility")
    private void configurarBotonAnimado(View card, View fillView, TextView textView, Runnable accionAlHacerClick) {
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

                    textView.setTextColor(Color.WHITE);
                    return true;

                case MotionEvent.ACTION_UP:
                    v.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(220)
                            .setInterpolator(new OvershootInterpolator(2.2f))
                            .start();

                    v.postDelayed(() -> {
                        accionAlHacerClick.run();
                        fillView.animate()
                                .translationY(v.getHeight())
                                .setDuration(180)
                                .start();
                        textView.setTextColor(colorRojoVino);
                    }, 160);
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    fillView.animate().translationY(v.getHeight()).setDuration(120).start();
                    textView.setTextColor(colorRojoVino);
                    return true;
            }
            return false;
        });
    }
}