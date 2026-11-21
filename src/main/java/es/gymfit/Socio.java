package es.gymfit;

import java.time.LocalDate;
import java.util.List;

/**
 * Modelo sencillo de socio. Los getters los usa PropertyValueFactory en la tabla.
 */
public class Socio {

    private final String nombre;
    private final String apellidos;
    private final LocalDate fechaNacimiento;
    private final String provincia;
    private final String cuota;
    private final List<String> clases;
    private final String iban;
    private final LocalDate fechaAlta;

    public Socio(String nombre, String apellidos, LocalDate fechaNacimiento, String provincia,
                 String cuota, List<String> clases, String iban, LocalDate fechaAlta) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.fechaNacimiento = fechaNacimiento;
        this.provincia = provincia;
        this.cuota = cuota;
        this.clases = clases;
        this.iban = iban;
        this.fechaAlta = fechaAlta;
    }

    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public LocalDate getFechaNacimiento() { return fechaNacimiento; }
    public String getProvincia() { return provincia; }
    public String getCuota() { return cuota; }
    public List<String> getClases() { return clases; }
    public String getIban() { return iban; }
    public LocalDate getFechaAlta() { return fechaAlta; }
}
