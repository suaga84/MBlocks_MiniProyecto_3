package modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class EstadoPartida implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private final Nivel nivel;
    private final List<String> simbolos;
    private final boolean[] emparejados;
    private final int intentos;

    public EstadoPartida(Nivel nivel, List<String> simbolos, boolean[] emparejados, int intentos) {
        this.nivel = nivel;
        this.simbolos = (simbolos == null) ? null : new ArrayList<>(simbolos);
        this.emparejados = (emparejados == null) ? null : emparejados.clone();
        this.intentos = intentos;
    }
    //Getters
    public Nivel getNivel() {
        return nivel;
    }

    public List<String> getSimbolos() {
        return (simbolos == null) ? null : new ArrayList<>(simbolos);
    }

    public boolean[] getEmparejados() {
        return (emparejados == null) ? null : emparejados.clone();
    }

    public int getIntentos() {
        return intentos;
    }
}