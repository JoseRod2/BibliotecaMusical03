/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;


import java.util.Date;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class FavoritoEntidad {

    private ObjectId idReferencia;
    private TipoFavorito tipo;
    private String genero;
    private Date fechaAgregacion;

    public FavoritoEntidad() {
    }

    public FavoritoEntidad(ObjectId idReferencia, TipoFavorito tipo, String genero, Date fechaAgregacion) {
        this.idReferencia = idReferencia;
        this.tipo = tipo;
        this.genero = genero;
        this.fechaAgregacion = fechaAgregacion;
    }

    public ObjectId getIdReferencia() {
        return idReferencia;
    }

    public void setIdReferencia(ObjectId idReferencia) {
        this.idReferencia = idReferencia;
    }

    public TipoFavorito getTipo() {
        return tipo;
    }

    public void setTipo(TipoFavorito tipo) {
        this.tipo = tipo;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public Date getFechaAgregacion() {
        return fechaAgregacion;
    }

    public void setFechaAgregacion(Date fechaAgregacion) {
        this.fechaAgregacion = fechaAgregacion;
    }

    @Override
    public String toString() {
        return "FavoritoEntidad{" + "idReferencia=" + idReferencia + ", tipo=" + tipo + ", genero=" + genero + ", fechaAgregacion=" + fechaAgregacion + '}';
    }

}
