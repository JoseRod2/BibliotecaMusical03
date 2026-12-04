/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Entidades;


import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class CancionEntidad {

    private ObjectId id;
    private String nombre;
    private Integer duracion;

    public CancionEntidad() {
    }

    public CancionEntidad(String nombre, Integer duracion) {
        this.id = new ObjectId();
        this.nombre = nombre;
        this.duracion = duracion;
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

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    @Override
    public String toString() {
        return "CancionEntidad{" + "id=" + id + ", nombre=" + nombre + ", duracion=" + duracion + '}';
    }

}
