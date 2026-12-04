/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

import java.util.ArrayList;

import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public class UsuarioDTO {

    private String id;
    private String nombreUsuario;
    private String correo;
    private String imagenPerfil;
    private List<String> generosExcluidos = new ArrayList<>();
    private List<FavoritoDTO> favoritos = new ArrayList<>();

    public UsuarioDTO() {
    }

    public UsuarioDTO(String id, String nombreUsuario, String correo, String imagenPerfil,
            List<String> generosExcluidos, List<FavoritoDTO> favoritos) {
        this.id = id;
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.imagenPerfil = imagenPerfil;
        this.generosExcluidos = generosExcluidos;
        this.favoritos = favoritos;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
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

    public List<FavoritoDTO> getFavoritos() {
        return favoritos;
    }

    public void setFavoritos(List<FavoritoDTO> favoritos) {
        this.favoritos = favoritos;
    }

    @Override
    public String toString() {
        return "UsuarioDTO{" + "id=" + id + ", nombreUsuario=" + nombreUsuario + ", correo=" + correo + ", imagenPerfil=" + imagenPerfil + ", generosExcluidos=" + generosExcluidos + ", favoritos=" + favoritos + '}';
    }

}
