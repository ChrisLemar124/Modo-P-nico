package com.chris.prototipo_beta;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class InstruccionesActivity extends AppCompatActivity {

    public static final String EXTRA_EMERGENCIA = "EMERGENCIA";
    public static final String EXTRA_GRUPO = "GRUPO_EDAD";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instrucciones);

        String emergencia = getIntent().getStringExtra(EXTRA_EMERGENCIA);
        String grupo = getIntent().getStringExtra(EXTRA_GRUPO);

        if (emergencia == null) emergencia = "Primeros auxilios";
        if (grupo == null) grupo = "Protocolo general";

        TextView txtTitulo = findViewById(R.id.txtTituloGuia);
        TextView txtSubtitulo = findViewById(R.id.txtSubtituloGrupo);
        TextView txtPasos = findViewById(R.id.txtContenidoPasos);

        txtTitulo.setText(emergencia);
        txtSubtitulo.setText("Atención para: " + grupo);
        txtPasos.setText("Aquí mostraremos las instrucciones paso a paso para "
                + emergencia.toLowerCase() + " (" + grupo.toLowerCase() + ").");

        ImageButton btnRegresar = findViewById(R.id.btnRegresarInstrucciones);
        btnRegresar.setOnClickListener(v -> finish());

        Boton911Helper.configurar(findViewById(android.R.id.content));
    }
}