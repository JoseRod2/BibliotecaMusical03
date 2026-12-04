package Daos.Interfaces;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import Entidades.FavoritoEntidad;
import Entidades.TipoFavorito;
import Entidades.UsuarioEntidad;
import exception.PersistenciaException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
import org.bson.types.ObjectId;

public interface IUsuarioDAO {

    UsuarioEntidad guardar(UsuarioEntidad usuario) throws PersistenciaException;

    UsuarioEntidad actualizar(UsuarioEntidad usuario) throws PersistenciaException;

    void eliminar(ObjectId id) throws PersistenciaException;

    UsuarioEntidad buscarPorId(ObjectId id) throws PersistenciaException;

    UsuarioEntidad buscarPorCorreo(String correo) throws PersistenciaException;

    UsuarioEntidad buscarPorNombreUsuario(String nombreUsuario) throws PersistenciaException;

    List<UsuarioEntidad> obtenerTodos() throws PersistenciaException;

    void agregarFavorito(ObjectId idUsuario, FavoritoEntidad favorito) throws PersistenciaException;

    void eliminarFavorito(ObjectId idUsuario, ObjectId idReferencia, TipoFavorito tipo) throws PersistenciaException;
}
