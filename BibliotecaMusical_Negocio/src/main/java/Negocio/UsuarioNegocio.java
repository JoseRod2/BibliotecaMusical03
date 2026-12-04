/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio;

import Conexion.ConexionBD;
import DTO.Crear.CrearUsuarioDTO;
import DTO.FavoritoDTO;
import DTO.UsuarioDTO;
import Daos.Interfaces.IUsuarioDAO;
import Daos.UsuarioDAO;
import Entidades.FavoritoEntidad;
import Entidades.TipoFavorito;
import Entidades.UsuarioEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.IUsuarioNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.types.ObjectId;
import org.mindrot.jbcrypt.BCrypt;

/**
 *
 * @author LABCISCO-PC183
 */

public class UsuarioNegocio implements IUsuarioNegocio {

    private static final String CREDENCIALES_INVALIDAS = "Correo o contrasena incorrectos.";

    private final IUsuarioDAO usuarioDAO;
    Validador val = new Validador();

    public UsuarioNegocio() {
        this.usuarioDAO = new UsuarioDAO(new ConexionBD());
    }

    @Override
    public UsuarioDTO registrar(CrearUsuarioDTO dto) throws NegocioException {
        if (dto == null) {
            throw new NegocioException("No se recibieron los datos del usuario.");
        }
        validar(dto.getNombreUsuario(), dto.getCorreo());
        if (!val.validarContrasena(dto.getContrasena())) {
            throw new NegocioException("La contrasena debe tener al menos 8 caracteres.");
        }
        List<String> generos = validarGeneros(dto.getGenerosExcluidos());

        String nombreUsuario = dto.getNombreUsuario().trim();
        String correo = dto.getCorreo().trim().toLowerCase();
        try {
            if (usuarioDAO.buscarPorNombreUsuario(nombreUsuario) != null) {
                throw new NegocioException("Ya existe un usuario con ese nombre de usuario.");
            }
            if (usuarioDAO.buscarPorCorreo(correo) != null) {
                throw new NegocioException("Ya existe un usuario con ese correo.");
            }
            String hash = BCrypt.hashpw(dto.getContrasena(), BCrypt.gensalt());
            UsuarioEntidad entidad = new UsuarioEntidad(nombreUsuario, correo, hash, val.vacioANulo(dto.getImagenPerfil()));
            entidad.setGenerosExcluidos(generos);
            return EntidadADTO(usuarioDAO.guardar(entidad));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo registrar el usuario. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public UsuarioDTO iniciarSesion(String correo, String contrasena) throws NegocioException {
        if (correo == null || correo.isBlank() || contrasena == null || contrasena.isEmpty()) {
            throw new NegocioException("Ingresa tu correo y tu contrasena.");
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorCorreo(correo.trim().toLowerCase());
            if (usuario == null || !contrasenaCorrecta(contrasena, usuario.getContrasena())) {
                throw new NegocioException(CREDENCIALES_INVALIDAS);
            }
            return EntidadADTO(usuario);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo iniciar sesion. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public UsuarioDTO actualizar(UsuarioDTO dto) throws NegocioException {
        if (dto == null || dto.getId() == null) {
            throw new NegocioException("Falta el id del usuario a actualizar.");
        }
        ObjectId id = aObjectId(dto.getId(), "El id del usuario es invalido.");
        validar(dto.getNombreUsuario(), dto.getCorreo());
        List<String> generos = validarGeneros(dto.getGenerosExcluidos());

        String nombreUsuario = dto.getNombreUsuario().trim();
        String correo = dto.getCorreo().trim().toLowerCase();
        try {
            UsuarioEntidad existente = usuarioDAO.buscarPorId(id);
            if (existente == null) {
                throw new NegocioException("El usuario que intentas actualizar no existe.");
            }
            UsuarioEntidad otroNombre = usuarioDAO.buscarPorNombreUsuario(nombreUsuario);
            if (otroNombre != null && !otroNombre.getId().equals(id)) {
                throw new NegocioException("Ya existe un usuario con ese nombre de usuario.");
            }
            UsuarioEntidad otroCorreo = usuarioDAO.buscarPorCorreo(correo);
            if (otroCorreo != null && !otroCorreo.getId().equals(id)) {
                throw new NegocioException("Ya existe un usuario con ese correo.");
            }
            existente.setNombreUsuario(nombreUsuario);
            existente.setCorreo(correo);
            existente.setImagenPerfil(val.vacioANulo(dto.getImagenPerfil()));
            existente.setGenerosExcluidos(generos);
            return EntidadADTO(usuarioDAO.actualizar(existente));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo actualizar el usuario por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del usuario a eliminar.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            if (usuarioDAO.buscarPorId(oid) == null) {
                throw new NegocioException("El usuario que intentas eliminar no existe.");
            }
            usuarioDAO.eliminar(oid);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el usuario por: " + e.getMessage(), e);
        }
    }

    @Override
    public UsuarioDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del usuario.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            UsuarioEntidad entidad = usuarioDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el usuario.");
            }
            return EntidadADTO(entidad);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el usuario por: " + e.getMessage(), e);
        }
    }

    @Override
    public void agregarFavorito(String idUsuario, FavoritoDTO dto) throws NegocioException {
        if (idUsuario == null || dto == null) {
            throw new NegocioException("No se recibieron los datos del favorito.");
        }
        ObjectId oidUsuario = aObjectId(idUsuario, "El id del usuario es invalido.");
        ObjectId oidReferencia = aObjectId(dto.getIdReferencia(), "El id del elemento favorito es invalido.");
        TipoFavorito tipo = aTipoFavorito(dto.getTipo());
        if (!val.validarGenero(dto.getGenero())) {
            throw new NegocioException("El genero del favorito es invalido.");
        }
        try {
            UsuarioEntidad usuario = usuarioDAO.buscarPorId(oidUsuario);
            if (usuario == null) {
                throw new NegocioException("El usuario no existe.");
            }
            for (FavoritoEntidad f : usuario.getFavoritos()) {
                if (f.getIdReferencia().equals(oidReferencia) && f.getTipo() == tipo) {
                    throw new NegocioException("El elemento ya esta en tus favoritos.");
                }
            }
            usuarioDAO.agregarFavorito(oidUsuario, new FavoritoEntidad(oidReferencia, tipo, dto.getGenero().trim(), new Date()));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo agregar el favorito por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException {
        ObjectId oidUsuario = aObjectId(idUsuario, "El id del usuario es invalido.");
        ObjectId oidReferencia = aObjectId(idReferencia, "El id del elemento favorito es invalido.");
        TipoFavorito tipoFavorito = aTipoFavorito(tipo);
        try {
            if (usuarioDAO.buscarPorId(oidUsuario) == null) {
                throw new NegocioException("El usuario no existe.");
            }
            usuarioDAO.eliminarFavorito(oidUsuario, oidReferencia, tipoFavorito);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el favorito por: " + e.getMessage(), e);
        }
    }

    private void validar(String nombreUsuario, String correo) throws NegocioException {
        if (!val.validarNombreUsuario(nombreUsuario)) {
            throw new NegocioException("El nombre de usuario es invalido.");
        }
        if (!val.validarCorreo(correo)) {
            throw new NegocioException("El correo es invalido.");
        }
    }

    private List<String> validarGeneros(List<String> generos) throws NegocioException {
        List<String> resultado = new ArrayList<>();
        if (generos == null) {
            return resultado;
        }
        for (String g : generos) {
            if (!val.validarGenero(g)) {
                throw new NegocioException("El genero excluido \"" + g + "\" es invalido.");
            }
            String limpio = g.trim();
            if (!resultado.contains(limpio)) {
                resultado.add(limpio);
            }
        }
        return resultado;
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private TipoFavorito aTipoFavorito(String tipo) throws NegocioException {
        try {
            return TipoFavorito.valueOf(tipo.trim().toUpperCase());
        } catch (Exception e) {
            throw new NegocioException("El tipo de favorito es invalido.");
        }
    }

    private boolean contrasenaCorrecta(String contrasena, String hashGuardado) {
        try {
            return hashGuardado != null && BCrypt.checkpw(contrasena, hashGuardado);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private UsuarioDTO EntidadADTO(UsuarioEntidad e) {
        List<FavoritoDTO> favoritos = new ArrayList<>();
        if (e.getFavoritos() != null) {
            for (FavoritoEntidad f : e.getFavoritos()) {
                favoritos.add(new FavoritoDTO(
                        f.getIdReferencia().toHexString(),
                        f.getTipo().name(),
                        f.getGenero(),
                        val.fechaATexto(f.getFechaAgregacion())));
            }
        }
        List<String> generos = e.getGenerosExcluidos() == null ? new ArrayList<>() : new ArrayList<>(e.getGenerosExcluidos());
        return new UsuarioDTO(
                e.getId().toHexString(),
                e.getNombreUsuario(),
                e.getCorreo(),
                e.getImagenPerfil(),
                generos,
                favoritos);
    }

}
