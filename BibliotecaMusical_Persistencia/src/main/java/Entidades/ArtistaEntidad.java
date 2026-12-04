package Entidades;

import org.bson.codecs.pojo.annotations.BsonDiscriminator;
import org.bson.types.ObjectId;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
/**
 *
 * @author LABCISCO-PC183
 */

@BsonDiscriminator
public class ArtistaEntidad {

    private ObjectId id;
    private String nombre;
    private String imagen;
    private String generoMusical;
    private TipoArtista tipo;

    public ArtistaEntidad() {
    }

    public ArtistaEntidad(String nombre, String imagen, String generoMusical, TipoArtista tipo) {
        this.nombre = nombre;
        this.imagen = imagen;
        this.generoMusical = generoMusical;
        this.tipo = tipo;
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

    public TipoArtista getTipo() {
        return tipo;
    }

    public void setTipo(TipoArtista tipo) {
        this.tipo = tipo;
    }

    @Override
    public String toString() {
        return "ArtistaEntidad{" + "id=" + id + ", nombre=" + nombre + ", imagen=" + imagen + ", generoMusical=" + generoMusical + ", tipo=" + tipo + '}';
    }

}
