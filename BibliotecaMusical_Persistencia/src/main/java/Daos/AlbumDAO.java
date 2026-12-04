/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Daos;

import Conexion.IConexionBD;
import Daos.Interfaces.IAlbumDAO;
import Entidades.AlbumEntidad;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import com.mongodb.client.model.Filters;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class AlbumDAO implements IAlbumDAO {

    private static final String COLECCION = "albumes";

    private final IConexionBD conexion;

    public AlbumDAO(IConexionBD conexion) {
        this.conexion = conexion;
    }

    private MongoCollection<AlbumEntidad> getColeccion() {
        MongoDatabase bd = conexion.crearConexion();
        return bd.getCollection(COLECCION, AlbumEntidad.class);
    }

    @Override
    public AlbumEntidad guardar(AlbumEntidad album) throws PersistenciaException {
        try {
            getColeccion().insertOne(album);
            return album;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo guardar el album en la base de datos.", e);
        }
    }

    @Override
    public AlbumEntidad actualizar(AlbumEntidad album) throws PersistenciaException {
        try {
            getColeccion().replaceOne(Filters.eq("_id", album.getId()), album);
            return album;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo actualizar el album.", e);
        }
    }

    @Override
    public void eliminar(ObjectId id) throws PersistenciaException {
        try {
            getColeccion().deleteOne(Filters.eq("_id", id));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo eliminar el album.", e);
        }
    }

    @Override
    public AlbumEntidad buscarPorId(ObjectId id) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("_id", id)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar el album.", e);
        }
    }

    @Override
    public List<AlbumEntidad> buscarPorArtista(ObjectId idArtista) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("idArtista", idArtista)).into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los albumes del artista.", e);
        }
    }

    @Override
    public List<AlbumEntidad> buscarPorGenero(String generoMusical) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("generoMusical", generoMusical)).into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los albumes por genero.", e);
        }
    }

    @Override
    public List<AlbumEntidad> obtenerTodos() throws PersistenciaException {
        try {
            return getColeccion().find().into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar la lista de albumes.", e);
        }
    }

}
