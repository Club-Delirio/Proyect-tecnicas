package academia;

import java.net.URL;
import javafx.application.Platform;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;

/**
 * Efectos de sonido del sistema (practica de audio): exito, error y clic.
 * Se reproducen con MediaPlayer de JavaFX; si JavaFX no esta disponible se
 * usa Clip de Java (javax.sound). Los archivos .wav estan en el paquete
 * academia y se cargan con getResource, asi funcionan en cualquier equipo.
 *
 * @author Cachi Tantalean, Anderson Alexis
 * @author Chuquimango Verastegui, Jhocep Jhanpier
 * @author Rodrigo Ortiz, Sumil Arturo
 * @author Rojas Valdivia, Jhann Frank
 */
public class Sonido {
    private static boolean javafx = false;
    // Se guarda el reproductor para que el recolector de basura no lo corte a la mitad
    private static MediaPlayer reproductor;

    // Arranca JavaFX una sola vez (lo usan los sonidos y los graficos de Reportes)
    public static void iniciarJavaFX() {
        try {
            Platform.startup(() -> {
            });
            Platform.setImplicitExit(false);
            javafx = true;
        } catch (IllegalStateException e) {
            javafx = true; // ya estaba iniciado
        } catch (Throwable e) {
            System.out.println("Aviso: JavaFX no está disponible (" + e.getMessage() + "); los gráficos no se mostrarán");
        }
    }

    public static boolean hayJavaFX() {
        return javafx;
    }

    public static void reproducir(String nombre) {
        URL archivo = Sonido.class.getResource("/academia/" + nombre + ".wav");
        if (archivo == null) {
            System.out.println("Aviso: no se encontró el sonido " + nombre);
            return;
        }
        try {
            if (javafx) {
                Platform.runLater(() -> {
                    try {
                        reproductor = new MediaPlayer(new Media(archivo.toExternalForm()));
                        reproductor.play();
                    } catch (Exception e) {
                        reproducirConClip(archivo);
                    }
                });
            } else {
                reproducirConClip(archivo);
            }
        } catch (Throwable e) {
            reproducirConClip(archivo);
        }
    }

    private static void reproducirConClip(URL archivo) {
        try {
            Clip clip = AudioSystem.getClip();
            clip.open(AudioSystem.getAudioInputStream(archivo));
            clip.start();
        } catch (Exception e) {
            // Equipo sin salida de audio: el programa sigue sin sonido
            System.out.println("Aviso: no se pudo reproducir el sonido (" + e.getMessage() + ")");
        }
    }
}
