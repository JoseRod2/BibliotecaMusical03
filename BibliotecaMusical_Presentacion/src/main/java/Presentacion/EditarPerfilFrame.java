package Presentacion;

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
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

public class EditarPerfilFrame extends JFrame {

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
    private static final int TAMANO_FOTO = 100;

    private final UsuarioDTO usuarioActual;
    private final ICancionNegocio cancionNegocio;
    private final IUsuarioNegocio usuarioNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();
    private final Set<String> favoritosCanciones = new HashSet<>();
    private CancionDetalleDTO cancionSeleccionada;
    private File imagenSeleccionada;

    private JButton btnPerfil;
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JTextField txtNombreUsuario = new JTextField();
    private final JTextField txtCorreo = new JTextField();
    private final JPasswordField txtContrasena = new JPasswordField();
    private final JPasswordField txtConfirmar = new JPasswordField();
    private final JLabel lblFoto = new JLabel("", SwingConstants.CENTER);
    private final JButton btnAdjuntar = new JButton("Cambiar foto");
    private final JButton btnCancelar = new JButton("Cancelar");
    private final JButton btnConfirmar = new JButton("Confirmar cambios");

    private final JLabel lblPortadaCancion = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private JButton btnAnterior;
    private JButton btnReproducir;
    private JButton btnSiguiente;
    private final JButton btnFavoritoCancion = new JButton();

    public EditarPerfilFrame(UsuarioDTO usuario) {
        this(usuario, null);
    }

    public EditarPerfilFrame(UsuarioDTO usuario, CancionDetalleDTO cancionSeleccionada) {
        this.usuarioActual = usuario;
        this.cancionSeleccionada = cancionSeleccionada;
        this.cancionNegocio = FabricaNegocio.crearCancionNegocio();
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        initEventos();
        cargarFavoritos();
        cargarCanciones();
        mostrarEnReproductor();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Editar perfil");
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

        txtNombreUsuario.setText(usuarioActual.getNombreUsuario());
        txtCorreo.setText(usuarioActual.getCorreo());

        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setBorder(BorderFactory.createEmptyBorder(10, 40, 10, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        formulario.add(new JLabel("Nombre de usuario"), gbc);
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 15, 0);
        formulario.add(txtNombreUsuario, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 5, 0);
        formulario.add(new JLabel("Correo Electronico"), gbc);
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        formulario.add(txtCorreo, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 5, 0);
        formulario.add(new JLabel("Contraseña"), gbc);
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 10, 0);
        formulario.add(txtContrasena, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 5, 0);
        formulario.add(new JLabel("Confirmar nueva contraseña"), gbc);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 15, 0);
        formulario.add(txtConfirmar, gbc);

        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 5, 0);
        formulario.add(new JLabel("Foto de perfil"), gbc);

        lblFoto.setPreferredSize(new Dimension(TAMANO_FOTO, TAMANO_FOTO));
        lblFoto.setIcon(CargadorImagenes.imagenPerfil(usuarioActual.getImagenPerfil(), TAMANO_FOTO));
        JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelFoto.add(lblFoto);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 10, 0);
        formulario.add(panelFoto, gbc);

        JPanel panelAdjuntar = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        panelAdjuntar.add(btnAdjuntar);
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 25, 0);
        formulario.add(panelAdjuntar, gbc);

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 30, 0));
        panelBotones.add(btnCancelar);
        panelBotones.add(btnConfirmar);
        gbc.gridy = 11;
        gbc.insets = new Insets(0, 0, 0, 0);
        formulario.add(panelBotones, gbc);

        JPanel contenedor = new JPanel(new BorderLayout());
        contenedor.add(formulario, BorderLayout.NORTH);

        JScrollPane scroll = new JScrollPane(contenedor);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);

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
          btnBuscar.addActionListener(e -> {
            new BuscadorGeneralFrame(usuarioActual, txtBuscar.getText(), cancionSeleccionada).setVisible(true);
            dispose();
        });
        btnPerfil.addActionListener(e -> volver(usuarioActual));
        btnCancelar.addActionListener(e -> volver(usuarioActual));
        btnAdjuntar.addActionListener(e -> adjuntarImagen());
        btnConfirmar.addActionListener(e -> confirmarCambios());
        btnFavoritoCancion.addActionListener(e -> alternarFavoritoCancion());
        btnAnterior.addActionListener(e -> moverCancion(-1));
        btnSiguiente.addActionListener(e -> moverCancion(1));
    }

    private void volver(UsuarioDTO usuario) {
        new MiPerfilFrame(usuario, cancionSeleccionada).setVisible(true);
        dispose();
    }

    private void adjuntarImagen() {
        JFileChooser selector = new JFileChooser();
        selector.setDialogTitle("Seleccionar foto de perfil");
        selector.setFileFilter(new FileNameExtensionFilter("Imagenes (jpg, jpeg, png)", "jpg", "jpeg", "png"));

        if (selector.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File archivo = selector.getSelectedFile();
        ImageIcon icono = new ImageIcon(archivo.getPath());
        if (icono.getIconWidth() <= 0) {
            JOptionPane.showMessageDialog(this, "El archivo seleccionado no es una imagen valida.",
                    "Imagen invalida", JOptionPane.WARNING_MESSAGE);
            return;
        }

        imagenSeleccionada = archivo;
        Image escalada = icono.getImage().getScaledInstance(TAMANO_FOTO, TAMANO_FOTO, Image.SCALE_SMOOTH);
        lblFoto.setIcon(new ImageIcon(escalada));
    }

    private void confirmarCambios() {
        String nombreUsuario = txtNombreUsuario.getText().trim();
        String correo = txtCorreo.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        String confirmar = new String(txtConfirmar.getPassword());

        if (nombreUsuario.isEmpty() || correo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Llena el nombre de usuario y el correo.",
                    "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!contrasena.equals(confirmar)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden.",
                    "Contraseña", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rutaImagen = usuarioActual.getImagenPerfil();
        String rutaNueva = null;
        if (imagenSeleccionada != null) {
            try {
                rutaNueva = copiarImagen(imagenSeleccionada);
                rutaImagen = rutaNueva;
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar la imagen: " + ex.getMessage(),
                        "Error con la imagen", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            UsuarioDTO dto = new UsuarioDTO(usuarioActual.getId(), nombreUsuario, correo, rutaImagen,
                    usuarioActual.getGenerosExcluidos(), usuarioActual.getFavoritos());
            UsuarioDTO actualizado = usuarioNegocio.actualizar(dto);
            JOptionPane.showMessageDialog(this, "Perfil actualizado correctamente.");
            volver(actualizado);
        } catch (NegocioException ex) {
            borrarImagen(rutaNueva);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo actualizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    private String copiarImagen(File origen) throws IOException {
        String nombre = origen.getName();
        int punto = nombre.lastIndexOf('.');
        String extension = punto >= 0 ? nombre.substring(punto).toLowerCase() : "";

        Path carpeta = Paths.get("imagenes", "perfiles");
        Files.createDirectories(carpeta);

        Path destino = carpeta.resolve(UUID.randomUUID() + extension);
        Files.copy(origen.toPath(), destino, StandardCopyOption.REPLACE_EXISTING);
        return destino.toString().replace("\\", "/");
    }

    private void borrarImagen(String ruta) {
        if (ruta == null) {
            return;
        }
        try {
            Files.deleteIfExists(Paths.get(ruta));
        } catch (IOException ignorada) {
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