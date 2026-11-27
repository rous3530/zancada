package utez.edu.mx.zancada.dto;

import utez.edu.mx.zancada.model.Usuario;

public class UsuarioDto {
    private Long id;
    private String nombre;
    private String correo;
    private int edad;
    private float pesoKg;
    private double distanciaTotalKm;
    private int misionesCompletadas;

    public static UsuarioDto fromEntity(Usuario u) {
        UsuarioDto dto = new UsuarioDto();
        dto.id = u.getId();
        dto.nombre = u.getNombre();
        dto.correo = u.getCorreo();
        dto.edad = u.getEdad();
        dto.pesoKg = u.getPesoKg();
        dto.distanciaTotalKm = u.getDistanciaTotalKm();
        dto.misionesCompletadas = u.getMisionesCompletadas();
        return dto;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public String getCorreo() { return correo; }
    public int getEdad() { return edad; }
    public float getPesoKg() { return pesoKg; }
    public double getDistanciaTotalKm() { return distanciaTotalKm; }
    public int getMisionesCompletadas() { return misionesCompletadas; }
}