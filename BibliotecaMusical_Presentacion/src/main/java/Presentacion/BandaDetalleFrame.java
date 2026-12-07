package Presentacion;

import DTO.ArtistaDTO;
import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.IntegranteDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IArtistaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Color;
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
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;

public class BandaDetalleFrame extends JFrame {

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

    private final UsuarioDTO usuarioActual;
    private final ArtistaDTO banda;
    private final IArtistaNegocio artistaNegocio;
    private final ICancionNegocio cancionNegocio;
    private final IUsuarioNegocio usuarioNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionSeleccionada;

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JCheckBox chkInactivos = new JCheckBox("Mostrar miembros inactivos");
    private final JPanel panelIntegrantes = new JPanel();

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private final JButton btnFavoritoCancion = new JButton();

    public BandaDetalleFrame(UsuarioDTO usuario, ArtistaDTO banda) {
        this(usuario, banda, null);
    }

    public BandaDetalleFrame(UsuarioDTO usuario, ArtistaDTO banda, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.banda = banda;
        this.cancionSeleccionada = cancionSeleccionada;
        this.artistaNegocio = FabricaNegocio.crearArtistaNegocio();
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        initEventos();
        cargarFavoritos();
        cargarCanciones();
        cargarIntegrantes();
        mostrarEnReproductor();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - " + banda.getNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 700);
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

        JLabel lblTitulo1 = new JLabel("Integrantes de la");
        JLabel lblTitulo2 = new JLabel("Banda " + banda.getNombre());
        lblTitulo1.setFont(lblTitulo1.getFont().deriveFont(Font.BOLD, 16f));
        lblTitulo2.setFont(lblTitulo2.getFont().deriveFont(Font.BOLD, 16f));

        JPanel titulo = new JPanel(new GridLayout(2, 1));
        titulo.add(lblTitulo1);
        titulo.add(lblTitulo2);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(chkInactivos, BorderLayout.EAST);

        JPanel norte = new JPanel(new GridLayout(3, 1, 0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        norte.add(barraBusqueda);
        norte.add(pestanas);
        norte.add(encabezado);

        panelIntegrantes.setLayout(new BoxLayout(panelIntegrantes, BoxLayout.Y_AXIS));
        panelIntegrantes.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(panelIntegrantes, BorderLayout.NORTH);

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
        chkInactivos.addActionListener(e -> cargarIntegrantes());
        btnFavoritoCancion.addActionListener(e -> alternarFavoritoCancion());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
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

    private void cargarIntegrantes() {
        try {
            List<IntegranteDTO> integrantes = artistaNegocio.obtenerIntegrantes(banda.getId(), chkInactivos.isSelected());
            List<IntegranteDTO> activos = new ArrayList<>();
            List<IntegranteDTO> inactivos = new ArrayList<>();
            for (IntegranteDTO i : integrantes) {
                if (i.getFechaSalida() == null) {
                    activos.add(i);
                } else {
                    inactivos.add(i);
                }
            }

            panelIntegrantes.removeAll();
            for (IntegranteDTO i : activos) {
                panelIntegrantes.add(crearFila(i));
            }
            if (chkInactivos.isSelected() && !inactivos.isEmpty()) {
                JLabel lblInactivos = new JLabel("-- Inactivos --", SwingConstants.CENTER);
                lblInactivos.setFont(lblInactivos.getFont().deriveFont(Font.BOLD, 16f));
                lblInactivos.setAlignmentX(CENTER_ALIGNMENT);
                lblInactivos.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));
                JPanel separador = new JPanel(new BorderLayout());
                separador.add(lblInactivos, BorderLayout.CENTER);
                panelIntegrantes.add(separador);
                for (IntegranteDTO i : inactivos) {
                    panelIntegrantes.add(crearFila(i));
                }
            }
            panelIntegrantes.revalidate();
            panelIntegrantes.repaint();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los integrantes", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel crearFila(IntegranteDTO integrante) {
        JLabel lblImagen = new JLabel(CargadorImagenes.imagenArtista(integrante.getNombreCompleto(), null, TAMANO_IMAGEN));
        lblImagen.setPreferredSize(new Dimension(TAMANO_IMAGEN + 10, TAMANO_IMAGEN));

        JLabel lblNombre = new JLabel(integrante.getNombreCompleto());
        lblNombre.setFont(lblNombre.getFont().deriveFont(Font.BOLD));

        String fecha = integrante.getFechaSalida() == null
                ? "Fecha de ingreso: " + formatearFecha(integrante.getFechaIngreso())
                : "Fecha de salida: " + formatearFecha(integrante.getFechaSalida());

        JPanel datos = new JPanel(new GridLayout(3, 1));
        datos.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
        datos.add(lblNombre);
        datos.add(new JLabel(integrante.getRol()));
        datos.add(new JLabel(fecha));

        JPanel fila = new JPanel(new BorderLayout(10, 0));
        fila.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));
        fila.add(lblImagen, BorderLayout.WEST);
        fila.add(datos, BorderLayout.CENTER);
        return fila;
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