/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Negocio;

import Conexion.ConexionBD;
import DTO.ArtistaDTO;
import DTO.Crear.CrearArtistaDTO;
import DTO.IntegranteDTO;
import Daos.AlbumDAO;
import Daos.ArtistaDAO;
import Daos.Interfaces.IAlbumDAO;
import Daos.Interfaces.IArtistaDAO;
import Entidades.ArtistaEntidad;
import Entidades.BandaEntidad;
import Entidades.IntegranteEntidad;
import Entidades.SolistaEntidad;
import Entidades.TipoArtista;
import Exception.NegocioException;
import Negocio.Interfaces.IArtistaNegocio;
import Validador.Validador;
import exception.PersistenciaException;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class ArtistaNegocio implements IArtistaNegocio {

    private final IArtistaDAO artistaDAO;
    private final IAlbumDAO albumDAO;
    Validador val = new Validador();

    public ArtistaNegocio() {
        this.artistaDAO = new ArtistaDAO(new ConexionBD());
        this.albumDAO = new AlbumDAO(new ConexionBD());
    }

    @Override
    public ArtistaDTO registrar(CrearArtistaDTO dto) throws NegocioException {
        if (dto == null) {
            throw new NegocioException("No se recibieron los datos del artista.");
        }
        validar(dto.getNombre(), dto.getGeneroMusical());
        TipoArtista tipo = aTipoArtista(dto.getTipo());

        ArtistaEntidad entidad;
        if (tipo == TipoArtista.SOLISTA) {
            entidad = new SolistaEntidad(
                    dto.getNombre().trim(),
                    val.vacioANulo(dto.getImagen()),
                    dto.getGeneroMusical().trim());
        } else {
            entidad = new BandaEntidad(
                    dto.getNombre().trim(),
                    val.vacioANulo(dto.getImagen()),
                    dto.getGeneroMusical().trim(),
                    convertirIntegrantes(dto.getIntegrantes()));
        }
        try {
            return EntidadADTO(artistaDAO.guardar(entidad));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo registrar el artista. Revisa la conexion con la base de datos.", e);
        }
    }

    @Override
    public ArtistaDTO actualizar(ArtistaDTO dto) throws NegocioException {
        if (dto == null || dto.getId() == null) {
            throw new NegocioException("Falta el id del artista a actualizar.");
        }
        ObjectId id = aObjectId(dto.getId(), "El id del artista es invalido.");
        validar(dto.getNombre(), dto.getGeneroMusical());

        try {
            ArtistaEntidad existente = artistaDAO.buscarPorId(id);
            if (existente == null) {
                throw new NegocioException("El artista que intentas actualizar no existe.");
            }
            existente.setNombre(dto.getNombre().trim());
            existente.setImagen(val.vacioANulo(dto.getImagen()));
            existente.setGeneroMusical(dto.getGeneroMusical().trim());
            if (existente instanceof BandaEntidad) {
                ((BandaEntidad) existente).setIntegrantes(convertirIntegrantes(dto.getIntegrantes()));
            }
            return EntidadADTO(artistaDAO.actualizar(existente));
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo actualizar el artista por: " + e.getMessage(), e);
        }
    }

    @Override
    public void eliminar(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del artista a eliminar.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            if (artistaDAO.buscarPorId(oid) == null) {
                throw new NegocioException("El artista que intentas eliminar no existe.");
            }
            if (!albumDAO.buscarPorArtista(oid).isEmpty()) {
                throw new NegocioException("No se puede eliminar un artista que tiene albumes registrados.");
            }
            artistaDAO.eliminar(oid);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo eliminar el artista por: " + e.getMessage(), e);
        }
    }

    @Override
    public ArtistaDTO buscarPorId(String id) throws NegocioException {
        if (id == null) {
            throw new NegocioException("Falta el id del artista.");
        }
        ObjectId oid = aObjectId(id, "El id es invalido.");
        try {
            ArtistaEntidad entidad = artistaDAO.buscarPorId(oid);
            if (entidad == null) {
                throw new NegocioException("No se encontro el artista.");
            }
            return EntidadADTO(entidad);
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar el artista por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArtistaDTO> buscarPorGenero(String generoMusical) throws NegocioException {
        if (!val.validarGenero(generoMusical)) {
            throw new NegocioException("El genero musical es invalido.");
        }
        try {
            List<ArtistaDTO> lista = new ArrayList<>();
            for (ArtistaEntidad e : artistaDAO.buscarPorGenero(generoMusical.trim())) {
                lista.add(EntidadADTO(e));
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo consultar los artistas por: " + e.getMessage(), e);
        }
    }

    @Override
    public List<ArtistaDTO> obtenerTodos() throws NegocioException {
        try {
            List<ArtistaDTO> lista = new ArrayList<>();
            for (ArtistaEntidad e : artistaDAO.obtenerTodos()) {
                lista.add(EntidadADTO(e));
            }
            return lista;
        } catch (PersistenciaException e) {
            throw new NegocioException("No se pudo obtener la lista de artistas por: " + e.getMessage(), e);
        }
    }

    private void validar(String nombre, String generoMusical) throws NegocioException {
        if (!val.validarNombreMusical(nombre)) {
            throw new NegocioException("El nombre del artista es invalido.");
        }
        if (!val.validarGenero(generoMusical)) {
            throw new NegocioException("El genero musical es invalido.");
        }
    }

    private TipoArtista aTipoArtista(String tipo) throws NegocioException {
        try {
            return TipoArtista.valueOf(tipo.trim().toUpperCase());
        } catch (Exception e) {
            throw new NegocioException("El tipo de artista es invalido.");
        }
    }

    private ObjectId aObjectId(String id, String mensaje) throws NegocioException {
        if (!val.validarObjectId(id)) {
            throw new NegocioException(mensaje);
        }
        return new ObjectId(id.trim());
    }

    private List<IntegranteEntidad> convertirIntegrantes(List<IntegranteDTO> integrantes) throws NegocioException {
        if (integrantes == null || integrantes.isEmpty()) {
            throw new NegocioException("Una banda debe tener al menos un integrante.");
        }
        List<IntegranteEntidad> lista = new ArrayList<>();
        for (IntegranteDTO i : integrantes) {
            if (i == null) {
                throw new NegocioException("Hay un integrante sin datos.");
            }
            if (!val.validarNombrePersona(i.getNombreCompleto())) {
                throw new NegocioException("El nombre del integrante \"" + i.getNombreCompleto() + "\" es invalido.");
            }
            if (!val.validarTexto(i.getRol())) {
                throw new NegocioException("El rol del integrante " + i.getNombreCompleto() + " es invalido.");
            }
            if (!val.validarFormatoFecha(i.getFechaIngreso())) {
                throw new NegocioException("La fecha de ingreso de " + i.getNombreCompleto() + " es invalida.");
            }
            Date ingreso = val.textoAFecha(i.getFechaIngreso());
            Date salida = null;
            if (val.vacioANulo(i.getFechaSalida()) != null) {
                if (!val.validarFormatoFecha(i.getFechaSalida())) {
                    throw new NegocioException("La fecha de salida de " + i.getNombreCompleto() + " es invalida.");
                }
                salida = val.textoAFecha(i.getFechaSalida());
                if (salida.before(ingreso)) {
                    throw new NegocioException("La fecha de salida de " + i.getNombreCompleto() + " no puede ser anterior a su ingreso.");
                }
            }
            Boolean activo = i.getActivo() == null ? salida == null : i.getActivo();
            if (activo && salida != null) {
                throw new NegocioException("El integrante " + i.getNombreCompleto() + " esta activo y no puede tener fecha de salida.");
            }
            lista.add(new IntegranteEntidad(i.getNombreCompleto().trim(), i.getRol().trim(), ingreso, salida, activo));
        }
        return lista;
    }

    private ArtistaDTO EntidadADTO(ArtistaEntidad e) {
        List<IntegranteDTO> integrantes = new ArrayList<>();
        if (e instanceof BandaEntidad) {
            BandaEntidad banda = (BandaEntidad) e;
            if (banda.getIntegrantes() != null) {
                for (IntegranteEntidad i : banda.getIntegrantes()) {
                    integrantes.add(new IntegranteDTO(
                            i.getNombreCompleto(),
                            i.getRol(),
                            val.fechaATexto(i.getFechaIngreso()),
                            val.fechaATexto(i.getFechaSalida()),
                            i.getActivo()));
                }
            }
        }
        return new ArtistaDTO(
                e.getId().toHexString(),
                e.getNombre(),
                e.getImagen(),
                e.getGeneroMusical(),
                e.getTipo().name(),
                integrantes);
    }

}
