package com.mycompany.bibliotecamusical_presentacion;

import DTO.Crear.CrearUsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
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
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;

public class RegistrarUsuarioFrame extends JFrame {

    private final IUsuarioNegocio usuarioNegocio;

    private File imagenSeleccionada;

    private final JButton btnVolver = new JButton("←");
    private final JTextField txtCorreo = new JTextField();
    private final JTextField txtNombreUsuario = new JTextField();
    private final JPasswordField txtContrasena = new JPasswordField();
    private final JLabel lblFoto = new JLabel("Sin imagen", SwingConstants.CENTER);
    private final JButton btnAdjuntar = new JButton("Adjuntar");
    private final JButton btnRegistrar = new JButton("Registrar");

    public RegistrarUsuarioFrame() {
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        initEventos();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Registrar");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 650);
        setLocationRelativeTo(null);

        JPanel panelSuperior = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelSuperior.add(btnVolver);

        JPanel panelFormulario = new JPanel(new GridBagLayout());
        panelFormulario.setBorder(BorderFactory.createEmptyBorder(10, 30, 30, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("Registrar nueva cuenta", SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 25, 0);
        panelFormulario.add(lblTitulo, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        panelFormulario.add(new JLabel("Correo Electronico"), gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 20, 0);
        panelFormulario.add(txtCorreo, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        panelFormulario.add(new JLabel("Nombre de Usuario"), gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 20, 0);
        panelFormulario.add(txtNombreUsuario, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 8, 0);
        panelFormulario.add(new JLabel("Contraseña"), gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 25, 0);
        panelFormulario.add(txtContrasena, gbc);

        JLabel lblAdjuntar = new JLabel("Adjunta una foto para tu perfil (opcional)", SwingConstants.CENTER);
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 15, 0);
        panelFormulario.add(lblAdjuntar, gbc);

        lblFoto.setPreferredSize(new Dimension(100, 100));
        lblFoto.setBorder(BorderFactory.createLineBorder(java.awt.Color.BLACK));
        JPanel panelFoto = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelFoto.add(lblFoto);
        gbc.gridy = 8;
        gbc.insets = new Insets(0, 0, 10, 0);
        panelFormulario.add(panelFoto, gbc);

        JPanel panelAdjuntar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelAdjuntar.add(btnAdjuntar);
        gbc.gridy = 9;
        gbc.insets = new Insets(0, 0, 25, 0);
        panelFormulario.add(panelAdjuntar, gbc);

        JPanel panelRegistrar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelRegistrar.add(btnRegistrar);
        gbc.gridy = 10;
        gbc.insets = new Insets(0, 0, 0, 0);
        panelFormulario.add(panelRegistrar, gbc);

        setLayout(new BorderLayout());
        add(panelSuperior, BorderLayout.NORTH);
        add(panelFormulario, BorderLayout.CENTER);
    }

    private void initEventos() {
        btnVolver.addActionListener(e -> volver());
        btnAdjuntar.addActionListener(e -> adjuntarImagen());
        btnRegistrar.addActionListener(e -> registrar());
    }

    private void volver() {
        new LoginFrame().setVisible(true);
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
        Image escalada = icono.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
        lblFoto.setText("");
        lblFoto.setIcon(new ImageIcon(escalada));
    }

    private void registrar() {
        String correo = txtCorreo.getText().trim();
        String nombreUsuario = txtNombreUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (correo.isEmpty() || nombreUsuario.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Llena el correo, el nombre de usuario y la contraseña.",
                    "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String rutaImagen = null;
        if (imagenSeleccionada != null) {
            try {
                rutaImagen = copiarImagen(imagenSeleccionada);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "No se pudo guardar la imagen: " + ex.getMessage(),
                        "Error con la imagen", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        try {
            CrearUsuarioDTO dto = new CrearUsuarioDTO(nombreUsuario, correo, contrasena, rutaImagen);
            usuarioNegocio.registrar(dto);
            JOptionPane.showMessageDialog(this, "Usuario registrado correctamente.");
            volver();
        } catch (NegocioException ex) {
            borrarImagen(rutaImagen);
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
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
}
