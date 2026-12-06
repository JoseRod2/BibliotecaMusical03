/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.CancionDetalleDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */

public interface ICancionNegocio {

    List<CancionDetalleDTO> obtenerTodas(String idUsuario) throws NegocioException;

    List<CancionDetalleDTO> buscarPorNombre(String texto, String idUsuario) throws NegocioException;

}
