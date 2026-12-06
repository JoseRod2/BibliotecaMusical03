/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.AlbumDTO;
import DTO.FiltroAlbumDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IAlbumNegocio {

    AlbumDTO buscarPorId(String id) throws NegocioException;

    List<AlbumDTO> buscarPorArtista(String idArtista, String idUsuario) throws NegocioException;

    List<AlbumDTO> filtrar(FiltroAlbumDTO filtro, String idUsuario) throws NegocioException;

    List<AlbumDTO> obtenerTodos(String idUsuario) throws NegocioException;

}
