package Presentacion;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

public class CancionesFrame extends JFrame {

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

    private final UsuarioDTO usuarioActual;
    private final ICancionNegocio cancionNegocio;
    private final IUsuarioNegocio usuarioNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionActual;

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JLabel lblPortada = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private JButton btnFavorito;

    private JTable tablaCanciones;

    private final DefaultTableModel modeloCanciones = new DefaultTableModel(
            new Object[]{"", "Cancion", "Artista", "Album", "Duracion"}, 0) {
        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) {
                return Icon.class;
            }
            return String.class;
        }

        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    public CancionesFrame(UsuarioDTO usuario) {
        this.usuarioActual = usuario;
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        initEventos();
        cargarFavoritos();
        cargarCanciones();
        actualizarIconoFavorito();
    }

    private void initEventos() {

        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
        btnAlbumes.addActionListener(e -> {
            new AlbumesFrame(usuarioActual, cancionActual).setVisible(true);
            dispose();
        });
        btnArtistas.addActionListener(e -> {
            new ArtistasFrame(usuarioActual, cancionActual).setVisible(true);
            dispose();
        });
        btnPerfil.addActionListener(e -> {
            new MiPerfilFrame(usuarioActual, cancionActual).setVisible(true);
            dispose();
        });
          btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText(), cancionActual).setVisible(true);
            dispose();
        });
    }

    private void moverCancion(int desplazamiento) {
        if (canciones.isEmpty()) {
            return;
        }
        int fila = tablaCanciones.getSelectedRow();
        int nueva = fila < 0 ? (desplazamiento > 0 ? 0 : canciones.size() - 1) : fila + desplazamiento;
        if (nueva < 0 || nueva >= canciones.size()) {
            return;
        }
        tablaCanciones.setRowSelectionInterval(nueva, nueva);
        tablaCanciones.scrollRectToVisible(tablaCanciones.getCellRect(nueva, 0, true));
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);

        btnPerfil = crearBotonIcono(ICONO_PERFIL, "Perfil", TAMANO_PERFIL);
        btnAnterior = crearBotonIcono(ICONO_ANTERIOR, "Anterior", TAMANO_CONTROL);
        btnReproducir = crearBotonIcono(ICONO_REPRODUCIR, "Reproducir", TAMANO_REPRODUCIR);
        btnSiguiente = crearBotonIcono(ICONO_SIGUIENTE, "Siguiente", TAMANO_CONTROL);
        btnFavorito = crearBotonIcono(ICONO_FAVORITO_VACIO, "Favorito", TAMANO_FAVORITO);
        btnFavorito.addActionListener(e -> alternarFavorito());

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

        tablaCanciones = new JTable(modeloCanciones);
        tablaCanciones.setRowHeight(48);
        tablaCanciones.setShowGrid(false);
        tablaCanciones.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaCanciones.getColumnModel().getColumn(0).setMaxWidth(60);
        tablaCanciones.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarEnReproductor(tablaCanciones.getSelectedRow());
            }
        });

        lblPortada.setPreferredSize(new Dimension(50, 50));

        JPanel textos = new JPanel(new GridLayout(2, 1));
        textos.add(lblCancion);
        textos.add(lblArtista);

        JPanel reproductor = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        reproductor.add(lblPortada);
        reproductor.add(textos);
        reproductor.add(btnAnterior);
        reproductor.add(btnReproducir);
        reproductor.add(btnSiguiente);
        reproductor.add(btnFavorito);

        setLayout(new BorderLayout());
        add(norte, BorderLayout.NORTH);
        add(new JScrollPane(tablaCanciones), BorderLayout.CENTER);
        add(reproductor, BorderLayout.SOUTH);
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

            modeloCanciones.setRowCount(0);
            for (CancionDetalleDTO c : canciones) {
                modeloCanciones.addRow(new Object[]{
                    CargadorImagenes.portadaAlbum(c.getNombreAlbum(), c.getImagenPortada(), 40),
                    c.getNombre(),
                    c.getNombreArtista(),
                    c.getNombreAlbum(),
                    formatearDuracion(c.getDuracion())
                });
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar las canciones", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void mostrarEnReproductor(int fila) {
        if (fila < 0 || fila >= canciones.size()) {
            return;
        }
        cancionActual = canciones.get(fila);
        lblPortada.setIcon(CargadorImagenes.portadaAlbum(cancionActual.getNombreAlbum(), cancionActual.getImagenPortada(), 50));
        lblCancion.setText(cancionActual.getNombre());
        lblArtista.setText(cancionActual.getNombreArtista());
        actualizarIconoFavorito();
    }

    private void alternarFavorito() {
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
            actualizarIconoFavorito();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar el favorito", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void actualizarIconoFavorito() {
        boolean esFavorito = cancionActual != null && favoritosCanciones.contains(cancionActual.getId());
        ImageIcon icono = cargarIcono(esFavorito ? ICONO_FAVORITO_LLENO : ICONO_FAVORITO_VACIO, TAMANO_FAVORITO);
        if (icono != null) {
            btnFavorito.setIcon(icono);
            btnFavorito.setText("");
        } else {
            btnFavorito.setIcon(null);
            btnFavorito.setText(esFavorito ? "Quitar favorito" : "Favorito");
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

    private ImageIcon crearMiniatura(String ruta, int tamano) {
        if (ruta == null || !new File(ruta).exists()) {
            return null;
        }
        Image imagen = new ImageIcon(ruta).getImage().getScaledInstance(tamano, tamano, Image.SCALE_SMOOTH);
        return new ImageIcon(imagen);
    }

    private String formatearDuracion(Integer segundos) {
        if (segundos == null) {
            return "";
        }
        return String.format("%d:%02d", segundos / 60, segundos % 60);
    }
}
