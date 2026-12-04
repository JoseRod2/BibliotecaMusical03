/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.Crear.CrearUsuarioDTO;
import DTO.FavoritoDTO;
import DTO.UsuarioDTO;
import Exception.NegocioException;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IUsuarioNegocio {

    UsuarioDTO registrar(CrearUsuarioDTO dto) throws NegocioException;

    UsuarioDTO iniciarSesion(String correo, String contrasena) throws NegocioException;

    UsuarioDTO actualizar(UsuarioDTO dto) throws NegocioException;

    void eliminar(String id) throws NegocioException;

    UsuarioDTO buscarPorId(String id) throws NegocioException;

    void agregarFavorito(String idUsuario, FavoritoDTO dto) throws NegocioException;

    void eliminarFavorito(String idUsuario, String idReferencia, String tipo) throws NegocioException;

}
