package com.chris.prototipo_beta;

import android.annotation.SuppressLint;
import android.content.Intent;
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
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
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

    private static final int[] IMAGENES_EDAD = {
            R.drawable.img_ninos,
            R.drawable.img_mujereembarazada,
            R.drawable.img_jovenes,
            R.drawable.img_adultosmayores
    };

    private static final String[] ZONAS_FRACTURA = {
            "Brazo o pierna",
            "Cabeza, cuello\no espalda",
            "Costillas\no cadera",
            "Fractura expuesta\n(con sangre)"
    };

    private final Emergencia[] emergencias = {
            new Emergencia("Atragantamiento", R.drawable.img_atragantamiento, GRUPOS_EDAD, IMAGENES_EDAD, new String[]{
                    "ahogo", "se ahoga", "asfixia", "comida atorada", "no puede respirar",
                    "garganta", "tragando", "heimlich", "bebe ahogandose", "atoro"
            }),
            new Emergencia("Ataque al corazón", R.drawable.img_ataquecorazon, GRUPOS_EDAD, IMAGENES_EDAD, new String[]{
                    "infarto", "pecho", "dolor de pecho", "paro", "paro cardiaco",
                    "corazon", "desmayo", "no respira", "rcp", "brazo izquierdo", "presion"
            }),
            new Emergencia("Intoxicación", R.drawable.img_envenenamiento, GRUPOS_EDAD, IMAGENES_EDAD, new String[]{
                    "envenenamiento", "veneno", "tomo cloro", "pastillas", "medicamento",
                    "comida echada a perder", "vomito", "gas", "quimico", "sobredosis", "alergia"
            }),
            new Emergencia("Fracturas", R.drawable.img_fractura, ZONAS_FRACTURA, null, new String[]{
                    "hueso roto", "se rompio", "quebro", "zafadura", "esguince",
                    "torcedura", "no puede mover", "brazo roto", "pierna rota", "cuello", "espalda"
            }),
            new Emergencia("Heridas abiertas", R.drawable.img_heridas, null, null, new String[]{
                    "cortada", "sangre", "sangrado", "hemorragia", "cuchillo",
                    "vidrio", "raspon profundo", "se corto", "desangrando", "mordida", "abierta"
            }),
            new Emergencia("Quemaduras", R.drawable.img_quemadura, null, null, new String[]{
                    "quemo", "fuego", "agua hirviendo", "aceite", "sol",
                    "ampolla", "plancha", "estufa", "electricidad", "toques", "lumbre"
            }),
            new Emergencia("Golpes de calor", R.drawable.img_golpecalor, null, null, new String[]{
                    "insolacion", "mucho calor", "deshidratacion", "mareo por calor",
                    "solazo", "bochorno", "fiebre alta", "sudoracion", "calor"
            }),
            new Emergencia("Crisis de ansiedad o pánico", R.drawable.img_ansiedad, null, null, new String[]{
                    "nervios", "ataque de panico", "ansiedad", "hiperventilando",
                    "falta el aire", "temblando", "miedo", "estres", "alterado", "no se calma"
            }),
            new Emergencia("Picaduras de insectos", R.drawable.img_picaduras, null, null, new String[]{
                    "piquete", "picadura", "abeja", "avispa", "alacran",
                    "arana", "mosquito", "zancudo", "roncha", "aguijon", "hormiga", "bicho"
            }),
            new Emergencia("Contusiones", R.drawable.img_contusiones, null, null, new String[]{
                    "golpe", "golpe en la cabeza", "chichon", "moreton", "caida",
                    "machucon", "se pego", "choque", "inflamacion", "cabeza"
            })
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
                Toast.makeText(this, "Busqueda por voz no disponible", Toast.LENGTH_SHORT).show();
            }
        });

        Boton911Helper.configurar(findViewById(android.R.id.content));
    }

    @Override
    protected void onResume() {
        super.onResume();
        navegando = false;
    }

    private void mostrarBotonesFiltrados(String consulta) {
        gridBotones.removeAllViews();
        LayoutInflater inflater = LayoutInflater.from(this);

        for (Emergencia emergencia : emergencias) {
            if (emergencia.coincideConBusqueda(consulta)) {
                View itemView = inflater.inflate(R.layout.item_boton_emergencia, gridBotones, false);
                View fillView = itemView.findViewById(R.id.fillBoton);
                ImageView imgView = itemView.findViewById(R.id.imgBoton);

                if (emergencia.getImagenResId() != 0) {
                    imgView.setImageResource(emergencia.getImagenResId());
                }

                GridLayout.LayoutParams params = (GridLayout.LayoutParams) itemView.getLayoutParams();
                params.width = 0;
                params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
                itemView.setLayoutParams(params);

                configurarBotonAnimado(itemView, fillView, () -> navegarSegunEmergencia(emergencia));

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
            intent.putExtra(SubMenuActivity.EXTRA_IMAGENES, emergencia.getImagenesSubmenu());
        } else {
            intent = new Intent(MainActivity.this, InstruccionesActivity.class);
            intent.putExtra(InstruccionesActivity.EXTRA_EMERGENCIA, emergencia.getTitulo());
            intent.putExtra(InstruccionesActivity.EXTRA_GRUPO, "Protocolo general");
        }
        startActivity(intent);
    }

    @SuppressLint("ClickableViewAccessibility")
    private void configurarBotonAnimado(View card, View fillView, Runnable accionAlHacerClick) {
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
                    }, 160);
                    return true;

                case MotionEvent.ACTION_CANCEL:
                    v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(120).start();
                    fillView.animate().translationY(v.getHeight()).setDuration(120).start();
                    return true;
            }
            return false;
        });
    }
}