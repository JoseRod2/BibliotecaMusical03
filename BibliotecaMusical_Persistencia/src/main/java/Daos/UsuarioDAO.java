/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Daos;

import Conexion.IConexionBD;
import Daos.Interfaces.IUsuarioDAO;
import Entidades.FavoritoEntidad;
import Entidades.TipoFavorito;
import Entidades.UsuarioEntidad;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import com.mongodb.client.model.Updates;
import exception.PersistenciaException;
import org.bson.Document;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class UsuarioDAO implements IUsuarioDAO {

    private static final String COLECCION = "usuarios";

    private final IConexionBD conexion;

    public UsuarioDAO(IConexionBD conexion) {
        this.conexion = conexion;
    }

    private MongoCollection<UsuarioEntidad> getColeccion() {
        MongoDatabase bd = conexion.crearConexion();
        return bd.getCollection(COLECCION, UsuarioEntidad.class);
    }

    @Override
    public UsuarioEntidad guardar(UsuarioEntidad usuario) throws PersistenciaException {
        try {
            getColeccion().insertOne(usuario);
            return usuario;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo guardar el usuario en la base de datos.", e);
        }
    }

    @Override
    public void actualizarPerfil(ObjectId id, String nombreUsuario, String correo, String imagenPerfil) throws PersistenciaException {
        try {
            getColeccion().updateOne(Filters.eq("_id", id), Updates.combine(
                    Updates.set("nombreUsuario", nombreUsuario),
                    Updates.set("correo", correo),
                    Updates.set("imagenPerfil", imagenPerfil)));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo actualizar el perfil del usuario.", e);
        }
    }

    @Override
    public UsuarioEntidad buscarPorId(ObjectId id) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("_id", id)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar el usuario.", e);
        }
    }

    @Override
    public UsuarioEntidad buscarPorCorreo(String correo) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("correo", correo)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar el usuario por correo.", e);
        }
    }

    @Override
    public UsuarioEntidad buscarPorNombreUsuario(String nombreUsuario) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("nombreUsuario", nombreUsuario)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar el usuario por nombre de usuario.", e);
        }
    }

    @Override
    public void agregarFavorito(ObjectId idUsuario, FavoritoEntidad favorito) throws PersistenciaException {
        try {
            getColeccion().updateOne(Filters.eq("_id", idUsuario), Updates.push("favoritos", favorito));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo agregar el favorito.", e);
        }
    }

    @Override
    public void eliminarFavorito(ObjectId idUsuario, ObjectId idReferencia, TipoFavorito tipo) throws PersistenciaException {
        try {
            Document condicion = new Document("idReferencia", idReferencia).append("tipo", tipo.name());
            getColeccion().updateOne(Filters.eq("_id", idUsuario), Updates.pull("favoritos", condicion));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo eliminar el favorito.", e);
        }
    }

    @Override
    public void agregarGeneroExcluidoYLimpiarFavoritos(ObjectId idUsuario, String genero) throws PersistenciaException {
        try {
            getColeccion().updateOne(Filters.eq("_id", idUsuario), Updates.combine(
                    Updates.addToSet("generosExcluidos", genero),
                    Updates.pull("favoritos", new Document("genero", genero))));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo agregar el genero excluido.", e);
        }
    }

    @Override
    public void eliminarGeneroExcluido(ObjectId idUsuario, String genero) throws PersistenciaException {
        try {
            getColeccion().updateOne(Filters.eq("_id", idUsuario), Updates.pull("generosExcluidos", genero));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo eliminar el genero excluido.", e);
        }
    }

}
