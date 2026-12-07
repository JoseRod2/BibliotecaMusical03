package Presentacion;

import DTO.AlbumDTO;
import DTO.CancionDTO;
import DTO.FavoritoDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IArtistaNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.HashSet;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.DefaultListModel;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;

public class AlbumDetalleFrame extends JFrame {

    private static final String ICONO_PERFIL = "perfil.png";
    private static final String ICONO_ANTERIOR = "anterior.png";
    private static final String ICONO_REPRODUCIR = "reproducir.png";
    private static final String ICONO_SIGUIENTE = "siguiente.png";
    private static final String ICONO_FAVORITO_VACIO = "favorito_vacio.png";
    private static final String ICONO_FAVORITO_LLENO = "favorito_lleno.png";

    private static final int TAMANO_PERFIL = 40;
    private static final int TAMANO_CONTROL = 28;
    private static final int TAMANO_REPRODUCIR = 48;
    private static final int TAMANO_FAVORITO = 32;
    private static final int TAMANO_PORTADA = 200;

    private final UsuarioDTO usuarioActual;
    private final AlbumDTO album;
    private final IUsuarioNegocio usuarioNegocio;
    private final IArtistaNegocio artistaNegocio;

    private final Set<String> favoritosCanciones = new HashSet<>();
    private boolean albumFavorito = false;
    private CancionDTO cancionActual;
    private String nombreArtista = "";

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JButton btnFavoritoAlbum = new JButton();
    private final DefaultListModel<String> modeloCanciones = new DefaultListModel<>();
    private final JList<String> listaCanciones = new JList<>(modeloCanciones);

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private final JButton btnFavoritoCancion = new JButton();

    public AlbumDetalleFrame(UsuarioDTO usuario, AlbumDTO album) {
        this.usuarioActual = usuario;
        this.album = album;
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        this.artistaNegocio = FabricaNegocio.crearArtistaNegocio();
        cargarNombreArtista();
        initComponentes();
        initEventos();
        cargarFavoritos();
        actualizarIconoFavorito(btnFavoritoAlbum, albumFavorito);
        actualizarIconoFavorito(btnFavoritoCancion, false);
        cargarCanciones();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - " + album.getNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 750);
        setLocationRelativeTo(null);

        btnPerfil = crearBotonIcono(ICONO_PERFIL, "Perfil", TAMANO_PERFIL);
        btnAnterior = crearBotonIcono(ICONO_ANTERIOR, "Anterior", TAMANO_CONTROL);
        btnReproducir = crearBotonIcono(ICONO_REPRODUCIR, "Reproducir", TAMANO_REPRODUCIR);
        btnSiguiente = crearBotonIcono(ICONO_SIGUIENTE, "Siguiente", TAMANO_CONTROL);

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.add(btnPerfil, BorderLayout.WEST);
        barraBusqueda.add(txtBuscar, BorderLayout.CENTER);
        barraBusqueda.add(btnBuscar, BorderLayout.EAST);

        JPanel pestanas = new JPanel(new GridLayout(1, 3, 10, 0));
        pestanas.add(btnCanciones);
        pestanas.add(btnAlbumes);
        pestanas.add(btnArtistas);

        JPanel norte = new JPanel(new GridLayout(2, 1, 0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        norte.add(barraBusqueda);
        norte.add(pestanas);

        JLabel lblPortada = new JLabel("", SwingConstants.CENTER);
        lblPortada.setPreferredSize(new Dimension(TAMANO_PORTADA, TAMANO_PORTADA));
        ImageIcon portada = CargadorImagenes.portadaAlbum(album.getNombre(), album.getImagenPortada(), TAMANO_PORTADA);
        if (portada != null) {
            lblPortada.setIcon(portada);
        }

        btnFavoritoAlbum.setPreferredSize(new Dimension(100, 40));

        JPanel filaPortada = new JPanel(new BorderLayout());
        filaPortada.add(Box.createHorizontalStrut(100), BorderLayout.WEST);
        filaPortada.add(lblPortada, BorderLayout.CENTER);
        filaPortada.add(btnFavoritoAlbum, BorderLayout.EAST);

        JLabel lblNombre = new JLabel(album.getNombre(), SwingConstants.CENTER);
        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD, 18f));

        JPanel datos = new JPanel(new GridLayout(4, 1));
        datos.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        datos.add(lblNombre);
        datos.add(new JLabel(nombreArtista, SwingConstants.CENTER));
        datos.add(new JLabel(formatearFecha(album.getFechaLanzamiento()), SwingConstants.CENTER));
        datos.add(new JLabel(album.getGeneroMusical(), SwingConstants.CENTER));

        JPanel informacion = new JPanel(new BorderLayout());
        informacion.add(filaPortada, BorderLayout.NORTH);
        informacion.add(datos, BorderLayout.CENTER);

        JLabel lblTituloCanciones = new JLabel("Canciones");
        lblTituloCanciones.setFont(lblTituloCanciones.getFont().deriveFont(Font.BOLD, 14f));

        listaCanciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        listaCanciones.setFixedCellHeight(28);

        JPanel panelCanciones = new JPanel(new BorderLayout(0, 5));
        panelCanciones.setBorder(BorderFactory.createEmptyBorder(0, 40, 10, 40));
        panelCanciones.add(lblTituloCanciones, BorderLayout.NORTH);
        panelCanciones.add(new JScrollPane(listaCanciones), BorderLayout.CENTER);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(informacion, BorderLayout.NORTH);
        centro.add(panelCanciones, BorderLayout.CENTER);

        lblPortadaCancion.setPreferredSize(new Dimension(50, 50));
        ImageIcon miniatura = CargadorImagenes.portadaAlbum(album.getNombre(), album.getImagenPortada(), 50);
        if (miniatura != null) {
            lblPortadaCancion.setIcon(miniatura);
        }

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.add(lblCancion);
        textos.add(lblArtista);

        JPanel reproductor = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        reproductor.add(lblPortadaCancion);
        reproductor.add(textos);
        reproductor.add(btnAnterior);
        reproductor.add(btnReproducir);
        reproductor.add(btnSiguiente);
        reproductor.add(btnFavoritoCancion);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(reproductor, BorderLayout.SOUTH);
    }

