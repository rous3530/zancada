package utez.edu.mx.zancada.dto;

public class UpdateProfileRequest {
    private String nombre;
    private int edad;
    private float pesoKg;

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getEdad() { return edad; }
    public void setEdad(int edad) { this.edad = edad; }

    public float getPesoKg() { return pesoKg; }
    public void setPesoKg(float pesoKg) { this.pesoKg = pesoKg; }
}