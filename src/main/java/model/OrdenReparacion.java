package model;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Table(name = "ordenes")
public class OrdenReparacion implements Serializable {
    @Id @NotNull private int id;
    @NotBlank private String descripcion;
    @Pattern(regexp = "PENDIENTE|EN_PROCESO|FINALIZADA")
    private String estado;
    @Column(name = "fecha_entrada")
    @NotNull private Date fechaEntrada;
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehiculo_id")
    @NotNull private Vehiculo vehiculo;

    public OrdenReparacion() {}
    public OrdenReparacion(int id, String d, String e, Date f, Vehiculo v) {
        this.id=id; this.descripcion=d; this.estado=e; this.fechaEntrada=f; this.vehiculo=v;
    }
    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String d) { this.descripcion = d; }
    public String getEstado() { return estado; }
    public void setEstado(String e) { this.estado = e; }
    public Date getFechaEntrada() { return fechaEntrada; }
    public void setFechaEntrada(Date f) { this.fechaEntrada = f; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo v) { this.vehiculo = v; }
}