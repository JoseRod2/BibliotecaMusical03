package Daos.Interfaces;

/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
import Entidades.ArtistaEntidad;
import exception.PersistenciaException;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IArtistaDAO {

    ArtistaEntidad buscarPorId(ObjectId id) throws PersistenciaException;

    List<ArtistaEntidad> buscarPorNombre(String nombre) throws PersistenciaException;

    List<ArtistaEntidad> buscarPorGenero(String generoMusical) throws PersistenciaException;

    List<ArtistaEntidad> buscarPorTexto(String texto) throws PersistenciaException;

    List<ArtistaEntidad> obtenerTodos() throws PersistenciaException;

    List<String> obtenerGeneros() throws PersistenciaException;
}
