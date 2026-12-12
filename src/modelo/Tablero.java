package modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Tablero {
    // private static final List<String> SIMBOLOS_DISPONIBLES = List.of("★", "◆", "●", "▲", "■", "♥", "♣", "♠", "☀", "☾", "✿", "♪");
    private static final List<String> SIMBOLOS_DISPONIBLES = List.of("arbol", "avion", "balon", "baloncesto", "carro", "cohete", "copo", "cubo", "estrella", "herramienta", "planta", "rayo");
    private final Nivel nivel;
    private final List<Bloque> bloques = new ArrayList<>();

    // TABLERO NUEVO mezcla, y crea los bloques
    public Tablero(Nivel nivel) {
        this.nivel = nivel;
        List<String> simbolos = generarSimbolos();
        mezclar(simbolos);
        crearBloques(simbolos);
    }

    // TABLERO RECUPERADO usa solo los simbolos creados, no mezcla
    public Tablero(Nivel nivel, List<String> simbolos) {
        this.nivel = nivel;
        crearBloques(simbolos);
    }   

    private List<String> generarSimbolos() {
        List<String> simbolos = new ArrayList<>();
        for(int i = 0; i < nivel.getTotalParejas(); i++) {
            String s = SIMBOLOS_DISPONIBLES.get(i);
            simbolos.add(s);
            simbolos.add(s);
        }
        return simbolos;
    }

    private void mezclar(List<String> simbolos) {
        Collections.shuffle(simbolos);
    }

    private void crearBloques(List<String> simbolos) {
        if(simbolos == null || simbolos.size() != nivel.getTotalBloques()){
            throw new IllegalArgumentException("La cantidad de simbolos no coincide con el nivel");
        }

        Map<String, Integer> conteo = new HashMap<>();
        for(String s : simbolos) {
            conteo.merge(s, 1, Integer::sum);
        }
        for(int veces : conteo.values()) {
            if(veces != 2) {
                throw new IllegalArgumentException("Cada simbolo debe aparecer exactamente dos veces");
            }
        }
        bloques.clear();
        for(String s : simbolos){
            bloques.add(new Bloque(s));
        }
    }

    // GETTERS
    public Nivel getNivel() {
        return nivel;
    }

    public int getTamano() {
        return bloques.size();
    }

    public Bloque getBloque(int posicion) {
        return bloques.get(posicion);
    }

    public List<String> getSimbolos() {
        List<String> simbolos = new ArrayList<>();
        for(Bloque b : bloques) {
            simbolos.add(b.getSimbolo());
        }
        return simbolos;
    }
}