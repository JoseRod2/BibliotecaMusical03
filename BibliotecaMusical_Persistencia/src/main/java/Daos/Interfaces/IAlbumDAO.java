package Daos.Interfaces;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import Entidades.AlbumEntidad;
import exception.PersistenciaException;
import java.util.Date;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IAlbumDAO {

    AlbumEntidad buscarPorId(ObjectId id) throws PersistenciaException;

    AlbumEntidad buscarPorIdCancion(ObjectId idCancion) throws PersistenciaException;

    List<AlbumEntidad> buscarPorArtista(ObjectId idArtista, List<String> generosExcluidos) throws PersistenciaException;

    List<AlbumEntidad> filtrar(String nombre, String generoMusical, Date desde, Date hasta, List<String> generosExcluidos) throws PersistenciaException;

    List<AlbumEntidad> buscarPorTexto(String texto, List<String> generosExcluidos) throws PersistenciaException;

    List<AlbumEntidad> buscarPorNombreCancion(String texto, List<String> generosExcluidos) throws PersistenciaException;

    List<String> obtenerGeneros() throws PersistenciaException;
}
