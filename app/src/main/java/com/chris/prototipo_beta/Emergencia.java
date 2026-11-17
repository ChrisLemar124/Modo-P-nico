package com.chris.prototipo_beta;

import java.text.Normalizer;

public class Emergencia {
    private final String titulo;
    private final int imagenResId;
    private final String[] opcionesSubmenu;
    private final int[] imagenesSubmenu;
    private final String[] palabrasClave;

    public Emergencia(String titulo, int imagenResId, String[] opcionesSubmenu, int[] imagenesSubmenu, String[] palabrasClave) {
        this.titulo = titulo;
        this.imagenResId = imagenResId;
        this.opcionesSubmenu = opcionesSubmenu;
        this.imagenesSubmenu = imagenesSubmenu;
        this.palabrasClave = palabrasClave;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getImagenResId() {
        return imagenResId;
    }

    public String[] getOpcionesSubmenu() {
        return opcionesSubmenu;
    }

    public int[] getImagenesSubmenu() {
        return imagenesSubmenu;
    }

    public boolean tieneSubmenu() {
        return opcionesSubmenu != null && opcionesSubmenu.length == 4;
    }

    public boolean coincideConBusqueda(String consulta) {
        String filtro = normalizar(consulta);
        if (filtro.isEmpty()) return true;

        if (normalizar(titulo).contains(filtro)) {
            return true;
        }

        if (palabrasClave != null) {
            for (String clave : palabrasClave) {
                String claveLimpia = normalizar(clave);
                if (claveLimpia.contains(filtro) || filtro.contains(claveLimpia)) {
                    return true;
                }
            }
        }
        return false;
    }

    private String normalizar(String texto) {
        String limpio = texto.toLowerCase().trim();
        String sinAcentos = Normalizer.normalize(limpio, Normalizer.Form.NFD);
        return sinAcentos.replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
    }
}