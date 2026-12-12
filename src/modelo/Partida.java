package modelo;

import java.util.HashMap;
import java.util.Map;
import persistencia.PartidaException;

public class Partida {
    private static final int SIN_SELECCION = -1;
    private final Tablero tablero;
    private int intentos;
    private int parejasEncontradas;
    private int primeraSeleccion = SIN_SELECCION;
    private int segundaSeleccion = SIN_SELECCION;
    private boolean bloqueado;

    // Partida Nueva
    public Partida(Nivel nivel) {
        this.tablero = new Tablero(nivel);
    }

    // Partida recuperada desde una guardada
    public Partida(EstadoPartida estado) throws PartidaException {
        validar(estado);
        Tablero t;
        try{
            t = new Tablero(estado.getNivel(), estado.getSimbolos());
        } catch (IllegalArgumentException e) {
            throw new PartidaException("El tablero guardado no es valido.", e);
        }
        this.tablero = t;

        boolean emparejados[] = estado.getEmparejados();
        int bloquesEmparejados = 0;
        for(int i = 0; i < emparejados.length; i++) {
            if (emparejados[i]) {
                tablero.getBloque(i).setEstado(EstadoBloque.EMPAREJADO);
                bloquesEmparejados++;
            }
        }
        this.parejasEncontradas = bloquesEmparejados/2;
        this.intentos = estado.getIntentos();
    }

    public ResultadoJugada voltearBloque(int posicion) {
        if(bloqueado || estaTerminada() || posicion < 0 || posicion >= tablero.getTamano()) {
            return ResultadoJugada.IGNORADA;
        }
        Bloque bloque = tablero.getBloque(posicion);
        // si no esta oculto es porque es el mismo bloque repetido o uno ya emparejado
        if (!bloque.estaOculto()) {
            return ResultadoJugada.IGNORADA;
        }
        bloque.setEstado(EstadoBloque.VOLTEADO);

        //primer bloque del intento
        if (primeraSeleccion == SIN_SELECCION) {
            primeraSeleccion = posicion;
            return ResultadoJugada.PRIMER_BLOQUE;
        }

        //segundo bloque, cuenta un intento
        intentos++;
        Bloque primero = tablero.getBloque(primeraSeleccion);
        if(primero.getSimbolo().equals(bloque.getSimbolo())) {
            primero.setEstado(EstadoBloque.EMPAREJADO);
            bloque.setEstado(EstadoBloque.EMPAREJADO);
            parejasEncontradas++;
            primeraSeleccion = SIN_SELECCION;
            return estaTerminada() ? ResultadoJugada.PARTIDA_TERMINADA : ResultadoJugada.PAREJA_ENCONTRADA;
        }
        segundaSeleccion = posicion;
        bloqueado = true;
        return ResultadoJugada.NO_COINCIDE;
    }
    // El controlador lo llama cuando termina la pausa de 1 segundo
    public void ocultarNoCoincidentes() {
        if(!bloqueado) {
            return;
        }
        tablero.getBloque(primeraSeleccion).setEstado(EstadoBloque.OCULTO);
        tablero.getBloque(segundaSeleccion).setEstado(EstadoBloque.OCULTO);
        primeraSeleccion = SIN_SELECCION;
        segundaSeleccion = SIN_SELECCION;
        bloqueado = false;
    }

    public boolean estaTerminada() {
        return parejasEncontradas == getTotalParejas();
    }

    public boolean puedeGuardar() {
        return !estaTerminada() && !bloqueado && primeraSeleccion == SIN_SELECCION;
    } 

    public EstadoPartida generarEstado() {
        boolean[] emparejados = new boolean[tablero.getTamano()];
        for(int i = 0; i < emparejados.length; i++) {
            emparejados[i] = tablero.getBloque(i).estaEmparejado();
        }
        return new EstadoPartida(getNivel(), tablero.getSimbolos(), emparejados, intentos);
    }

    private void validar(EstadoPartida estado) throws PartidaException {
        if(estado == null || estado.getNivel() == null || estado.getSimbolos() == null || estado.getEmparejados() == null) {
            throw new PartidaException("El estado de la partida esta incompleto.");
        }
        int total = estado.getNivel().getTotalBloques();
        if(estado.getSimbolos().size() != total || estado.getEmparejados().length != total) {
            throw new PartidaException("El tamano del tablero guardado no coincide con el nivel");
        }
        if(estado.getIntentos() < 0) {
            throw new PartidaException("El numero de intentos guardado no es valido");
        }

        Map<String, Integer> porSimbolo = new HashMap<>();
        int totalEmparejados = 0;
        for(int i = 0; i < total; i++) {
            if (estado.getEmparejados()[i]) {
                porSimbolo.merge(estado.getSimbolos().get(i), 1, Integer::sum);
                totalEmparejados++;
            }
        }
        for(int veces : porSimbolo.values()) {
            if (veces != 2) {
                throw new PartidaException("Las parejas guardadas son inconsistentes");
            }
        }
        if(totalEmparejados == total) {
            throw new PartidaException("La partida guardada ya estaba terminada");
        }
    }
    //Getters
    public Tablero getTablero() {
        return tablero;
    }

    public Nivel getNivel() {
        return tablero.getNivel();
    }

    public int getIntentos() {
        return intentos;
    }

    public int getTotalParejas() {
        return getNivel().getTotalParejas();
    }

    public int getParejasEncontradas() {
        return parejasEncontradas;
    }
}