/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.bibliotecamusical_presentacion;

import Presentacion.LoginFrame;
import javax.swing.SwingUtilities;

/**
 *
 * @author LABCISCO-PC183
 */
public class BibliotecaMusical_Presentacion {

    public static void main(String[] args) {
        System.out.println("Hello World!");
        
          SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
        
    }
}
