package utez.edu.mx.zancada.model;

import jakarta.persistence.*;

@Entity
@Table(name = "misiones")
public class Mision {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titulo;
    private String descripcion;
    private double metaKm;

    public Mision() {}

    public Mision(String titulo, String descripcion, double metaKm) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.metaKm = metaKm;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public double getMetaKm() { return metaKm; }
    public void setMetaKm(double metaKm) { this.metaKm = metaKm; }
}