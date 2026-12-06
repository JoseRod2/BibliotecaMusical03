package Negocio;

import Conexion.ConexionBD;
import DTO.CancionDetalleDTO;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Entidades.AlbumEntidad;
import Entidades.ArtistaEntidad;
import Entidades.CancionEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.ICancionNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;

/**
 *
 * @author Pirown
 */
public class CancionNegocio implements ICancionNegocio {

    private final IAlbumDAO albumDAO;
    private final IArtistaDAO artistaDAO;
    private final RestriccionGeneros restriccion = new RestriccionGeneros();
    Validador val = new Validador();

    public CancionNegocio() {
        this.albumDAO = new AlbumDAO(new ConexionBD());
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
    }

    @Override
    public List<CancionDetalleDTO> obtenerTodas(String idUsuario) throws NegocioException {
        List<String> excluidos = restriccion.obtener(idUsuario);
        try {
            return aDetalles(albumDAO.filtrar(null, null, null, null, excluidos), null);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener la lista de canciones por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<CancionDetalleDTO> buscarPorNombre(String texto, String idUsuario) throws NegocioException {
        if (val.vacioANulo(texto) == null) {
            throw new NegocioException("Escribe un nombre para buscar.");
        }
        List<String> excluidos = restriccion.obtener(idUsuario);
        try {
            return aDetalles(albumDAO.buscarPorNombreCancion(texto.trim(), excluidos), texto.trim().toLowerCase());
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar las canciones por: " + e.getMessage(), e);
        }
    }

    private List<CancionDetalleDTO> aDetalles(List<AlbumEntidad> albumes, String filtro) throws PersistenciaException {
        Map<ObjectId, String> artistas = new HashMap<>();
        List<CancionDetalleDTO> lista = new ArrayList<>();
        for (AlbumEntidad a : albumes) {
            String nombreArtista = nombreArtista(a.getIdArtista(), artistas);
            for (CancionEntidad c : a.getCanciones()) {
                if (filtro != null && !c.getNombre().toLowerCase().contains(filtro)) {
                    continue;
                }
                lista.add(new CancionDetalleDTO(
                        c.getId().toHexString(),
                        c.getNombre(),
                        c.getDuracion(),
                        a.getId().toHexString(),
                        a.getNombre(),
                        a.getImagenPortada(),
                        a.getGeneroMusical(),
                        a.getIdArtista().toHexString(),
                        nombreArtista));
            }
        }
        return lista;
    }

    private String nombreArtista(ObjectId id, Map<ObjectId, String> cache) throws PersistenciaException {
        if (!cache.containsKey(id)) {
            ArtistaEntidad artista = artistaDAO.buscarPorId(id);
            cache.put(id, artista == null ? null : artista.getNombre());
        }
        return cache.get(id);
    }

}