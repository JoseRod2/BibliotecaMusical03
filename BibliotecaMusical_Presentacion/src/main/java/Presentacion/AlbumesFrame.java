package Presentacion;

import DTO.AlbumDTO;
import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.FiltroAlbumDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IAlbumNegocio;
import Negocio.Interfaces.IArtistaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IGeneroNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

public class AlbumesFrame extends JFrame {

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
    private static final int TAMANO_PORTADA = 100;
    private static final String TODOS = "Todos los generos";

    private final UsuarioDTO usuarioActual;
    private final IAlbumNegocio albumNegocio;
    private final IArtistaNegocio artistaNegocio;
    private final IGeneroNegocio generoNegocio;
    private final ICancionNegocio cancionNegocio;
    private final IUsuarioNegocio usuarioNegocio;

    private List<AlbumDTO> albumes = new ArrayList<>();
    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Map<String, String> nombresArtistas = new HashMap<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionSeleccionada;

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JTextField txtFiltro = new JTextField();
    private final JButton btnFiltrar = new JButton("Filtrar");
    private final JComboBox<String> cmbGenero = new JComboBox<>();
    private final JPanel panelAlbumes = new JPanel(new GridLayout(0, 4, 15, 15));

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private JButton btnFavorito;

    public AlbumesFrame(UsuarioDTO usuario) {
        this(usuario, null);
    }

