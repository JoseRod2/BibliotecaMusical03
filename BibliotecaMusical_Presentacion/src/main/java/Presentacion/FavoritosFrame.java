package Presentacion;

import DTO.AlbumDTO;
import DTO.ArtistaDTO;
import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.FavoritoDetalleDTO;
import DTO.FiltroFavoritoDTO;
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
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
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

public class FavoritosFrame extends JFrame {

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
    private static final int TAMANO_TARJETA = 100;
    private static final int TAMANO_CANCION = 40;
    private static final int VISIBLES = 4;
    private static final String TODOS_GENEROS = "Todos los generos";
    private static final String[] TIPOS = {"Todos los tipos", "Artista", "Album", "Cancion"};
    private static final String[] VALORES_TIPO = {null, "ARTISTA", "ALBUM", "CANCION"};

    private final UsuarioDTO usuarioActual;
    private final IUsuarioNegocio usuarioNegocio;
    private final IArtistaNegocio artistaNegocio;
    private final IAlbumNegocio albumNegocio;
    private final ICancionNegocio cancionNegocio;
    private final IGeneroNegocio generoNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionSeleccionada;

    private List<FavoritoDetalleDTO> favArtistas = new ArrayList<>();
    private List<FavoritoDetalleDTO> favAlbumes = new ArrayList<>();
    private List<FavoritoDetalleDTO> favCanciones = new ArrayList<>();
    private int indiceArtistas = 0;
    private int indiceAlbumes = 0;
    private boolean masRecientes = true;

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JButton btnOrden = new JButton();
    private final JComboBox<String> cmbGenero = new JComboBox<>();
    private final JComboBox<String> cmbTipo = new JComboBox<>(TIPOS);

    private final JLabel lblTituloArtistas = crearTitulo("Artistas/Bandas");
    private final JLabel lblTituloAlbumes = crearTitulo("Albumes");
    private final JLabel lblTituloCanciones = crearTitulo("Canciones");
    private final JPanel filaArtistas = new JPanel(new GridLayout(1, VISIBLES, 15, 0));
    private final JPanel filaAlbumes = new JPanel(new GridLayout(1, VISIBLES, 15, 0));
    private final JPanel panelArtistas = new JPanel(new BorderLayout(10, 0));
    private final JPanel panelAlbumes = new JPanel(new BorderLayout(10, 0));
    private final JPanel panelCanciones = new JPanel();
    private final JButton btnSiguienteArtistas = new JButton("→");
    private final JButton btnSiguienteAlbumes = new JButton("→");

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private final JButton btnFavoritoCancion = new JButton();

    public FavoritosFrame(UsuarioDTO usuario) {
        this(usuario, null);
    }

    public FavoritosFrame(UsuarioDTO usuario, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.cancionSeleccionada = cancionSeleccionada;
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        this.artistaNegocio = FabricaNegocio.crearArtistaNegocio();
        this.albumNegocio = FabricaNegocio.crearAlbumNegocio();
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.generoNegocio = FabricaNegocio.crearGeneroNegocio();
        initComponentes();
        cargarGeneros();
        initEventos();
        cargarCanciones();
        recargar();
        mostrarEnReproductor();
    }

