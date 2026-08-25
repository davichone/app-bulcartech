package com.bulcartech.web.dto.terceros;

import jakarta.validation.constraints.Size;

public class ClienteForm extends PersonaForm {
    private Long clienteId;

    @Size(max = 20)
    private String codigoCliente;

    public Long getClienteId() { return clienteId; }
    public void setClienteId(Long clienteId) { this.clienteId = clienteId; }
    public String getCodigoCliente() { return codigoCliente; }
    public void setCodigoCliente(String codigoCliente) { this.codigoCliente = codigoCliente; }
}
