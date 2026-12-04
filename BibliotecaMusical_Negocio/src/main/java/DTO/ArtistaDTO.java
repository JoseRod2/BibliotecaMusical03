/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public class ArtistaDTO {

    private String id;
    private String nombre;
    private String imagen;
    private String generoMusical;
    private String tipo;
    private List<IntegranteDTO> integrantes = new ArrayList<>();

    public ArtistaDTO() {
    }

    public ArtistaDTO(String id, String nombre, String imagen, String generoMusical,
            String tipo, List<IntegranteDTO> integrantes) {
        this.id = id;
        this.nombre = nombre;
        this.imagen = imagen;
        this.generoMusical = generoMusical;
        this.tipo = tipo;
        this.integrantes = integrantes;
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

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public List<IntegranteDTO> getIntegrantes() {
        return integrantes;
    }

    public void setIntegrantes(List<IntegranteDTO> integrantes) {
        this.integrantes = integrantes;
    }

    @Override
    public String toString() {
        return "ArtistaDTO{" + "id=" + id + ", nombre=" + nombre + ", imagen=" + imagen + ", generoMusical=" + generoMusical + ", tipo=" + tipo + ", integrantes=" + integrantes + '}';
    }

}
