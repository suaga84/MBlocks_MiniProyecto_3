package modelo;

// Formato de nivel: (etiqueta, filas, columnas)
public enum Nivel {
    FACIL("Facil", 2, 4),
    INTERMEDIO("Intermedio", 4, 4),
    AVANZADO("Avanzado", 4, 6);

    private final String etiqueta;
    private final int filas;
    private final int columnas;
    
    Nivel(String etiqueta, int filas, int columnas){
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
    }

    // GETTERS
    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getTotalBloques() {
        return filas*columnas;
    }

    public int getTotalParejas() {
        return getTotalBloques()/2;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

}


