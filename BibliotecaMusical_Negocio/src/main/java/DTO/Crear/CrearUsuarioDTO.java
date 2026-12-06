package DTO.Crear;

/**
 *
 * @author LABCISCO-PC183
 */
public class CrearUsuarioDTO {

    private String nombreUsuario;
    private String correo;
    private String contrasena;
    private String imagenPerfil;

    public CrearUsuarioDTO() {
    }

    public CrearUsuarioDTO(String nombreUsuario, String correo, String contrasena, String imagenPerfil) {
        this.nombreUsuario = nombreUsuario;
        this.correo = correo;
        this.contrasena = contrasena;
        this.imagenPerfil = imagenPerfil;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getImagenPerfil() {
        return imagenPerfil;
    }

    public void setImagenPerfil(String imagenPerfil) {
        this.imagenPerfil = imagenPerfil;
    }

    @Override
    public String toString() {
        return "CrearUsuarioDTO{" + "nombreUsuario=" + nombreUsuario + ", correo=" + correo + ", imagenPerfil=" + imagenPerfil + '}';
    }

}
