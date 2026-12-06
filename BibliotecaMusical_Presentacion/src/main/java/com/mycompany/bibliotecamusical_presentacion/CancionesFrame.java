package com.mycompany.bibliotecamusical_presentacion;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import DTO.CancionDetalleDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.ICancionNegocio;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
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

/**
 *
 * @author Pirown
 */
public class CancionesFrame extends JFrame {

    private final UsuarioDTO usuarioActual;
    private final ICancionNegocio cancionNegocio;

    private List<CancionDetalleDTO> canciones = new ArrayList<>();

    private final JButton btnPerfil = new JButton("Perfil");
    private final JTextField txtBuscar = new JTextField();
    private final JButton btnBuscar = new JButton("Buscar");
    private final JButton btnCanciones = new JButton("Canciones");
    private final JButton btnAlbumes = new JButton("Albumes");
    private final JButton btnArtistas = new JButton("Artistas");

    private final JLabel lblPortada = new JLabel();
    private final JLabel lblCancion = new JLabel(" ");
    private final JLabel lblArtista = new JLabel(" ");
    private final JButton btnAnterior = new JButton("Anterior");
    private final JButton btnReproducir = new JButton("Reproducir");
    private final JButton btnSiguiente = new JButton("Siguiente");
    private final JButton btnFavorito = new JButton("Favorito");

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
        initComponentes();
        cargarCanciones();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);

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

        lblPortada.setPreferredSize(new java.awt.Dimension(50, 50));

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

    private void cargarCanciones() {
        try {
            String idUsuario = usuarioActual == null ? null : usuarioActual.getId();
            canciones = cancionNegocio.obtenerTodas(idUsuario);

            modeloCanciones.setRowCount(0);
            for (CancionDetalleDTO c : canciones) {
                modeloCanciones.addRow(new Object[]{
                    crearMiniatura(c.getImagenPortada(), 40),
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
        CancionDetalleDTO c = canciones.get(fila);
        lblPortada.setIcon(crearMiniatura(c.getImagenPortada(), 50));
        lblCancion.setText(c.getNombre());
        lblArtista.setText(c.getNombreArtista());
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
