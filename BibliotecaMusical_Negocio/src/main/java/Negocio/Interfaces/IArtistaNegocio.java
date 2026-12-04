/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio.Interfaces;

import DTO.ArtistaDTO;
import DTO.Crear.CrearArtistaDTO;
import Exception.NegocioException;
import java.util.List;

/**
 *
 * @author LABCISCO-PC183
 */

public interface IArtistaNegocio {

    ArtistaDTO registrar(CrearArtistaDTO dto) throws NegocioException;

    ArtistaDTO actualizar(ArtistaDTO dto) throws NegocioException;

    void eliminar(String id) throws NegocioException;

    ArtistaDTO buscarPorId(String id) throws NegocioException;

    List<ArtistaDTO> buscarPorGenero(String generoMusical) throws NegocioException;

    List<ArtistaDTO> obtenerTodos() throws NegocioException;

}
