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
import com.mongodb.client.model.Sorts;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.regex.Pattern;
import org.bson.Document;
import org.bson.conversions.Bson;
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

    private Bson coincidencia(String campo, String texto) {
        return Filters.regex(campo, Pattern.quote(texto.trim()), "i");
    }

    private void agregarExclusion(List<Bson> filtros, List<String> generosExcluidos) {
        if (generosExcluidos != null && !generosExcluidos.isEmpty()) {
            filtros.add(Filters.nin("generoMusical", generosExcluidos));
        }
    }

    private Bson combinar(List<Bson> filtros) {
        if (filtros.isEmpty()) {
            return new Document();
        }
        return Filters.and(filtros);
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
    public AlbumEntidad buscarPorIdCancion(ObjectId idCancion) throws PersistenciaException {
        try {
            return getColeccion().find(Filters.eq("canciones._id", idCancion)).first();
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar la cancion.", e);
        }
    }

    @Override
    public List<AlbumEntidad> buscarPorArtista(ObjectId idArtista, List<String> generosExcluidos) throws PersistenciaException {
        try {
            List<Bson> filtros = new ArrayList<>();
            filtros.add(Filters.eq("idArtista", idArtista));
            agregarExclusion(filtros, generosExcluidos);
            return getColeccion().find(combinar(filtros))
                    .sort(Sorts.ascending("fechaLanzamiento"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los albumes del artista.", e);
        }
    }

    @Override
    public List<AlbumEntidad> filtrar(String nombre, String generoMusical, Date desde, Date hasta, List<String> generosExcluidos) throws PersistenciaException {
        try {
            List<Bson> filtros = new ArrayList<>();
            if (nombre != null && !nombre.isBlank()) {
                filtros.add(coincidencia("nombre", nombre));
            }
            if (generoMusical != null && !generoMusical.isBlank()) {
                filtros.add(Filters.eq("generoMusical", generoMusical.trim()));
            }
            if (desde != null) {
                filtros.add(Filters.gte("fechaLanzamiento", desde));
            }
            if (hasta != null) {
                filtros.add(Filters.lte("fechaLanzamiento", hasta));
            }
            agregarExclusion(filtros, generosExcluidos);
            return getColeccion().find(combinar(filtros))
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar la lista de albumes.", e);
        }
    }

    @Override
    public List<AlbumEntidad> buscarPorTexto(String texto, List<String> generosExcluidos) throws PersistenciaException {
        try {
            List<Bson> filtros = new ArrayList<>();
            filtros.add(Filters.or(coincidencia("nombre", texto), coincidencia("generoMusical", texto)));
            agregarExclusion(filtros, generosExcluidos);
            return getColeccion().find(combinar(filtros))
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar los albumes.", e);
        }
    }

    @Override
    public List<AlbumEntidad> buscarPorNombreCancion(String texto, List<String> generosExcluidos) throws PersistenciaException {
        try {
            List<Bson> filtros = new ArrayList<>();
            filtros.add(coincidencia("canciones.nombre", texto));
            agregarExclusion(filtros, generosExcluidos);
            return getColeccion().find(combinar(filtros))
                    .sort(Sorts.ascending("nombre"))
                    .into(new ArrayList<>());
        } catch (Exception e) {
            throw new PersistenciaException("No se pudo consultar las canciones.", e);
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
            throw new PersistenciaException("No se pudo consultar los generos de los albumes.", e);
        }
    }

}
