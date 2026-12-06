/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.ArtistaDTO;
import DTO.IntegranteDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */
public interface IArtistaNegocio {

    ArtistaDTO buscarPorId(String id) throws NegocioException;

    List<ArtistaDTO> buscarPorNombre(String nombre) throws NegocioException;

    List<ArtistaDTO> buscarPorGenero(String generoMusical) throws NegocioException;

    List<ArtistaDTO> obtenerTodos() throws NegocioException;

    List<IntegranteDTO> obtenerIntegrantes(String idBanda, boolean incluirInactivos) throws NegocioException;

}
