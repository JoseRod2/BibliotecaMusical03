/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.ResultadoBusquedaDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IBusquedaNegocio {

    List<ResultadoBusquedaDTO> buscar(String texto, String tipo, String idUsuario) throws NegocioException;

}
