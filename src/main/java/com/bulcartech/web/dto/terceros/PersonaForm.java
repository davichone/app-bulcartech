package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class PersonaForm {
    private Long personaId;

    @NotBlank(message = "Seleccione el tipo de persona")
    private String tipoPersona = "NATURAL";

    @NotBlank(message = "Seleccione el tipo de documento")
    @Size(max = 10)
    private String tipoDocumento;

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(max = 15)
    @Pattern(regexp = "[A-Za-z0-9-]+", message = "El documento contiene caracteres no válidos")
    private String numeroDocumento;

    @Size(max = 150)
    private String nombreCompleto;

    @Size(max = 200)
    private String razonSocial;

    @Size(max = 150)
    private String nombreComercial;

    @Size(max = 250)
    private String direccion;

    @Size(max = 100)
    private String distrito;

    @Size(max = 100)
    private String provincia;

    @Size(max = 100)
    private String departamento;

    @Size(max = 20)
    private String telefono;

    @Email(message = "Ingrese un correo válido")
    @Size(max = 150)
    private String email;

    public Long getPersonaId() { return personaId; }
    public void setPersonaId(Long personaId) { this.personaId = personaId; }
    public String getTipoPersona() { return tipoPersona; }
    public void setTipoPersona(String tipoPersona) { this.tipoPersona = tipoPersona; }
    public String getTipoDocumento() { return tipoDocumento; }
    public void setTipoDocumento(String tipoDocumento) { this.tipoDocumento = tipoDocumento; }
    public String getNumeroDocumento() { return numeroDocumento; }
    public void setNumeroDocumento(String numeroDocumento) { this.numeroDocumento = numeroDocumento; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public String getNombreComercial() { return nombreComercial; }
    public void setNombreComercial(String nombreComercial) { this.nombreComercial = nombreComercial; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public String getDistrito() { return distrito; }
    public void setDistrito(String distrito) { this.distrito = distrito; }
    public String getProvincia() { return provincia; }
    public void setProvincia(String provincia) { this.provincia = provincia; }
    public String getDepartamento() { return departamento; }
    public void setDepartamento(String departamento) { this.departamento = departamento; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
