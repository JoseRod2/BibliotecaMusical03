/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class FiltroAlbumDTO {

    private String nombre;
    private String generoMusical;
    private String fechaDesde;
    private String fechaHasta;

    public FiltroAlbumDTO() {
    }

    public FiltroAlbumDTO(String nombre, String generoMusical, String fechaDesde, String fechaHasta) {
        this.nombre = nombre;
        this.generoMusical = generoMusical;
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getGeneroMusical() {
        return generoMusical;
    }

    public void setGeneroMusical(String generoMusical) {
        this.generoMusical = generoMusical;
    }

    public String getFechaDesde() {
        return fechaDesde;
    }

    public void setFechaDesde(String fechaDesde) {
        this.fechaDesde = fechaDesde;
    }

    public String getFechaHasta() {
        return fechaHasta;
    }

    public void setFechaHasta(String fechaHasta) {
        this.fechaHasta = fechaHasta;
    }

    @Override
    public String toString() {
        return "FiltroAlbumDTO{" + "nombre=" + nombre + ", generoMusical=" + generoMusical + ", fechaDesde=" + fechaDesde + ", fechaHasta=" + fechaHasta + '}';
    }

}