    private JLabel crearTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 14f));
        return lbl;
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Favoritos");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(750, 750);
        setLocationRelativeTo(null);

        btnPerfil = crearBotonIcono(ICONO_PERFIL, "Perfil", TAMANO_PERFIL);
        btnAnterior = crearBotonIcono(ICONO_ANTERIOR, "Anterior", TAMANO_CONTROL);
        btnReproducir = crearBotonIcono(ICONO_REPRODUCIR, "Reproducir", TAMANO_REPRODUCIR);
        btnSiguiente = crearBotonIcono(ICONO_SIGUIENTE, "Siguiente", TAMANO_CONTROL);

        btnOrden.setHorizontalAlignment(SwingConstants.LEFT);
        btnOrden.setBorderPainted(false);
        btnOrden.setContentAreaFilled(false);
        btnOrden.setFocusPainted(false);
        actualizarTextoOrden();
        btnSiguienteArtistas.setFocusPainted(false);
        btnSiguienteAlbumes.setFocusPainted(false);

        JPanel barraBusqueda = new JPanel(new BorderLayout(10, 0));
        barraBusqueda.add(btnPerfil, BorderLayout.WEST);
        barraBusqueda.add(txtBuscar, BorderLayout.CENTER);
        barraBusqueda.add(btnBuscar, BorderLayout.EAST);

        JPanel pestanas = new JPanel(new GridLayout(1, 3, 10, 0));
        pestanas.add(btnCanciones);
        pestanas.add(btnAlbumes);
        pestanas.add(btnArtistas);

        JPanel superior = new JPanel(new GridLayout(2, 1, 0, 10));
        superior.add(barraBusqueda);
        superior.add(pestanas);

        JPanel combos = new JPanel(new GridLayout(2, 1, 0, 5));
        combos.add(cmbGenero);
        combos.add(cmbTipo);

        JPanel filtros = new JPanel(new BorderLayout(10, 0));
        filtros.add(btnOrden, BorderLayout.CENTER);
        filtros.add(combos, BorderLayout.EAST);

        JPanel norte = new JPanel(new BorderLayout(0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        norte.add(superior, BorderLayout.NORTH);
        norte.add(filtros, BorderLayout.CENTER);

        panelArtistas.add(filaArtistas, BorderLayout.CENTER);
        panelArtistas.add(btnSiguienteArtistas, BorderLayout.EAST);
        panelAlbumes.add(filaAlbumes, BorderLayout.CENTER);
        panelAlbumes.add(btnSiguienteAlbumes, BorderLayout.EAST);
        panelCanciones.setLayout(new BoxLayout(panelCanciones, BoxLayout.Y_AXIS));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        contenido.add(envolverTitulo(lblTituloArtistas));
        contenido.add(panelArtistas);
        contenido.add(envolverTitulo(lblTituloAlbumes));
        contenido.add(panelAlbumes);
        contenido.add(envolverTitulo(lblTituloCanciones));
        contenido.add(panelCanciones);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(contenido, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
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
        reproductor.add(btnFavoritoCancion);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(reproductor, BorderLayout.SOUTH);
    }

    private JPanel envolverTitulo(JLabel lbl) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        panel.add(lbl, BorderLayout.WEST);
        return panel;
    }

    private void initEventos() {
        btnCanciones.addActionListener(e -> {
            new CancionesFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnAlbumes.addActionListener(e -> {
            new AlbumesFrame(usuarioActual, cancionSeleccionada).setVisible(true);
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
        btnOrden.addActionListener(e -> {
            masRecientes = !masRecientes;
            actualizarTextoOrden();
            recargar();
        });
        cmbGenero.addActionListener(e -> recargar());
        cmbTipo.addActionListener(e -> recargar());
        btnSiguienteArtistas.addActionListener(e -> {
            indiceArtistas = siguienteIndice(favArtistas.size(), indiceArtistas);
            mostrarArtistas();
        });
        btnSiguienteAlbumes.addActionListener(e -> {
            indiceAlbumes = siguienteIndice(favAlbumes.size(), indiceAlbumes);
            mostrarAlbumes();
        });
        btnFavoritoCancion.addActionListener(e -> alternarFavoritoCancion());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
    }

    private void actualizarTextoOrden() {
        btnOrden.setText("Ordenar por fecha de agregacion: " + (masRecientes ? "mas recientes" : "mas antiguos"));
    }

    private int siguienteIndice(int total, int actual) {
        int siguiente = actual + 1;
        if (siguiente + VISIBLES > total) {
            return 0;
        }
        return siguiente;
    }

    private void cargarGeneros() {
        cmbGenero.addItem(TODOS_GENEROS);
        try {
            Set<String> generos = new TreeSet<>();
            generos.addAll(generoNegocio.obtenerGenerosArtistas());
            generos.addAll(generoNegocio.obtenerGenerosAlbumes());
            for (String genero : generos) {
                cmbGenero.addItem(genero);
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los generos", JOptionPane.ERROR_MESSAGE);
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

    private void recargar() {
        favArtistas = new ArrayList<>();
        favAlbumes = new ArrayList<>();
        favCanciones = new ArrayList<>();
        favoritosCanciones.clear();
        indiceArtistas = 0;
        indiceAlbumes = 0;

        if (usuarioActual != null) {
            try {
                UsuarioDTO actualizado = usuarioNegocio.buscarPorId(usuarioActual.getId());
                for (FavoritoDTO f : actualizado.getFavoritos()) {
                    if ("CANCION".equals(f.getTipo())) {
                        favoritosCanciones.add(f.getIdReferencia());
                    }
                }

                FiltroFavoritoDTO filtro = new FiltroFavoritoDTO();
                String genero = (String) cmbGenero.getSelectedItem();
                if (genero != null && !TODOS_GENEROS.equals(genero)) {
                    filtro.setGeneroMusical(genero);
                }
                filtro.setTipo(VALORES_TIPO[cmbTipo.getSelectedIndex()]);

                List<FavoritoDetalleDTO> lista = usuarioNegocio.consultarFavoritos(usuarioActual.getId(), filtro);
                if (!masRecientes) {
                    Collections.reverse(lista);
                }
                for (FavoritoDetalleDTO f : lista) {
                    if ("ARTISTA".equals(f.getTipo())) {
                        favArtistas.add(f);
                    } else if ("ALBUM".equals(f.getTipo())) {
                        favAlbumes.add(f);
                    } else {
                        favCanciones.add(f);
                    }
                }
            } catch (NegocioException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(),
                        "No se pudieron cargar los favoritos", JOptionPane.ERROR_MESSAGE);
            }
        }

        mostrarArtistas();
        mostrarAlbumes();
        mostrarCanciones();
        mostrarEnReproductor();
    }

    private void mostrarArtistas() {
        mostrarFila(filaArtistas, favArtistas, indiceArtistas);
        btnSiguienteArtistas.setVisible(favArtistas.size() > VISIBLES);
        boolean hay = !favArtistas.isEmpty();
        lblTituloArtistas.setVisible(hay);
        panelArtistas.setVisible(hay);
    }

    private void mostrarAlbumes() {
        mostrarFila(filaAlbumes, favAlbumes, indiceAlbumes);
        btnSiguienteAlbumes.setVisible(favAlbumes.size() > VISIBLES);
        boolean hay = !favAlbumes.isEmpty();
        lblTituloAlbumes.setVisible(hay);
        panelAlbumes.setVisible(hay);
    }

    private void mostrarFila(JPanel fila, List<FavoritoDetalleDTO> lista, int indice) {
        fila.removeAll();
        for (int i = 0; i < VISIBLES; i++) {
            int posicion = indice + i;
            if (posicion < lista.size()) {
                fila.add(crearTarjeta(lista.get(posicion)));
            } else {
                fila.add(new JLabel());
            }
        }
        fila.revalidate();
        fila.repaint();
    }

    private JButton crearTarjeta(FavoritoDetalleDTO favorito) {
        String detalle = favorito.getDetalle() == null ? "" : favorito.getDetalle();
        JButton boton = crearBotonTarjeta(imagenFavorito(favorito, TAMANO_TARJETA),
                favorito.getNombre(), textoDetalle(favorito, detalle));
        boton.addActionListener(e -> abrirFavorito(favorito));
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

    private JButton crearBotonFila(ImageIcon icono, String linea1, String linea2) {
        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.setOpaque(false);
        textos.add(new JLabel(linea1));
        textos.add(new JLabel(linea2));

        JButton boton = new JButton();
        boton.setLayout(new BorderLayout(15, 0));
        boton.add(new JLabel(icono), BorderLayout.WEST);
        boton.add(textos, BorderLayout.CENTER);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 56));
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        return boton;
    }

    private String textoDetalle(FavoritoDetalleDTO favorito, String detalle) {
        if ("ARTISTA".equals(favorito.getTipo())) {
            return "BANDA".equals(detalle) ? "Banda" : "Solista";
        }
        return detalle;
    }

    private ImageIcon imagenFavorito(FavoritoDetalleDTO favorito, int tamano) {
        if ("ARTISTA".equals(favorito.getTipo())) {
            if ("BANDA".equals(favorito.getDetalle())) {
                return CargadorImagenes.imagenBanda(favorito.getNombre(), favorito.getImagen(), tamano);
            }
            return CargadorImagenes.imagenArtista(favorito.getNombre(), favorito.getImagen(), tamano);
        }
        if ("ALBUM".equals(favorito.getTipo())) {
            return CargadorImagenes.portadaAlbum(favorito.getNombre(), favorito.getImagen(), tamano);
        }
        return CargadorImagenes.portadaAlbum(favorito.getDetalle(), favorito.getImagen(), tamano);
    }

    private void mostrarCanciones() {
        panelCanciones.removeAll();
        for (FavoritoDetalleDTO f : favCanciones) {
            panelCanciones.add(crearFilaCancion(f));
        }
        lblTituloCanciones.setVisible(!favCanciones.isEmpty());
        panelCanciones.setVisible(!favCanciones.isEmpty());
        panelCanciones.revalidate();
        panelCanciones.repaint();
    }

    private JButton crearFilaCancion(FavoritoDetalleDTO favorito) {
        String detalle = favorito.getDetalle() == null ? "" : favorito.getDetalle();
        JButton boton = crearBotonFila(imagenFavorito(favorito, TAMANO_CANCION), favorito.getNombre(), detalle);
        boton.addActionListener(e -> seleccionarCancion(favorito.getIdReferencia()));
        return boton;
    }

    private void seleccionarCancion(String idCancion) {
        for (CancionDetalleDTO c : canciones) {
            if (c.getId().equals(idCancion)) {
                cancionSeleccionada = c;
                mostrarEnReproductor();
                return;
            }
        }
    }

    private void abrirFavorito(FavoritoDetalleDTO favorito) {
        try {
            if ("ARTISTA".equals(favorito.getTipo())) {
                ArtistaDTO artista = artistaNegocio.buscarPorId(favorito.getIdReferencia());
                if ("BANDA".equals(artista.getTipo())) {
                    new BandaDetalleFrame(usuarioActual, artista, cancionSeleccionada).setVisible(true);
                } else {
                    new SolistaDetalleFrame(usuarioActual, artista, cancionSeleccionada).setVisible(true);
                }
            } else {
                AlbumDTO album = albumNegocio.buscarPorId(favorito.getIdReferencia());
                new AlbumDetalleFrame(usuarioActual, album).setVisible(true);
            }
            dispose();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo abrir el elemento", JOptionPane.ERROR_MESSAGE);
        }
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
        boolean esFavorito = cancionSeleccionada != null && favoritosCanciones.contains(cancionSeleccionada.getId());
        actualizarIconoFavorito(btnFavoritoCancion, esFavorito);
    }

    private void alternarFavoritoCancion() {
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
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), idCancion, "CANCION");
            }
            recargar();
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
}