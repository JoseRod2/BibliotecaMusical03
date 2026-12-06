/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */

public class ResultadoBusquedaDTO {

    private String tipo;
    private String id;
    private String nombre;
    private String imagen;
    private String generoMusical;
    private String detalle;

    public ResultadoBusquedaDTO() {
    }

    public ResultadoBusquedaDTO(String tipo, String id, String nombre, String imagen, String generoMusical, String detalle) {
        this.tipo = tipo;
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.generoMusical = generoMusical;
        this.detalle = detalle;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getImagen() {
        return imagen;
    }

    public void setImagen(String imagen) {
        this.imagen = imagen;
    }

    public String getGeneroMusical() {
        return generoMusical;
    }

    public void setGeneroMusical(String generoMusical) {
        this.generoMusical = generoMusical;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }

    @Override
    public String toString() {
        return "ResultadoBusquedaDTO{" + "tipo=" + tipo + ", id=" + id + ", nombre=" + nombre + ", imagen=" + imagen + ", generoMusical=" + generoMusical + ", detalle=" + detalle + '}';
    }

}