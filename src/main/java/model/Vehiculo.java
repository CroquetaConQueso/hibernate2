package model;

import javax.validation.constraints.*;
import java.io.Serializable;
import java.sql.Date;

public class Vehiculo implements Serializable {

    // Validaciones de Hibernate Validator
    @NotNull(message = "El ID es obligatorio")
    private int id;

    @NotBlank(message = "La matrícula es obligatoria")
    @Pattern(regexp = "^[0-9]{4}-[A-Z]{3}$", message = "Formato de matrícula inválido (Ej: 1234-BBB)")
    private String matricula;

    @Size(max = 50, message = "La marca/modelo es muy larga")
    private String marcaModelo;

    private Date fechaCompra;

    @NotNull(message = "El vehículo debe tener un dueño")
    private Cliente cliente;

    public Vehiculo() {}

    public Vehiculo(int id, String matricula, String marcaModelo, Date fechaCompra, Cliente cliente) {
        this.id = id;
        this.matricula = matricula;
        this.marcaModelo = marcaModelo;
        this.fechaCompra = fechaCompra;
        this.cliente = cliente;
    }

    // Getters y Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getMatricula() { return matricula; }
    public void setMatricula(String matricula) { this.matricula = matricula; }
    public String getMarcaModelo() { return marcaModelo; }
    public void setMarcaModelo(String marcaModelo) { this.marcaModelo = marcaModelo; }
    public Date getFechaCompra() { return fechaCompra; }
    public void setFechaCompra(Date fechaCompra) { this.fechaCompra = fechaCompra; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }

    @Override
    public String toString() { return matricula + " (" + marcaModelo + ")"; }
}