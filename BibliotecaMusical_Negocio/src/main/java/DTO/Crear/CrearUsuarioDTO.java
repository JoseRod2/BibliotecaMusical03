/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO.Crear;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public class CrearUsuarioDTO {

    private String nombreUsuario;
    private String correo;
    private String contrasena;
    private String imagenPerfil;
    private List<String> generosExcluidos = new ArrayList<>();

    public CrearUsuarioDTO() {
    }

    public CrearUsuarioDTO(String nombreUsuario, String correo, String contrasena,
            String imagenPerfil, List<String> generosExcluidos) {
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.imagenPerfil = imagenPerfil;
        this.generosExcluidos = generosExcluidos;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getImagenPerfil() {
        return imagenPerfil;
    }

    public void setImagenPerfil(String imagenPerfil) {
        this.imagenPerfil = imagenPerfil;
    }

    public List<String> getGenerosExcluidos() {
        return generosExcluidos;
    }

    public void setGenerosExcluidos(List<String> generosExcluidos) {
        this.generosExcluidos = generosExcluidos;
    }

    @Override
    public String toString() {
        return "CrearUsuarioDTO{" + "nombreUsuario=" + nombreUsuario + ", correo=" + correo + ", imagenPerfil=" + imagenPerfil + ", generosExcluidos=" + generosExcluidos + '}';
    }

}
