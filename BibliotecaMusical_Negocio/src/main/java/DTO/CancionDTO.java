/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class CancionDTO {

    private String id;
    private String nombre;
    private Integer duracion;

    public CancionDTO() {
    }

    public CancionDTO(String id, String nombre, Integer duracion) {
        this.id = id;
        this.nombre = nombre;
        this.duracion = duracion;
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

    public Integer getDuracion() {
        return duracion;
    }

    public void setDuracion(Integer duracion) {
        this.duracion = duracion;
    }

    @Override
    public String toString() {
        return "CancionDTO{" + "id=" + id + ", nombre=" + nombre + ", duracion=" + duracion + '}';
    }

}
