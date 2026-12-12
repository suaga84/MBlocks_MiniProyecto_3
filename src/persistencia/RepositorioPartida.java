package persistencia;

import modelo.EstadoPartida;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class RepositorioPartida {

    private final Path archivo;

    public RepositorioPartida(Path archivo) {
        this.archivo = archivo;
    }

    public boolean existe() {
        return Files.exists(archivo);
    }

    //Primero escribe en un archivo temporal y si todo sale bien reemplaza el anterior
    public void guardar(EstadoPartida estado) throws PartidaException {
        Path temporal = archivo.resolveSibling(archivo.getFileName() + ".tmp");
        try (ObjectOutputStream salida = new ObjectOutputStream(Files.newOutputStream(temporal))) {
            salida.writeObject(estado);
        } catch (IOException e) {
            throw new PartidaException("No se pudo guardar la partida.", e);
        }
        try {
            Files.move(temporal, archivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new PartidaException("No se pudo reemplazar la partida guardada.", e);
        }
    }

    public EstadoPartida cargar() throws PartidaException {
        if (!existe()) {
            throw new PartidaException("No hay una partida guardada");
        }
        try (ObjectInputStream entrada = new ObjectInputStream(Files.newInputStream(archivo))) {
            Object objeto = entrada.readObject();
            if (objeto instanceof EstadoPartida estado) {
                return estado;
            }
            throw new PartidaException("El archivo no contiene una partida valida.");
        } catch (IOException | ClassNotFoundException e) {
            throw new PartidaException("No se pudo leer la partida, el archivo esta danado o no es valido.", e);
        }
    }
}