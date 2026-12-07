package Negocio;

import Conexion.ConexionBD;
import DTO.AlbumDTO;
import DTO.CancionDTO;
import DTO.FiltroAlbumDTO;
import Daos.AlbumDAO;
import Daos.Interfaces.IAlbumDAO;
import Entidades.AlbumEntidad;
import Entidades.CancionEntidad;
import Exception.NegocioException;
import Negocio.Interfaces.IAlbumNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.bson.types.ObjectId;

/**
 *
- @author LABCISCO-PC183
 */
public class AlbumNegocio implements IAlbumNegocio {

    private final IAlbumDAO albumDAO;
    private final RestriccionGeneros restriccion = new RestriccionGeneros();
    Validador val = new Validador();

    public AlbumNegocio() {
        this.albumDAO = new AlbumDAO(new ConexionBD());
    }

    @Override
    public AlbumDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del album.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).");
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
    public List<AlbumDTO> buscarPorArtista(String idArtista, String idUsuario) throws NegocioException {
        ObjectId oid = aObjectId(idArtista, "El id del artista es invalido, debe tener 24 caracteres hexadecimales (numeros del 0 al 9 y letras de la a a la f).");
        List<String> excluidos = restriccion.obtener(idUsuario);
        try {
            return aLista(albumDAO.buscarPorArtista(oid, excluidos));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los albumes por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AlbumDTO> filtrar(FiltroAlbumDTO filtro, String idUsuario) throws NegocioException {
        String nombre = null;
        String genero = null;
        Date desde = null;
        Date hasta = null;
        if (filtro != null) {
            nombre = val.vacioANulo(filtro.getNombre());
            genero = val.normalizarGenero(filtro.getGeneroMusical());
            if (val.vacioANulo(filtro.getFechaDesde()) != null) {
                if (!val.validarFormatoFecha(filtro.getFechaDesde())) {
                    throw new NegocioException("La fecha inicial es invalida, debe tener el formato aaaa-mm-dd y ser una fecha real del calendario.");
                }
                desde = val.textoAFecha(filtro.getFechaDesde());
            }
            if (val.vacioANulo(filtro.getFechaHasta()) != null) {
                if (!val.validarFormatoFecha(filtro.getFechaHasta())) {
                    throw new NegocioException("La fecha final es invalida, debe tener el formato aaaa-mm-dd y ser una fecha real del calendario.");
                }
                hasta = val.finDelDia(filtro.getFechaHasta());
            }
            if (desde != null && hasta != null && desde.after(hasta)) {
                throw new NegocioException("La fecha inicial no puede ser posterior a la final.");
            }
        }
        List<String> excluidos = restriccion.obtener(idUsuario);
        try {
            return aLista(albumDAO.filtrar(nombre, genero, desde, hasta, excluidos));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los albumes por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<AlbumDTO> obtenerTodos(String idUsuario) throws NegocioException {
        return filtrar(null, idUsuario);
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private List<AlbumDTO> aLista(List<AlbumEntidad> entidades) {
        List<AlbumDTO> lista = new ArrayList<>();
        for (AlbumEntidad e : entidades) {
            lista.add(EntidadADTO(e));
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