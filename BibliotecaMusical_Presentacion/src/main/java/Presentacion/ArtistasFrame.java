package Presentacion;

import DTO.ArtistaDTO;
import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IArtistaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IGeneroNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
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

public class ArtistasFrame extends JFrame {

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
    private static final int TAMANO_IMAGEN = 48;
    private static final String TODOS = "Todos los generos";

    private final UsuarioDTO usuarioActual;
    private final IArtistaNegocio artistaNegocio;
    private final IGeneroNegocio generoNegocio;
    private final ICancionNegocio cancionNegocio;
    private final IUsuarioNegocio usuarioNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private final Set<String> favoritosArtistas = new HashSet<>();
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
    private final JPanel panelSolistas = new JPanel();
    private final JPanel panelBandas = new JPanel();

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private JButton btnFavorito;

    public ArtistasFrame(UsuarioDTO usuario) {
        this(usuario, null);
    }

    public ArtistasFrame(UsuarioDTO usuario, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.cancionSeleccionada = cancionSeleccionada;
        this.artistaNegocio = FabricaNegocio.crearArtistaNegocio();
        this.generoNegocio = FabricaNegocio.crearGeneroNegocio();
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        cargarGeneros();
        initEventos();
        cargarFavoritos();
        cargarCanciones();
        cargarArtistas();
        mostrarEnReproductor();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Artistas");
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

        panelSolistas.setLayout(new BoxLayout(panelSolistas, BoxLayout.Y_AXIS));
        panelBandas.setLayout(new BoxLayout(panelBandas, BoxLayout.Y_AXIS));

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        contenido.add(crearTitulo("Solistas"));
        contenido.add(panelSolistas);
        contenido.add(crearTitulo("Bandas"));
        contenido.add(panelBandas);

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
        reproductor.add(btnFavorito);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);
        add(reproductor, BorderLayout.SOUTH);
    }

    private JPanel crearTitulo(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 16f));
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        panel.add(lbl, BorderLayout.WEST);
        return panel;
    }

    private void initEventos() {
        btnCanciones.addActionListener(e -> {
            new CancionesFrame(usuarioActual).setVisible(true);
            dispose();
        });
        btnPerfil.addActionListener(e -> {
            new MiPerfilFrame(usuarioActual, cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnAlbumes.addActionListener(e -> {
            new AlbumesFrame(usuarioActual, cancionSeleccionada).setVisible(true);
            dispose();
        });
          btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText(), cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnFiltrar.addActionListener(e -> cargarArtistas());
        txtFiltro.addActionListener(e -> cargarArtistas());
        cmbGenero.addActionListener(e -> cargarArtistas());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
        btnFavorito.addActionListener(e -> alternarFavoritoCancion());
    }

    private void cargarGeneros() {
        cmbGenero.addItem(TODOS);
        try {
            for (String genero : generoNegocio.obtenerGenerosArtistas()) {
                cmbGenero.addItem(genero);
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los generos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void cargarFavoritos() {
        favoritosCanciones.clear();
        favoritosArtistas.clear();
        if (usuarioActual == null) {
            return;
        }
        try {
            UsuarioDTO actualizado = usuarioNegocio.buscarPorId(usuarioActual.getId());
            for (FavoritoDTO f : actualizado.getFavoritos()) {
                if ("CANCION".equals(f.getTipo())) {
                    favoritosCanciones.add(f.getIdReferencia());
                }
                if ("ARTISTA".equals(f.getTipo())) {
                    favoritosArtistas.add(f.getIdReferencia());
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

    private void cargarArtistas() {
        String texto = txtFiltro.getText().trim().toLowerCase();
        String genero = (String) cmbGenero.getSelectedItem();
        boolean filtrarGenero = genero != null && !TODOS.equals(genero);

        try {
            panelSolistas.removeAll();
            panelBandas.removeAll();
            for (ArtistaDTO artista : artistaNegocio.obtenerTodos()) {
                if (!texto.isEmpty() && !artista.getNombre().toLowerCase().contains(texto)) {
                    continue;
                }
                if (filtrarGenero && !genero.equalsIgnoreCase(artista.getGeneroMusical())) {
                    continue;
                }
                if ("BANDA".equals(artista.getTipo())) {
                    panelBandas.add(crearFila(artista));
                } else {
                    panelSolistas.add(crearFila(artista));
                }
            }
            revalidate();
            repaint();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los artistas", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel crearFila(ArtistaDTO artista) {
        ImageIcon imagenArtista = "BANDA".equals(artista.getTipo())
                ? CargadorImagenes.imagenBanda(artista.getNombre(), artista.getImagen(), TAMANO_IMAGEN)
                : CargadorImagenes.imagenArtista(artista.getNombre(), artista.getImagen(), TAMANO_IMAGEN);
        JLabel lblImagen = new JLabel(imagenArtista);
        lblImagen.setPreferredSize(new Dimension(TAMANO_IMAGEN + 10, TAMANO_IMAGEN));

        JLabel lblNombre = new JLabel(artista.getNombre());
        lblNombre.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));

        JButton btnFav = new JButton();
        actualizarIconoArtista(btnFav, favoritosArtistas.contains(artista.getId()));
        btnFav.addActionListener(e -> alternarFavoritoArtista(artista, btnFav));

        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, TAMANO_IMAGEN + 10));
        fila.add(lblImagen, BorderLayout.WEST);
        fila.add(lblNombre, BorderLayout.CENTER);
        fila.add(btnFav, BorderLayout.EAST);

        java.awt.event.MouseAdapter abrir = new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                abrirArtista(artista);
            }
        };
        lblImagen.addMouseListener(abrir);
        lblNombre.addMouseListener(abrir);
        return fila;
    }

    private void abrirArtista(ArtistaDTO artista) {
        if ("BANDA".equals(artista.getTipo())) {
            new BandaDetalleFrame(usuarioActual, artista, cancionSeleccionada).setVisible(true);
        } else {
            new SolistaDetalleFrame(usuarioActual, artista, cancionSeleccionada).setVisible(true);
        }
        dispose();
    }

    private void alternarFavoritoArtista(ArtistaDTO artista, JButton boton) {
        if (usuarioActual == null) {
            return;
        }
        try {
            String id = artista.getId();
            if (favoritosArtistas.contains(id)) {
                usuarioNegocio.eliminarFavorito(usuarioActual.getId(), id, "ARTISTA");
                favoritosArtistas.remove(id);
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), id, "ARTISTA");
                favoritosArtistas.add(id);
            }
            actualizarIconoArtista(boton, favoritosArtistas.contains(id));
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarIconoArtista(JButton boton, boolean esFavorito) {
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
        actualizarIconoArtista(btnFavorito, esFavorito);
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
                favoritosCanciones.remove(idCancion);
            } else {
                usuarioNegocio.agregarFavorito(usuarioActual.getId(), idCancion, "CANCION");
                favoritosCanciones.add(idCancion);
            }
            mostrarEnReproductor();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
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
