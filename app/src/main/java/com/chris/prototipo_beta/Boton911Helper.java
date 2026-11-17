package com.chris.prototipo_beta;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.TextView;
import com.google.android.material.progressindicator.CircularProgressIndicator;

public class Boton911Helper {

    private static final int TIEMPO_MANTENER_MS = 1500;
    private static final int PROGRESO_MAX = 1000;

    @SuppressLint("ClickableViewAccessibility")
    public static void configurar(View rootView) {
        View cardBtn = rootView.findViewById(R.id.cardBtn911);
        CircularProgressIndicator progreso = rootView.findViewById(R.id.progreso911);
        TextView txtHint = rootView.findViewById(R.id.txtHint911);

        if (cardBtn == null || progreso == null) return;

        final ValueAnimator[] animadorLlenado = {null};
        final boolean[] llamadaDisparada = {false};

        cardBtn.setOnTouchListener((v, event) -> {
            switch (event.getAction()) {
                case MotionEvent.ACTION_DOWN:
                    llamadaDisparada[0] = false;
                    if (txtHint != null) txtHint.setText("Marcando...");

                    // Crece suavemente mientras se mantiene presionado
                    v.animate()
                            .scaleX(1.08f)
                            .scaleY(1.08f)
                            .setDuration(180)
                            .setInterpolator(new DecelerateInterpolator())
                            .start();

                    if (animadorLlenado[0] != null) {
                        animadorLlenado[0].cancel();
                    }

                    animadorLlenado[0] = ValueAnimator.ofInt(progreso.getProgress(), PROGRESO_MAX);
                    animadorLlenado[0].setDuration(TIEMPO_MANTENER_MS);
                    animadorLlenado[0].setInterpolator(new LinearInterpolator());
                    animadorLlenado[0].addUpdateListener(animation ->
                            progreso.setProgress((int) animation.getAnimatedValue())
                    );

                    animadorLlenado[0].addListener(new AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(Animator animation) {
                            // Solo marca si llegó al 100% sin haber sido cancelado
                            if (!llamadaDisparada[0] && progreso.getProgress() >= PROGRESO_MAX) {
                                llamadaDisparada[0] = true;
                                restaurarBoton(v, progreso, txtHint);

                                Context context = v.getContext();
                                Intent intent = new Intent(Intent.ACTION_DIAL, Uri.parse("tel:911"));
                                context.startActivity(intent);
                            }
                        }
                    });

                    animadorLlenado[0].start();
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    if (!llamadaDisparada[0]) {
                        if (animadorLlenado[0] != null) {
                            animadorLlenado[0].cancel();
                        }
                        restaurarBoton(v, progreso, txtHint);
                    }
                    return true;
            }
            return false;
        });
    }

    private static void restaurarBoton(View cardBtn, CircularProgressIndicator progreso, TextView txtHint) {
        if (txtHint != null) txtHint.setText("Mantén");

        cardBtn.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(200)
                .setInterpolator(new OvershootInterpolator(1.5f))
                .start();

        ValueAnimator retroceso = ValueAnimator.ofInt(progreso.getProgress(), 0);
        retroceso.setDuration(180);
        retroceso.addUpdateListener(animation ->
                progreso.setProgress((int) animation.getAnimatedValue())
        );
        retroceso.start();
    }
}