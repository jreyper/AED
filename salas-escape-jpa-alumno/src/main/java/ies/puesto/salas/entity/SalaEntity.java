package ies.puesto.salas.entity;

public class SalaEntity {

    private Long id;

    private String nombre;

    private String tematica;

    private int precioCentimos;

    private int minJugadores;

    private int maxJugadores;

    private int duracionMinutos;

    protected SalaEntity() {
    }

    public SalaEntity(String nombre, String tematica, int precioCentimos,
            int minJugadores, int maxJugadores, int duracionMinutos) {
        this.nombre = nombre;
        this.tematica = tematica;
        this.precioCentimos = precioCentimos;
        this.minJugadores = minJugadores;
        this.maxJugadores = maxJugadores;
        this.duracionMinutos = duracionMinutos;
    }

    public void actualizarDatos(String nombre, String tematica, int precioCentimos,
            int minJugadores, int maxJugadores, int duracionMinutos) {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public Long getId() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public String getNombre() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public String getTematica() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int getPrecioCentimos() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int getMinJugadores() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int getMaxJugadores() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }

    public int getDuracionMinutos() {
        throw new UnsupportedOperationException("Pendiente de implementar");
    }
}
