package com.chris.prototipo_beta;

public class Emergencia {
    private final String titulo;
    private final String[] opcionesSubmenu;

    public Emergencia(String titulo, String[] opcionesSubmenu) {
        this.titulo = titulo;
        this.opcionesSubmenu = opcionesSubmenu;
    }

    public String getTitulo() {
        return titulo;
    }

    public String[] getOpcionesSubmenu() {
        return opcionesSubmenu;
    }

    public boolean tieneSubmenu() {
        return opcionesSubmenu != null && opcionesSubmenu.length == 4;
    }
}