/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author LABCISCO-PC183
 */
public class CancionDetalleDTO {

    private String id;
    private String nombre;
    private Integer duracion;
    private String idAlbum;
    private String nombreAlbum;
    private String imagenPortada;
    private String generoMusical;
    private String idArtista;
    private String nombreArtista;

    public CancionDetalleDTO() {
    }

    public CancionDetalleDTO(String id, String nombre, Integer duracion, String idAlbum, String nombreAlbum,
            String imagenPortada, String generoMusical, String idArtista, String nombreArtista) {
        this.id = id;
        this.nombre = nombre;
        this.duracion = duracion;
        this.idAlbum = idAlbum;
        this.nombreAlbum = nombreAlbum;
        this.imagenPortada = imagenPortada;
        this.generoMusical = generoMusical;
        this.idArtista = idArtista;
        this.nombreArtista = nombreArtista;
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

    public String getIdAlbum() {
        return idAlbum;
    }

    public void setIdAlbum(String idAlbum) {
        this.idAlbum = idAlbum;
    }

    public String getNombreAlbum() {
        return nombreAlbum;
    }

    public void setNombreAlbum(String nombreAlbum) {
        this.nombreAlbum = nombreAlbum;
    }

    public String getImagenPortada() {
        return imagenPortada;
    }

    public void setImagenPortada(String imagenPortada) {
        this.imagenPortada = imagenPortada;
    }

    public String getGeneroMusical() {
        return generoMusical;
    }

    public void setGeneroMusical(String generoMusical) {
        this.generoMusical = generoMusical;
    }

    public String getIdArtista() {
        return idArtista;
    }

    public void setIdArtista(String idArtista) {
        this.idArtista = idArtista;
    }

    public String getNombreArtista() {
        return nombreArtista;
    }

    public void setNombreArtista(String nombreArtista) {
        this.nombreArtista = nombreArtista;
    }

    @Override
    public String toString() {
        return "CancionDetalleDTO{" + "id=" + id + ", nombre=" + nombre + ", duracion=" + duracion + ", idAlbum=" + idAlbum + ", nombreAlbum=" + nombreAlbum + ", imagenPortada=" + imagenPortada + ", generoMusical=" + generoMusical + ", idArtista=" + idArtista + ", nombreArtista=" + nombreArtista + '}';
    }

}
