package modelo;

public class Bloque {
    private final String simbolo;
    private EstadoBloque estado;

    public Bloque(String simbolo) {
        this.simbolo = simbolo;
        this.estado = EstadoBloque.OCULTO;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public EstadoBloque getEstado() {
        return estado;
    }

    public void setEstado(EstadoBloque estado) {
        this.estado = estado;
    }

    public boolean estaOculto() {
        return estado == EstadoBloque.OCULTO;
    }

    public boolean estaEmparejado() {
        return estado == EstadoBloque.EMPAREJADO;
    }

}