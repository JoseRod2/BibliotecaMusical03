package Daos.Interfaces;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */


import Entidades.FavoritoEntidad;
import Entidades.TipoFavorito;
import Entidades.UsuarioEntidad;
import exception.PersistenciaException;

/**
 *
 * @author LABCISCO-PC183
 */
import org.bson.types.ObjectId;


public interface IUsuarioDAO {

    UsuarioEntidad guardar(UsuarioEntidad usuario) throws PersistenciaException;

    void actualizarPerfil(ObjectId id, String nombreUsuario, String correo, String imagenPerfil) throws PersistenciaException;

    UsuarioEntidad buscarPorId(ObjectId id) throws PersistenciaException;

    UsuarioEntidad buscarPorCorreo(String correo) throws PersistenciaException;

    UsuarioEntidad buscarPorNombreUsuario(String nombreUsuario) throws PersistenciaException;

    void agregarFavorito(ObjectId idUsuario, FavoritoEntidad favorito) throws PersistenciaException;

    void eliminarFavorito(ObjectId idUsuario, ObjectId idReferencia, TipoFavorito tipo) throws PersistenciaException;

    void agregarGeneroExcluidoYLimpiarFavoritos(ObjectId idUsuario, String genero) throws PersistenciaException;

    void eliminarGeneroExcluido(ObjectId idUsuario, String genero) throws PersistenciaException;
}