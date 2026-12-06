/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Validador;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.Date;
import java.util.Locale;
import org.bson.types.ObjectId;

/**
 *
 * @author LABCISCO-PC183
 */
public class Validador {

    public boolean validarNombrePersona(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }

        String patron = "^[A-Za-zÁÉÍÓÚáéíóúÑñ]+([ '-][A-Za-zÁÉÍÓÚáéíóúÑñ]+)*$";
        return texto.trim().matches(patron);
    }

    public boolean validarTexto(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }

        String patron = "^[A-Za-zÁÉÍÓÚáéíóúÜüÑñ0-9() .,/#-]+$";
        return texto.trim().matches(patron);
    }

    public boolean validarNombreMusical(String texto) {
        if (texto == null || texto.isBlank()) {
            return false;
        }

        String patron = "^[\\p{L}0-9 .,'&!?()/#:+-]{1,100}$";
        return texto.trim().matches(patron);
    }

    public String normalizarGenero(String texto) {
        String limpio = vacioANulo(texto);
        return limpio == null ? null : limpio.toUpperCase(Locale.ROOT);
    }

    public Date finDelDia(String texto) {
        return new Date(textoAFecha(texto).getTime() + 86399999L);
    }

    public boolean validarNombreUsuario(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }

        String patron = "^[A-Za-z0-9._-]{3,30}$";
        return texto.trim().matches(patron);
    }

    public boolean validarCorreo(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }

        String patron = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$";
        return texto.trim().matches(patron);
    }

    public boolean validarContrasena(String texto) {
        return texto != null && texto.length() >= 8;
    }

    public boolean validarNumeroEntero(String texto) {
        if (texto == null || texto.isEmpty()) {
            return false;
        }

        String patron = "^[1-9][0-9]*$";
        return texto.trim().matches(patron);
    }

    public boolean validarFormatoFecha(String fecha) {
        try {
            DateTimeFormatter formato = DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT);

            LocalDate.parse(fecha, formato);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public boolean validarObjectId(String texto) {
        return texto != null && ObjectId.isValid(texto.trim());
    }

    public String vacioANulo(String texto) {
        return (texto == null || texto.isBlank()) ? null : texto.trim();
    }

    public Date textoAFecha(String texto) {
        return new Date(java.sql.Date.valueOf(texto.trim()).getTime());
    }

    public String fechaATexto(Date fecha) {
        return fecha == null ? null : new java.sql.Date(fecha.getTime()).toString();
    }

}
