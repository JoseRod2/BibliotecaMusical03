/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Daos;

import Conexion.IConexionBD;
import Daos.Interfaces.IArtistaDAO;
import Entidades.ArtistaEntidad;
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
public class ArtistaDAO implements IArtistaDAO {

    private static final String COLECCION = "artistas";

    private final IConexionBD conexion;

    public ArtistaDAO(IConexionBD conexion) {
        this.conexion = conexion;
    }

    private MongoCollection<ArtistaEntidad> getColeccion() {
        MongoDatabase bd = conexion.crearConexion();
        return bd.getCollection(COLECCION, ArtistaEntidad.class);
    }

    @Override
    public ArtistaEntidad guardar(ArtistaEntidad artista) throws PersistenciaException {
        try {
            getColeccion().insertOne(artista);
            return artista;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo guardar el artista en la base de datos.", e);
        }
    }

    @Override
    public ArtistaEntidad actualizar(ArtistaEntidad artista) throws PersistenciaException {
        try {
            getColeccion().replaceOne(Filters.eq("_id", artista.getId()), artista);
            return artista;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo actualizar el artista.", e);
        }
    }

    @Override
    public void eliminar(ObjectId id) throws PersistenciaException {
        try {
            getColeccion().deleteOne(Filters.eq("_id", id));
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo eliminar el artista.", e);
        }
    }

    @Override
    public ArtistaEntidad buscarPorId(ObjectId id) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("_id", id)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar el artista.", e);
        }
    }

    @Override
    public List<ArtistaEntidad> buscarPorGenero(String generoMusical) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("generoMusical", generoMusical)).into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los artistas por genero.", e);
        }
    }

    @Override
    public List<ArtistaEntidad> obtenerTodos() throws PersistenciaException {
        try {
            return getColeccion().find().into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar la lista de artistas.", e);
        }
    }

}
