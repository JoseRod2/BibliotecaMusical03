/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class FiltroFavoritoDTO {

    private String tipo;
    private String generoMusical;
    private String fechaDesde;
    private String fechaHasta;

    public FiltroFavoritoDTO() {
    }

    public FiltroFavoritoDTO(String tipo, String generoMusical, String fechaDesde, String fechaHasta) {
        this.tipo = tipo;
        this.generoMusical = generoMusical;
        this.fechaDesde = fechaDesde;
        this.fechaHasta = fechaHasta;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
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
        return "FiltroFavoritoDTO{" + "tipo=" + tipo + ", generoMusical=" + generoMusical + ", fechaDesde=" + fechaDesde + ", fechaHasta=" + fechaHasta + '}';
    }

}