    public AlbumesFrame(UsuarioDTO usuario, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.cancionSeleccionada = cancionSeleccionada;
        this.albumNegocio = FabricaNegocio.crearAlbumNegocio();
        this.artistaNegocio = FabricaNegocio.crearArtistaNegocio();
        this.generoNegocio = FabricaNegocio.crearGeneroNegocio();
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        cargarGeneros();
        initEventos();
        cargarFavoritos();
        cargarCanciones();
        cargarAlbumes();
        mostrarEnReproductor();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Albumes");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 700);
        setLocationRelativeTo(null);

        btnPerfil = crearBotonIcono(ICONO_PERFIL, "Perfil", TAMANO_PERFIL);
        btnAnterior = crearBotonIcono(ICONO_ANTERIOR, "Anterior", TAMANO_CONTROL);
        btnReproducir = crearBotonIcono(ICONO_REPRODUCIR, "Reproducir", TAMANO_REPRODUCIR);
        btnSiguiente = crearBotonIcono(ICONO_SIGUIENTE, "Siguiente", TAMANO_CONTROL);
        btnFavorito = crearBotonIcono(ICONO_FAVORITO_VACIO, "Favorito", TAMANO_FAVORITO);

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.add(btnPerfil, BorderLayout.WEST);
        barraBusqueda.add(txtBuscar, BorderLayout.CENTER);
        barraBusqueda.add(btnBuscar, BorderLayout.EAST);

        JPanel pestanas = new JPanel(new GridLayout(1, 3, 10, 0));
        pestanas.add(btnCanciones);
        pestanas.add(btnAlbumes);
        pestanas.add(btnArtistas);

        JPanel filtros = new JPanel(new BorderLayout(10, 0));
        JPanel filtroTexto = new JPanel(new BorderLayout(5, 0));
        filtroTexto.add(txtFiltro, BorderLayout.CENTER);
        filtroTexto.add(btnFiltrar, BorderLayout.EAST);
        filtros.add(filtroTexto, BorderLayout.CENTER);
        filtros.add(cmbGenero, BorderLayout.EAST);

        JPanel norte = new JPanel(new GridLayout(3, 1, 0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        norte.add(barraBusqueda);
        norte.add(pestanas);
        norte.add(filtros);

        panelAlbumes.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelAlbumes, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        lblPortadaCancion.setPreferredSize(new Dimension(50, 50));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.add(lblCancion);
        textos.add(lblArtista);

        JPanel reproductor = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        reproductor.add(lblPortadaCancion);
        reproductor.add(textos);
        reproductor.add(btnAnterior);
        reproductor.add(btnReproducir);
        reproductor.add(btnSiguiente);
        reproductor.add(btnFavorito);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(reproductor, BorderLayout.SOUTH);
    }

    private void initEventos() {
        btnCanciones.addActionListener(e -> {
            new CancionesFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnArtistas.addActionListener(e -> {
            new ArtistasFrame(usuarioActual, cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnPerfil.addActionListener(e -> {
            new MiPerfilFrame(usuarioActual, cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText(), cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnFiltrar.addActionListener(e -> cargarAlbumes());
        txtFiltro.addActionListener(e -> cargarAlbumes());
        cmbGenero.addActionListener(e -> cargarAlbumes());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
        btnFavorito.addActionListener(e -> alternarFavorito());
    }

    private void cargarGeneros() {
        cmbGenero.addItem(TODOS);
        try {
            for (String genero : generoNegocio.obtenerGenerosAlbumes()) {
                cmbGenero.addItem(genero);
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los generos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarFavoritos() {
        favoritosCanciones.clear();
        if (usuarioActual == null) {
            return;
        }
        try {
            UsuarioDTO actualizado = usuarioNegocio.buscarPorId(usuarioActual.getId());
            for (FavoritoDTO f : actualizado.getFavoritos()) {
                if ("CANCION".equals(f.getTipo())) {
                    favoritosCanciones.add(f.getIdReferencia());
                }
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los favoritos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarCanciones() {
        try {
            String idUsuario = usuarioActual == null ? null : usuarioActual.getId();
            canciones = cancionNegocio.obtenerTodas(idUsuario);
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar las canciones", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarAlbumes() {
        FiltroAlbumDTO filtro = new FiltroAlbumDTO();
        String texto = txtFiltro.getText().trim();
        if (texto.matches("\\d{4}-\\d{2}-\\d{2}")) {
            filtro.setFechaDesde(texto);
            filtro.setFechaHasta(texto);
        } else {
            filtro.setNombre(texto);
        }
        String genero = (String) cmbGenero.getSelectedItem();
        if (genero != null && !TODOS.equals(genero)) {
            filtro.setGeneroMusical(genero);
        }

        try {
            String idUsuario = usuarioActual == null ? null : usuarioActual.getId();
            albumes = albumNegocio.filtrar(filtro, idUsuario);

            panelAlbumes.removeAll();
            for (AlbumDTO album : albumes) {
                panelAlbumes.add(crearTarjeta(album));
            }
            panelAlbumes.revalidate();
            panelAlbumes.repaint();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los albumes", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JButton crearTarjeta(AlbumDTO album) {
        ImageIcon portada = CargadorImagenes.portadaAlbum(album.getNombre(), album.getImagenPortada(), TAMANO_PORTADA);
        JButton boton = crearBotonTarjeta(portada, album.getNombre(), obtenerNombreArtista(album.getIdArtista()));
        boton.addActionListener(e -> abrirAlbum(album));
        return boton;
    }

    private JButton crearBotonTarjeta(ImageIcon icono, String linea1, String linea2) {
        JLabel lblImagen = new JLabel(icono);
        lblImagen.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblLinea1 = new JLabel(linea1);
        lblLinea1.setAlignmentX(Component.CENTER_ALIGNMENT);
        JLabel lblLinea2 = new JLabel(linea2);
        lblLinea2.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton boton = new JButton();
        boton.setLayout(new BoxLayout(boton, BoxLayout.Y_AXIS));
        boton.add(lblImagen);
        boton.add(lblLinea1);
        boton.add(lblLinea2);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        return boton;
    }

    private void abrirAlbum(AlbumDTO album) {
        new AlbumDetalleFrame(usuarioActual, album).setVisible(true);
        dispose();
    }

    private int indiceCancionSeleccionada() {
        if (cancionSeleccionada == null) {
            return -1;
        }
        for (int i = 0; i < canciones.size(); i++) {
            if (canciones.get(i).getId().equals(cancionSeleccionada.getId())) {
                return i;
            }
        }
        return -1;
    }

    private void moverCancion(int desplazamiento) {
        if (canciones.isEmpty()) {
            return;
        }
        int indice = indiceCancionSeleccionada();
        if (indice < 0) {
            indice = desplazamiento > 0 ? 0 : canciones.size() - 1;
        } else {
            indice += desplazamiento;
        }
        if (indice < 0 || indice >= canciones.size()) {
            return;
        }
        cancionSeleccionada = canciones.get(indice);
        mostrarEnReproductor();
    }

    private void mostrarEnReproductor() {
        if (cancionSeleccionada == null) {
            lblPortadaCancion.setIcon(null);
            lblCancion.setText(" ");
            lblArtista.setText(" ");
        } else {
            lblPortadaCancion.setIcon(CargadorImagenes.portadaAlbum(cancionSeleccionada.getNombreAlbum(),
                    cancionSeleccionada.getImagenPortada(), 50));
            lblCancion.setText(cancionSeleccionada.getNombre());
            lblArtista.setText(cancionSeleccionada.getNombreArtista());
        }
        actualizarIconoFavorito();
    }

    private void alternarFavorito() {
        if (usuarioActual == null) {
            return;
        }
        if (cancionSeleccionada == null) {
            JOptionPane.showMessageDialog(this, "Selecciona una cancion para agregarla a favoritos.",
                    "Sin seleccion", JOptionPane.WARNING_MESSAGE);
            return;
        }
        try {
            String idCancion = cancionSeleccionada.getId();
            if (favoritosCanciones.contains(idCancion)) {
                usuarioNegocio.eliminarFavorito(usuarioActual.getId(), idCancion, "CANCION");
                favoritosCanciones.remove(idCancion);
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), idCancion, "CANCION");
                favoritosCanciones.add(idCancion);
            }
            actualizarIconoFavorito();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarIconoFavorito() {
        boolean esFavorito = cancionSeleccionada != null && favoritosCanciones.contains(cancionSeleccionada.getId());
        ImageIcon icono = cargarIcono(esFavorito ? ICONO_FAVORITO_LLENO : ICONO_FAVORITO_VACIO, TAMANO_FAVORITO);
        if (icono != null) {
            btnFavorito.setIcon(icono);
            btnFavorito.setText("");
        } else {
            btnFavorito.setIcon(null);
            btnFavorito.setText(esFavorito ? "Quitar favorito" : "Favorito");
        }
    }

    private String obtenerNombreArtista(String idArtista) {
        if (!nombresArtistas.containsKey(idArtista)) {
            try {
                nombresArtistas.put(idArtista, artistaNegocio.buscarPorId(idArtista).getNombre());
            } catch (NegocioException ex) {
                nombresArtistas.put(idArtista, "");
            }
        }
        return nombresArtistas.get(idArtista);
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
}
