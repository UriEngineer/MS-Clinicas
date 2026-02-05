package com.mx.Clinicas.entidad;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "CLINICAS")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Clinica {
	@Id
    private long numero;
    private String nombre;
    private String ciudad;
}
