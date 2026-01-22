package model;
import javax.persistence.*;
import javax.validation.constraints.*;
import java.io.Serializable;
import java.sql.Date;

@Entity
@Table(name = "clientes")
public class Cliente implements Serializable {
    @Id @NotNull private int id;
    @NotBlank private String nombre;
    @Column(name = "fecha_alta")
    @NotNull private Date fechaAlta;

    public Cliente() {}
    public Cliente(int id, String nombre, Date fechaAlta) { this.id = id; this.nombre = nombre; this.fechaAlta = fechaAlta; }
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Date getFechaAlta() { return fechaAlta; }
    public void setFechaAlta(Date fechaAlta) { this.fechaAlta = fechaAlta; }
    @Override public String toString() { return nombre; }
}