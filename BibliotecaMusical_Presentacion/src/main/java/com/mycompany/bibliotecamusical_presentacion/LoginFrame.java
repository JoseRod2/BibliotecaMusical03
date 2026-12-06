/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.bibliotecamusical_presentacion;

import DTO.UsuarioDTO;
import Exception.NegocioException;
import Negocio.FabricaNegocio;
import Negocio.Interfaces.IUsuarioNegocio;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

/**
 *
 * @author Pirown
 */
public class LoginFrame extends JFrame {

    private final IUsuarioNegocio usuarioNegocio;

    private final JTextField txtUsuario = new JTextField();
    private final JPasswordField txtContrasena = new JPasswordField();
    private final JButton btnRegistrar = new JButton("Registrar");
    private final JButton btnIniciarSesion = new JButton("Iniciar Sesion");

    public LoginFrame() {
        this.usuarioNegocio = FabricaNegocio.crearUsuarioNegocio();
        initComponentes();
        initEventos();
    }

    private void initComponentes() {
        setTitle("Biblioteca Musical - Iniciar Sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(30, 30, 30, 30));
        setContentPane(panel);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitulo = new JLabel("Iniciar Sesion", SwingConstants.CENTER);
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 40, 0);
        panel.add(lblTitulo, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(new JLabel("Usuario"), gbc);

        txtUsuario.setColumns(20);
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 30, 0);
        panel.add(txtUsuario, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 8, 0);
        panel.add(new JLabel("Contraseña"), gbc);

        txtContrasena.setColumns(20);
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 40, 0);
        panel.add(txtContrasena, gbc);

        JPanel panelBotones = new JPanel(new GridLayout(1, 2, 30, 0));
        panelBotones.add(btnRegistrar);
        panelBotones.add(btnIniciarSesion);

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 0, 0);
        panel.add(panelBotones, gbc);
    }

    private void initEventos() {
        btnRegistrar.addActionListener(e -> registrar());
        btnIniciarSesion.addActionListener(e -> iniciarSesion());
    }

    private void registrar() {
        new RegistrarUsuarioFrame().setVisible(true);
        dispose();
    }

    private void iniciarSesion() {
        String nombreUsuario = txtUsuario.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        if (nombreUsuario.isEmpty() || contrasena.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingresa tu usuario y tu contraseña.",
                    "Campos vacios", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            UsuarioDTO usuario = usuarioNegocio.iniciarSesion(nombreUsuario, contrasena);
            new CancionesFrame(usuario).setVisible(true);
            dispose();
        } catch (NegocioException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Error al iniciar sesion", JOptionPane.ERROR_MESSAGE);
        }
    }
}
