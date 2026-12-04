/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */


public class AlbumEntidad {

    private ObjectId id;
    private String nombre;
    private Date fechaLanzamiento;
    private String generoMusical;
    private String imagenPortada;
    private ObjectId idArtista;
    private List<CancionEntidad> canciones = new ArrayList<>();

    public AlbumEntidad() {
    }

    public AlbumEntidad(String nombre, Date fechaLanzamiento, String generoMusical, String imagenPortada, ObjectId idArtista, List<CancionEntidad> canciones) {
        this.nombre = nombre;
        this.fechaLanzamiento = fechaLanzamiento;
        this.generoMusical = generoMusical;
        this.imagenPortada = imagenPortada;
        this.idArtista = idArtista;
        this.canciones = canciones;
    }

    public ObjectId getId() {
        return id;
    }

    public void setId(ObjectId id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public Date getFechaLanzamiento() {
        return fechaLanzamiento;
    }

    public void setFechaLanzamiento(Date fechaLanzamiento) {
        this.fechaLanzamiento = fechaLanzamiento;
    }

    public String getGeneroMusical() {
        return generoMusical;
    }

    public void setGeneroMusical(String generoMusical) {
        this.generoMusical = generoMusical;
    }

    public String getImagenPortada() {
        return imagenPortada;
    }

    public void setImagenPortada(String imagenPortada) {
        this.imagenPortada = imagenPortada;
    }

    public ObjectId getIdArtista() {
        return idArtista;
    }

    public void setIdArtista(ObjectId idArtista) {
        this.idArtista = idArtista;
    }

    public List<CancionEntidad> getCanciones() {
        return canciones;
    }

    public void setCanciones(List<CancionEntidad> canciones) {
        this.canciones = canciones;
    }

    @Override
    public String toString() {
        return "AlbumEntidad{" + "id=" + id + ", nombre=" + nombre + ", fechaLanzamiento=" + fechaLanzamiento + ", generoMusical=" + generoMusical + ", imagenPortada=" + imagenPortada + ", idArtista=" + idArtista + ", canciones=" + canciones + '}';
    }

}
