package model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Table(name = "clientes")
public class Cliente implements Serializable {

    @Id
    @NotNull(message = "El ID es obligatorio")
    @Min(value = 1, message = "El ID debe ser mayor a 0")
    private int id;

    @NotBlank(message = "El nombre no puede estar vacío")
    @Size(max = 50, message = "El nombre no puede superar los 50 caracteres")
    private String nombre;

    @Column(name = "fecha_alta") // ✅ Soluciona el error Unknown column 'fechaAlta'
    @NotNull(message = "La fecha de alta es obligatoria")
    private Date fechaAlta;

    public Cliente() {}

    public Cliente(int id, String nombre, Date fechaAlta) {
        this.id = id;
        this.nombre = nombre;
        this.fechaAlta = fechaAlta;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Date getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(Date fechaAlta) { this.fechaAlta = fechaAlta; }

    @Override
    public String toString() { return nombre; }
}