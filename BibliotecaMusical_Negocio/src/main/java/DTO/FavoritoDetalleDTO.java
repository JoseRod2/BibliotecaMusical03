/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class FavoritoDetalleDTO {

    private String idReferencia;
    private String tipo;
    private String nombre;
    private String imagen;
    private String generoMusical;
    private String detalle;
    private String fechaAgregacion;

    public FavoritoDetalleDTO() {
    }

    public FavoritoDetalleDTO(String idReferencia, String tipo, String nombre, String imagen,
            String generoMusical, String detalle, String fechaAgregacion) {
        this.idReferencia = idReferencia;
        this.tipo = tipo;
        this.nombre = nombre;
        this.imagen = imagen;
        this.generoMusical = generoMusical;
        this.detalle = detalle;
        this.fechaAgregacion = fechaAgregacion;
    }

    public String getIdReferencia() {
        return idReferencia;
    }

    public void setIdReferencia(String idReferencia) {
        this.idReferencia = idReferencia;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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

    public String getFechaAgregacion() {
        return fechaAgregacion;
    }

    public void setFechaAgregacion(String fechaAgregacion) {
        this.fechaAgregacion = fechaAgregacion;
    }

    @Override
    public String toString() {
        return "FavoritoDetalleDTO{" + "idReferencia=" + idReferencia + ", tipo=" + tipo + ", nombre=" + nombre + ", imagen=" + imagen + ", generoMusical=" + generoMusical + ", detalle=" + detalle + ", fechaAgregacion=" + fechaAgregacion + '}';
    }

}
