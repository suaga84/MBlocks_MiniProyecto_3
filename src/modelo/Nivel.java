package modelo;

// Formato de nivel: (etiqueta, filas, columnas, fondo)
public enum Nivel {
    FACIL("Facil", 2, 4, "valle"),
    INTERMEDIO("Intermedio", 4, 4, "desierto"),
    AVANZADO("Avanzado", 4, 6, "volcan");

    private final String etiqueta;
    private final int filas;
    private final int columnas;
    private final String fondo;

    Nivel(String etiqueta, int filas, int columnas, String fondo){
        this.etiqueta = etiqueta;
        this.filas = filas;
        this.columnas = columnas;
        this.fondo = fondo;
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

    // Nombre del archivo de fondo que esta asociado al nivel
    public String getFondo() {
        return fondo;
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