    private void initEventos() {

        btnCanciones.addActionListener(e -> {
            new CancionesFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnAlbumes.addActionListener(e -> {
            new AlbumesFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnArtistas.addActionListener(e -> {
            new ArtistasFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText()).setVisible(true);
            dispose();
        });
        btnFavoritoAlbum.addActionListener(e -> alternarFavoritoAlbum());
        btnFavoritoCancion.addActionListener(e -> alternarFavoritoCancion());
        btnAnterior.addActionListener(e -> moverSeleccion(-1));
        btnSiguiente.addActionListener(e -> moverSeleccion(1));
        listaCanciones.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                seleccionarCancion(listaCanciones.getSelectedIndex());
            }
        });
    }

    private void cargarNombreArtista() {
        try {
            nombreArtista = artistaNegocio.buscarPorId(album.getIdArtista()).getNombre();
        } catch (NegocioException ex) {
            nombreArtista = "";
        }
    }

    private void cargarFavoritos() {
        if (usuarioActual == null) {
            return;
        }
        try {
            UsuarioDTO actualizado = usuarioNegocio.buscarPorId(usuarioActual.getId());
            for (FavoritoDTO f : actualizado.getFavoritos()) {
                if ("CANCION".equals(f.getTipo())) {
                    favoritosCanciones.add(f.getIdReferencia());
                }
                if ("ALBUM".equals(f.getTipo()) && album.getId().equals(f.getIdReferencia())) {
                    albumFavorito = true;
                }
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los favoritos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarCanciones() {
        modeloCanciones.clear();
        for (int i = 0; i < album.getCanciones().size(); i++) {
            modeloCanciones.addElement((i + 1) + ". " + album.getCanciones().get(i).getNombre());
        }
        if (!modeloCanciones.isEmpty()) {
            listaCanciones.setSelectedIndex(0);
        }
    }

    private void seleccionarCancion(int indice) {
        if (indice < 0 || indice >= album.getCanciones().size()) {
            return;
        }
        cancionActual = album.getCanciones().get(indice);
        lblCancion.setText(cancionActual.getNombre());
        lblArtista.setText(nombreArtista);
        actualizarIconoFavorito(btnFavoritoCancion, favoritosCanciones.contains(cancionActual.getId()));
    }

    private void moverSeleccion(int desplazamiento) {
        int indice = listaCanciones.getSelectedIndex() + desplazamiento;
        if (indice >= 0 && indice < modeloCanciones.size()) {
            listaCanciones.setSelectedIndex(indice);
        }
    }

    private void alternarFavoritoAlbum() {
        if (usuarioActual == null) {
            return;
        }
        try {
            if (albumFavorito) {
                usuarioNegocio.eliminarFavorito(usuarioActual.getId(), album.getId(), "ALBUM");
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), album.getId(), "ALBUM");
            }
            albumFavorito = !albumFavorito;
            actualizarIconoFavorito(btnFavoritoAlbum, albumFavorito);
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alternarFavoritoCancion() {
        if (usuarioActual == null) {
            return;
        }
        if (cancionActual == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una cancion para agregarla a favoritos.",
                    "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String idCancion = cancionActual.getId();
            if (favoritosCanciones.contains(idCancion)) {
                usuarioNegocio.eliminarFavorito(usuarioActual.getId(), idCancion, "CANCION");
                favoritosCanciones.remove(idCancion);
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), idCancion, "CANCION");
                favoritosCanciones.add(idCancion);
            }
            actualizarIconoFavorito(btnFavoritoCancion, favoritosCanciones.contains(idCancion));
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarIconoFavorito(JButton boton, boolean esFavorito) {
        ImageIcon icono = cargarIcono(esFavorito ? ICONO_FAVORITO_LLENO : ICONO_FAVORITO_VACIO, TAMANO_FAVORITO);
        if (icono != null) {
            boton.setIcon(icono);
            boton.setText("");
        } else {
            boton.setIcon(null);
            boton.setText(esFavorito ? "Quitar favorito" : "Favorito");
        }
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
    }

    private JButton crearBotonIcono(String archivo, String textoAlterno, int tamano) {
        JButton boton = new JButton();
        ImageIcon icono = cargarIcono(archivo, tamano);
        if (icono != null) {
            boton.setIcon(icono);
        } else {
            boton.setText(textoAlterno);
        }
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        return boton;
    }

    private ImageIcon cargarIcono(String archivo, int tamano) {
        URL url = getClass().getResource("/Iconos/" + archivo);
        if (url != null) {
            Image imagen = new ImageIcon(url).getImage().getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH);
            return new ImageIcon(imagen);
        }

        File archivoLocal = new File("src/main/java/Iconos/" + archivo);
        if (archivoLocal.exists()) {
            Image imagen = new ImageIcon(archivoLocal.getAbsolutePath())
                    .getImage()
                    .getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH);
            return new ImageIcon(imagen);
        }

        return null;
    }

    private String formatearFecha(String fecha) {
        if (fecha == null || fecha.length() != 10) {
            return fecha;
        }
        return fecha.substring(8, 10) + "/" + fecha.substring(5, 7) + "/" + fecha.substring(0, 4);
    }
}
