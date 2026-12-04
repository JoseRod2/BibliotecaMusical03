/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.AlbumDTO;
import DTO.Crear.CrearAlbumDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IAlbumNegocio {

    AlbumDTO registrar(CrearAlbumDTO dto) throws NegocioException;

    AlbumDTO actualizar(AlbumDTO dto) throws NegocioException;

    void eliminar(String id) throws NegocioException;

    AlbumDTO buscarPorId(String id) throws NegocioException;

    List<AlbumDTO> buscarPorArtista(String idArtista) throws NegocioException;

    List<AlbumDTO> buscarPorGenero(String generoMusical) throws NegocioException;

    List<AlbumDTO> obtenerTodos() throws NegocioException;

}
