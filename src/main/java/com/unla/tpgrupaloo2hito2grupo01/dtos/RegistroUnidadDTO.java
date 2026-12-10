package com.unla.tpgrupaloo2hito2grupo01.dtos;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;

import com.unla.tpgrupaloo2hito2grupo01.entities.TipoUnidad;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Formulario de registro de una Unidad de Venta junto con su Responsable
@Getter @Setter @NoArgsConstructor
public class RegistroUnidadDTO {

	// Datos de acceso del responsable
	@NotBlank(message = "El usuario es obligatorio")
	@Size(max = 45, message = "El usuario admite hasta 45 caracteres")
	@Schema(example = "resp.ana")
	private String usuario;

	@NotBlank(message = "La contraseña es obligatoria")
	@Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres")
	@Schema(example = "Clave123")
	private String contrasenia;

	// Datos personales del responsable
	@NotBlank(message = "El nombre es obligatorio")
	@Schema(example = "Ana")
	private String nombre;

	@NotBlank(message = "El apellido es obligatorio")
	@Schema(example = "Gonzalez")
	private String apellido;

	@Positive(message = "El DNI es obligatorio")
	@Schema(example = "30123456")
	private int dni;

	@NotNull(message = "La fecha de nacimiento es obligatoria")
	@Past(message = "La fecha de nacimiento debe ser pasada")
	@DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
	@Schema(example = "1990-06-15")
	private LocalDate fechaNacimiento;

	// Datos de la unidad de venta
	@NotBlank(message = "El nombre comercial es obligatorio")
	@Schema(example = "Puesto de pastas")
	private String nombreComercial;

	@Positive(message = "La superficie debe ser mayor a 0")
	@Schema(example = "20.0")
	private float superficieM2;

	// 3 letras mayúsculas seguidas de 7 dígitos (10 caracteres)
	@Pattern(regexp = "^[A-Z]{3}[0-9]{7}$", message = "El código debe tener 3 letras mayúsculas y 7 dígitos (ej: ABC1234567)")
	@Schema(example = "ABC1234567")
	private String codigoUnico;

	@NotNull(message = "Seleccione un festival")
	@Schema(description = "Id de un festival existente", example = "1")
	private Long festivalId;

	@NotNull(message = "Seleccione el tipo de unidad")
	@Schema(example = "PUESTO_DESARMABLE")
	private TipoUnidad tipo;

	// Food Truck
	@Schema(description = "Obligatoria si tipo es FOOD_TRUCK", example = "AB123CD")
	private String patente;

	@Schema(description = "Indica si el Food Truck requiere conexión eléctrica", example = "false")
	private boolean conexionElectrica;

	// Puesto Desarmable
	@Schema(description = "Obligatoria y mayor que cero si tipo es PUESTO_DESARMABLE", example = "2")
	private int carpasComponen;

	@Schema(description = "Obligatorio y mayor que cero si tipo es PUESTO_DESARMABLE", example = "30")
	private int tiempoMontaje;
}
