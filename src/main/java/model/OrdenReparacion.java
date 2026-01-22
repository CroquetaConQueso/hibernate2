package model;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Table(name = "ordenes")
public class OrdenReparacion implements Serializable {

    @Id
    @NotNull(message = "ID de orden obligatorio")
    private int id;

    @NotBlank(message = "La descripción es necesaria")
    private String descripcion;

    @Pattern(regexp = "PENDIENTE|EN_PROCESO|FINALIZADA")
    private String estado;

    // ✅ Mapeo explícito a la columna de la base de datos
    @Column(name = "fecha_entrada")
    @NotNull(message = "La fecha de entrada es obligatoria")
    private Date fechaEntrada;

    @ManyToOne
    @JoinColumn(name = "vehiculo_id")
    @NotNull(message = "La orden debe asociarse a un vehículo")
    private Vehiculo vehiculo;
    public OrdenReparacion() {}

    public OrdenReparacion(int id, String descripcion, String estado, Date fechaEntrada, Vehiculo vehiculo) {
        this.id = id;
        this.descripcion = descripcion;
        this.estado = estado;
        this.fechaEntrada = fechaEntrada;
        this.vehiculo = vehiculo;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Date getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(Date fechaEntrada) { this.fechaEntrada = fechaEntrada; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
}