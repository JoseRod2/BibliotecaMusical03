package Daos.Interfaces;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import Entidades.AlbumEntidad;
import exception.PersistenciaException;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IAlbumDAO {

    AlbumEntidad guardar(AlbumEntidad album) throws PersistenciaException;

    AlbumEntidad actualizar(AlbumEntidad album) throws PersistenciaException;

    void eliminar(ObjectId id) throws PersistenciaException;

    AlbumEntidad buscarPorId(ObjectId id) throws PersistenciaException;

    List<AlbumEntidad> buscarPorArtista(ObjectId idArtista) throws PersistenciaException;

    List<AlbumEntidad> buscarPorGenero(String generoMusical) throws PersistenciaException;

    List<AlbumEntidad> obtenerTodos() throws PersistenciaException;
}
