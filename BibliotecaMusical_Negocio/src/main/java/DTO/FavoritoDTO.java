/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class FavoritoDTO {

    private String idReferencia;
    private String tipo;
    private String genero;
    private String fechaAgregacion;

    public FavoritoDTO() {
    }

    public FavoritoDTO(String idReferencia, String tipo, String genero, String fechaAgregacion) {
        this.idReferencia = idReferencia;
        this.tipo = tipo;
        this.genero = genero;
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

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public String getFechaAgregacion() {
        return fechaAgregacion;
    }

    public void setFechaAgregacion(String fechaAgregacion) {
        this.fechaAgregacion = fechaAgregacion;
    }

    @Override
    public String toString() {
        return "FavoritoDTO{" + "idReferencia=" + idReferencia + ", tipo=" + tipo + ", genero=" + genero + ", fechaAgregacion=" + fechaAgregacion + '}';
    }

}
