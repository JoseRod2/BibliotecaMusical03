/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.Crear.CrearUsuarioDTO;
import DTO.FavoritoDetalleDTO;
import DTO.FiltroFavoritoDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IUsuarioNegocio {

    UsuarioDTO registrar(CrearUsuarioDTO dto) throws NegocioException;

    UsuarioDTO iniciarSesion(String nombreUsuario, String contrasena) throws NegocioException;

    UsuarioDTO actualizar(UsuarioDTO dto) throws NegocioException;

    UsuarioDTO buscarPorId(String id) throws NegocioException;

    void agregarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException;

    void eliminarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException;

    List<FavoritoDetalleDTO> consultarFavoritos(String idUsuario, FiltroFavoritoDTO filtro) throws NegocioException;

    List<FavoritoDetalleDTO> obtenerFavoritosAfectados(String idUsuario, String genero) throws NegocioException;

    void agregarGeneroExcluido(String idUsuario, String genero) throws NegocioException;

    void eliminarGeneroExcluido(String idUsuario, String genero) throws NegocioException;

}
