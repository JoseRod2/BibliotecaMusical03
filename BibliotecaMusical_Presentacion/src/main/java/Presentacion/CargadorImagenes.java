package Presentacion;

import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;
import java.text.Normalizer;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import javax.swing.ImageIcon;

public class CargadorImagenes {

    private static final String CARPETA_ICONOS = "Iconos/";
    private static final String CARPETA_ALBUM = "Iconos/Album/";
    private static final String CARPETA_ARTISTA = "Iconos/Artista/";
    private static final String[] EXTENSIONES = {".png", ".jpg", ".jpeg"};
    private static final String[] RAICES_LOCALES = {"", "src/main/java/", "src/main/resources/"};
    private static final String CARPETA_BANDA = "Iconos/Banda/";

    private static final Map<String, ImageIcon> CACHE = new HashMap<>();

    private CargadorImagenes() {
    }

    public static ImageIcon icono(String archivo, int tamano) {
        String clave = "icono|" + archivo + "|" + tamano;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }
        ImageIcon icono = cargarRecurso(CARPETA_ICONOS + archivo, tamano);
        CACHE.put(clave, icono);
        return icono;
    }

    public static ImageIcon portadaAlbum(String nombreAlbum, String rutaBD, int tamano) {
        return imagenPorNombre(CARPETA_ALBUM, nombreAlbum, rutaBD, tamano);
    }

    public static ImageIcon imagenArtista(String nombreArtista, String rutaBD, int tamano) {
        return imagenPorNombre(CARPETA_ARTISTA, nombreArtista, rutaBD, tamano);
    }

    public static ImageIcon imagenBanda(String nombreBanda, String rutaBD, int tamano) {
        return imagenPorNombre(CARPETA_BANDA, nombreBanda, rutaBD, tamano);
    }

    public static ImageIcon imagenPerfil(String rutaBD, int tamano) {
        String clave = "perfil|" + rutaBD + "|" + tamano;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }
        ImageIcon imagen = null;
        if (rutaBD != null && !rutaBD.isBlank()) {
            imagen = cargarRecurso(rutaBD.trim(), tamano);
        }
        if (imagen == null) {
            imagen = marcador(tamano);
        }
        CACHE.put(clave, imagen);
        return imagen;
    }

    private static ImageIcon imagenPorNombre(String carpeta, String nombre, String rutaBD, int tamano) {
        String base = normalizar(nombre);
        String clave = carpeta + "|" + base + "|" + rutaBD + "|" + tamano;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }

        ImageIcon imagen = null;
        if (!base.isEmpty()) {
            for (String extension : EXTENSIONES) {
                imagen = cargarRecurso(carpeta + base + extension, tamano);
                if (imagen != null) {
                    break;
                }
            }
        }
        if (imagen == null && rutaBD != null && !rutaBD.isBlank()) {
            imagen = cargarRecurso(rutaBD.trim(), tamano);
        }
        if (imagen == null) {
            imagen = marcador(tamano);
        }

        CACHE.put(clave, imagen);
        return imagen;
    }

    private static ImageIcon cargarRecurso(String ruta, int tamano) {
        String rutaLimpia = ruta.replace('\\', '/');
        String recurso = rutaLimpia.startsWith("/") ? rutaLimpia : "/" + rutaLimpia;

        URL url = CargadorImagenes.class.getResource(recurso);
        if (url != null) {
            return escalar(new ImageIcon(url), tamano);
        }

        for (String raiz : RAICES_LOCALES) {
            File archivo = new File(raiz + rutaLimpia);
            if (archivo.isFile()) {
                return escalar(new ImageIcon(archivo.getAbsolutePath()), tamano);
            }
        }
        return null;
    }

    private static ImageIcon escalar(ImageIcon original, int tamano) {
        if (original.getIconWidth() <= 0 || original.getIconHeight() <= 0) {
            return null;
        }
        Image imagen = original.getImage().getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }

    private static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto, Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        String minusculas = sinTildes.toLowerCase(Locale.ROOT);
        return minusculas.replaceAll("[^a-z0-9]+", "_").replaceAll("^_+|_+$", "");
    }

    private static ImageIcon marcador(int tamano) {
        String clave = "marcador|" + tamano;
        if (CACHE.containsKey(clave)) {
            return CACHE.get(clave);
        }

        BufferedImage imagen = new BufferedImage(tamano, tamano, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = imagen.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setColor(new Color(70, 70, 70));
        g.fillRoundRect(0, 0, tamano, tamano, tamano / 6, tamano / 6);
        g.setColor(new Color(200, 200, 200));
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, tamano / 2));
        FontMetrics medidas = g.getFontMetrics();
        String nota = "♪";
        int x = (tamano - medidas.stringWidth(nota)) / 2;
        int y = (tamano - medidas.getHeight()) / 2 + medidas.getAscent();
        g.drawString(nota, x, y);
        g.dispose();

        ImageIcon icono = new ImageIcon(imagen);
        CACHE.put(clave, icono);
        return icono;
    }

}
