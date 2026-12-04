/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio;

import Conexion.ConexionBD;
import DTO.AlbumDTO;
import DTO.CancionDTO;
import DTO.Crear.CrearAlbumDTO;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Entidades.AlbumEntidad;
import Entidades.CancionEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.IAlbumNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class AlbumNegocio implements IAlbumNegocio {

    private final IAlbumDAO albumDAO;
    private final IArtistaDAO artistaDAO;
    Validador val = new Validador();

    public AlbumNegocio() {
        this.albumDAO = new AlbumDAO(new ConexionBD());
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
    }

    @Override
    public AlbumDTO registrar(CrearAlbumDTO dto) throws NegocioException {
        if (dto == null) {
            throw new NegocioException("No se recibieron los datos del album.");
        }
        validar(dto.getNombre(), dto.getFechaLanzamiento(), dto.getGeneroMusical());
        ObjectId idArtista = aObjectId(dto.getIdArtista(), "El id del artista es invalido.");
        List<CancionEntidad> canciones = convertirCanciones(dto.getCanciones());

        try {
            if (artistaDAO.buscarPorId(idArtista) == null) {
                throw new NegocioException("El artista del album no existe.");
            }
            AlbumEntidad entidad = new AlbumEntidad(
                    dto.getNombre().trim(),
                    val.textoAFecha(dto.getFechaLanzamiento()),
                    dto.getGeneroMusical().trim(),
                    val.vacioANulo(dto.getImagenPortada()),
                    idArtista,
                    canciones);
            return EntidadADTO(albumDAO.guardar(entidad));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo registrar el album. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public AlbumDTO actualizar(AlbumDTO dto) throws NegocioException {
        if (dto == null || dto.getId() == null) {
            throw new NegocioException("Falta el id del album a actualizar.");
        }
        ObjectId id = aObjectId(dto.getId(), "El id del album es invalido.");
        validar(dto.getNombre(), dto.getFechaLanzamiento(), dto.getGeneroMusical());
        ObjectId idArtista = aObjectId(dto.getIdArtista(), "El id del artista es invalido.");
        List<CancionEntidad> canciones = convertirCanciones(dto.getCanciones());

        try {
            AlbumEntidad existente = albumDAO.buscarPorId(id);
            if (existente == null) {
                throw new NegocioException("El album que intentas actualizar no existe.");
            }
            if (artistaDAO.buscarPorId(idArtista) == null) {
                throw new NegocioException("El artista del album no existe.");
            }
            existente.setNombre(dto.getNombre().trim());
            existente.setFechaLanzamiento(val.textoAFecha(dto.getFechaLanzamiento()));
            existente.setGeneroMusical(dto.getGeneroMusical().trim());
            existente.setImagenPortada(val.vacioANulo(dto.getImagenPortada()));
            existente.setIdArtista(idArtista);
            existente.setCanciones(canciones);
            return EntidadADTO(albumDAO.actualizar(existente));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo actualizar el album por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del album a eliminar.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            if (albumDAO.buscarPorId(oid) == null) {
                throw new NegocioException("El album que intentas eliminar no existe.");
            }
            albumDAO.eliminar(oid);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el album por: " + e.getMessage(), e);
        }
    }

    @Override
    public AlbumDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del album.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            AlbumEntidad entidad = albumDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el album.");
            }
            return EntidadADTO(entidad);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el album por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AlbumDTO> buscarPorArtista(String idArtista) throws NegocioException {
        ObjectId oid = aObjectId(idArtista, "El id del artista es invalido.");
        try {
            List<AlbumDTO> lista = new ArrayList<>();
            for (AlbumEntidad e : albumDAO.buscarPorArtista(oid)) {
                lista.add(EntidadADTO(e));
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los albumes por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AlbumDTO> buscarPorGenero(String generoMusical) throws NegocioException {
        if (!val.validarGenero(generoMusical)) {
            throw new NegocioException("El genero musical es invalido.");
        }
        try {
            List<AlbumDTO> lista = new ArrayList<>();
            for (AlbumEntidad e : albumDAO.buscarPorGenero(generoMusical.trim())) {
                lista.add(EntidadADTO(e));
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los albumes por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AlbumDTO> obtenerTodos() throws NegocioException {
        try {
            List<AlbumDTO> lista = new ArrayList<>();
            for (AlbumEntidad e : albumDAO.obtenerTodos()) {
                lista.add(EntidadADTO(e));
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener la lista de albumes por: " + e.getMessage(), e);
        }
    }

    private void validar(String nombre, String fechaLanzamiento, String generoMusical) throws NegocioException {
        if (!val.validarNombreMusical(nombre)) {
            throw new NegocioException("El nombre del album es invalido.");
        }
        if (!val.validarFormatoFecha(fechaLanzamiento)) {
            throw new NegocioException("La fecha de lanzamiento es invalida.");
        }
        if (!val.validarGenero(generoMusical)) {
            throw new NegocioException("El genero musical es invalido.");
        }
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private List<CancionEntidad> convertirCanciones(List<CancionDTO> canciones) throws NegocioException {
        if (canciones == null || canciones.isEmpty()) {
            throw new NegocioException("Un album debe tener al menos una cancion.");
        }
        List<CancionEntidad> lista = new ArrayList<>();
        for (CancionDTO c : canciones) {
            if (c == null) {
                throw new NegocioException("Hay una cancion sin datos.");
            }
            if (!val.validarNombreMusical(c.getNombre())) {
                throw new NegocioException("El nombre de la cancion \"" + c.getNombre() + "\" es invalido.");
            }
            if (c.getDuracion() == null || c.getDuracion() <= 0) {
                throw new NegocioException("La duracion de la cancion " + c.getNombre() + " es invalida.");
            }
            CancionEntidad cancion = new CancionEntidad(c.getNombre().trim(), c.getDuracion());
            if (val.validarObjectId(c.getId())) {
                cancion.setId(new ObjectId(c.getId().trim()));
            }
            lista.add(cancion);
        }
        return lista;
    }

    private AlbumDTO EntidadADTO(AlbumEntidad e) {
        List<CancionDTO> canciones = new ArrayList<>();
        if (e.getCanciones() != null) {
            for (CancionEntidad c : e.getCanciones()) {
                canciones.add(new CancionDTO(c.getId().toHexString(), c.getNombre(), c.getDuracion()));
            }
        }
        return new AlbumDTO(
                e.getId().toHexString(),
                e.getNombre(),
                val.fechaATexto(e.getFechaLanzamiento()),
                e.getGeneroMusical(),
                e.getImagenPortada(),
                e.getIdArtista().toHexString(),
                canciones);
    }

}
