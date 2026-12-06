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
import com.mongodb.client.model.Sorts;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import org.bson.conversions.Bson;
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

    private Bson coincidencia(String campo, String texto) {
        return Filters.regex(campo, Pattern.quote(texto.trim()), "i");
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
    public List<ArtistaEntidad> buscarPorNombre(String nombre) throws PersistenciaException {
        try {
            return getColeccion().find(coincidencia("nombre", nombre))
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los artistas por nombre.", e);
        }
    }

    @Override
    public List<ArtistaEntidad> buscarPorGenero(String generoMusical) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("generoMusical", generoMusical))
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los artistas por genero.", e);
        }
    }

    @Override
    public List<ArtistaEntidad> buscarPorTexto(String texto) throws PersistenciaException {
        try {
            Bson filtro = Filters.or(coincidencia("nombre", texto), coincidencia("generoMusical", texto));
            return getColeccion().find(filtro)
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los artistas.", e);
        }
    }

    @Override
    public List<ArtistaEntidad> obtenerTodos() throws PersistenciaException {
        try {
            return getColeccion().find()
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar la lista de artistas.", e);
        }
    }

    @Override
    public List<String> obtenerGeneros() throws PersistenciaException {
        try {
            List<String> generos = getColeccion().distinct("generoMusical", String.class).into(new ArrayList<>());
            generos.removeIf(g -> g == null || g.isBlank());
            Collections.sort(generos);
            return generos;
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los generos de los artistas.", e);
        }
    }

}
