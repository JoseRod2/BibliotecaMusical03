package Presentacion;

import DTO.CancionDetalleDTO;
import DTO.FavoritoDTO;
import DTO.FavoritoDetalleDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import Negocio.Interfaces.IGeneroNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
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

public class ExcluirGenerosFrame extends JFrame {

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

    private UsuarioDTO usuarioActual;
    private final IUsuarioNegocio usuarioNegocio;
    private final ICancionNegocio cancionNegocio;
    private final IGeneroNegocio generoNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionSeleccionada;

    private final Set<String> todosGeneros = new TreeSet<>();
    private final Set<String> excluidos = new TreeSet<>();
    private final Set<String> porExcluir = new HashSet<>();
    private final Set<String> porIncluir = new HashSet<>();

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JTextField txtFiltro = new JTextField() {
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (getText().isEmpty()) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(new Color(0, 0, 0, 90));
            g2.setFont(getFont());
            FontMetrics medidas = g2.getFontMetrics();
            int y = (getHeight() - medidas.getHeight()) / 2 + medidas.getAscent();
            g2.drawString("Filtrar por nombre de genero", getInsets().left, y);
            g2.dispose();
        }
    }
};
    
    
    private final JPanel panelDisponibles = new JPanel();
    private final JPanel panelExcluidos = new JPanel();
    private final JLabel lblExcluidos = new JLabel("-- Generos Excluidos --", SwingConstants.CENTER);
    private final JButton btnConfirmar = new JButton("Confirmar");

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private final JButton btnFavoritoCancion = new JButton();

    public ExcluirGenerosFrame(UsuarioDTO usuario) {
        this(usuario, null);
    }

    public ExcluirGenerosFrame(UsuarioDTO usuario, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.cancionSeleccionada = cancionSeleccionada;
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.generoNegocio = FabricaNegocio.crearGeneroNegocio();
        initComponentes();
        initEventos();
        cargarGeneros();
        refrescarUsuario();
        cargarCanciones();
        mostrarListas();
        mostrarEnReproductor();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Generos no deseados");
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

        JPanel norte = new JPanel(new GridLayout(3, 1, 0, 10));
        norte.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        norte.add(barraBusqueda);
        norte.add(pestanas);
        norte.add(txtFiltro);

        panelDisponibles.setLayout(new BoxLayout(panelDisponibles, BoxLayout.Y_AXIS));
        panelExcluidos.setLayout(new BoxLayout(panelExcluidos, BoxLayout.Y_AXIS));
        lblExcluidos.setFont(lblExcluidos.getFont().deriveFont(Font.PLAIN, 18f));

        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBorder(BorderFactory.createEmptyBorder(30, 0, 20, 0));
        panelTitulo.add(lblExcluidos, BorderLayout.CENTER);

        JPanel contenido = new JPanel();
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        contenido.setBorder(BorderFactory.createEmptyBorder(10, 30, 10, 30));
        contenido.add(panelDisponibles);
        contenido.add(panelTitulo);
        contenido.add(panelExcluidos);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(contenido, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panelConfirmar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 10));
        panelConfirmar.add(btnConfirmar);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(scroll, BorderLayout.CENTER);
        centro.add(panelConfirmar, BorderLayout.SOUTH);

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
        add(centro, BorderLayout.CENTER);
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
        btnPerfil.addActionListener(e -> {
            new MiPerfilFrame(usuarioActual, cancionSeleccionada).setVisible(true);
            dispose();
        });
        txtFiltro.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                mostrarListas();
            }
        });
          btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText(), cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnConfirmar.addActionListener(e -> confirmar());
        btnFavoritoCancion.addActionListener(e -> alternarFavoritoCancion());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
    }

    private void cargarGeneros() {
        try {
            todosGeneros.clear();
            todosGeneros.addAll(generoNegocio.obtenerGenerosArtistas());
            todosGeneros.addAll(generoNegocio.obtenerGenerosAlbumes());
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los generos", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void refrescarUsuario() {
        excluidos.clear();
        favoritosCanciones.clear();
        if (usuarioActual == null) {
            return;
        }
        try {
            usuarioActual = usuarioNegocio.buscarPorId(usuarioActual.getId());
            for (String g : usuarioActual.getGenerosExcluidos()) {
                excluidos.add(g.toUpperCase());
            }
            for (FavoritoDTO f : usuarioActual.getFavoritos()) {
                if ("CANCION".equals(f.getTipo())) {
                    favoritosCanciones.add(f.getIdReferencia());
                }
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron cargar los generos excluidos", JOptionPane.ERROR_MESSAGE);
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

    private void mostrarListas() {
        String filtro = txtFiltro.getText().trim().toLowerCase();

        panelDisponibles.removeAll();
        for (String genero : todosGeneros) {
            if (excluidos.contains(genero.toUpperCase())) {
                continue;
            }
            if (!filtro.isEmpty() && !genero.toLowerCase().contains(filtro)) {
                continue;
            }
            JCheckBox check = new JCheckBox(genero, porExcluir.contains(genero));
            check.addActionListener(e -> {
                if (check.isSelected()) {
                    porExcluir.add(genero);
                } else {
                    porExcluir.remove(genero);
                }
            });
            panelDisponibles.add(check);
        }

        panelExcluidos.removeAll();
        for (String genero : excluidos) {
            if (!filtro.isEmpty() && !genero.toLowerCase().contains(filtro)) {
                continue;
            }
            JCheckBox check = new JCheckBox(genero, !porIncluir.contains(genero));
            check.addActionListener(e -> {
                if (check.isSelected()) {
                    porIncluir.remove(genero);
                } else {
                    porIncluir.add(genero);
                }
            });
            panelExcluidos.add(check);
        }

        panelDisponibles.revalidate();
        panelDisponibles.repaint();
        panelExcluidos.revalidate();
        panelExcluidos.repaint();
    }

    private void confirmar() {
        if (usuarioActual == null) {
            return;
        }
        if (porExcluir.isEmpty() && porIncluir.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No hay cambios por confirmar.",
                    "Sin cambios", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        try {
            StringBuilder afectados = new StringBuilder();
            for (String genero : porExcluir) {
                for (FavoritoDetalleDTO f : usuarioNegocio.obtenerFavoritosAfectados(usuarioActual.getId(), genero)) {
                    afectados.append("\n- ").append(f.getNombre())
                            .append(" (").append(f.getTipo().toLowerCase())
                            .append(", genero ").append(genero).append(")");
                }
            }

            if (afectados.length() > 0) {
                String mensaje = "Estas seguro de estos cambios?\nSe van a eliminar de tus favoritos:" + afectados;
                Object[] opciones = {"Cancelar", "Confirmar"};
                int respuesta = JOptionPane.showOptionDialog(this, mensaje, "Confirmar cambios",
                        JOptionPane.DEFAULT_OPTION, JOptionPane.WARNING_MESSAGE, null, opciones, opciones[0]);
                if (respuesta != 1) {
                    return;
                }
            }

            for (String genero : porExcluir) {
                usuarioNegocio.agregarGeneroExcluido(usuarioActual.getId(), genero);
            }
            for (String genero : porIncluir) {
                usuarioNegocio.eliminarGeneroExcluido(usuarioActual.getId(), genero);
            }
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudieron aplicar los cambios", JOptionPane.ERROR_MESSAGE);
        }

        porExcluir.clear();
        porIncluir.clear();
        refrescarUsuario();
        cargarCanciones();
        mostrarListas();
        mostrarEnReproductor();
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
}