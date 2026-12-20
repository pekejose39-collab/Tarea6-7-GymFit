package es.gymfit;

/**
 * Clase de arranque para el JAR ejecutable.
 * Un JAR "fat" con JavaFX no puede tener como Main-Class una clase que
 * extienda Application, así que esta clase intermedia llama a App.main().
 */
public class Launcher {
    public static void main(String[] args) {
        App.main(args);
    }
}
