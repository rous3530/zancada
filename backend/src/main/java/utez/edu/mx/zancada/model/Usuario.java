package utez.edu.mx.zancada.model;

import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nombre;

    @Column(nullable = false, unique = true)
    private String correo;

    @Column(nullable = false)
    private String password;

    private int edad;
    private float pesoKg;
    private double distanciaTotalKm = 0.0;
    private int misionesCompletadas = 0;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public float getPesoKg() { return pesoKg; }
    public void setPesoKg(float pesoKg) { this.pesoKg = pesoKg; }

    public double getDistanciaTotalKm() { return distanciaTotalKm; }
    public void setDistanciaTotalKm(double distanciaTotalKm) { this.distanciaTotalKm = distanciaTotalKm; }

    public int getMisionesCompletadas() { return misionesCompletadas; }
    public void setMisionesCompletadas(int misionesCompletadas) { this.misionesCompletadas = misionesCompletadas; }
}