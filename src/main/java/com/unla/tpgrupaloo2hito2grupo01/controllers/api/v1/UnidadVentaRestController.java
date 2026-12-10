package com.unla.tpgrupaloo2hito2grupo01.controllers.api.v1;

import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.unla.tpgrupaloo2hito2grupo01.dtos.ErrorCampoDTO;
import com.unla.tpgrupaloo2hito2grupo01.dtos.RegistroUnidadDTO;
import com.unla.tpgrupaloo2hito2grupo01.dtos.UnidadVentaDTO;
import com.unla.tpgrupaloo2hito2grupo01.entities.TipoUnidad;
import com.unla.tpgrupaloo2hito2grupo01.services.IFestivalService;
import com.unla.tpgrupaloo2hito2grupo01.services.IUnidadVentaService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/unidades-venta")
@Tag(name = "Unidades de venta", description = "Consulta y registro de unidades de venta")
public class UnidadVentaRestController {

    private final IUnidadVentaService unidadVentaService;
    private final IFestivalService festivalService;

    public UnidadVentaRestController(IUnidadVentaService unidadVentaService, IFestivalService festivalService) {
        this.unidadVentaService = unidadVentaService;
        this.festivalService = festivalService;
    }

    @GetMapping(produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Buscar unidades de venta",
            description = "Filtra por festival, tipo y nombre comercial. Tipo y nombre son opcionales.")
    @ApiResponse(responseCode = "200", description = "Unidades encontradas")
    @ApiResponse(responseCode = "404", description = "No existe el festival indicado", content = @Content)
    public ResponseEntity<?> buscar(
            @Parameter(description = "Id del festival", example = "1")
            @RequestParam long festivalId,
            @Parameter(description = "Tipo de unidad")
            @RequestParam(required = false) TipoUnidad tipo,
            @Parameter(description = "Nombre comercial o parte del nombre")
            @RequestParam(required = false) String nombre) {

        if (festivalService.findById(festivalId).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        String nombreNormalizado = nombre == null ? "" : nombre.trim().toLowerCase(Locale.ROOT);
        List<UnidadVentaDTO> unidades = unidadVentaService.getByFestival(festivalId).stream()
                .filter(unidad -> tipo == null || unidad.getTipo() == tipo)
                .filter(unidad -> nombreNormalizado.isEmpty()
                        || unidad.getNombreComercial().toLowerCase(Locale.ROOT).contains(nombreNormalizado))
                .toList();

        return ResponseEntity.ok(unidades);
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @Operation(summary = "Registrar una unidad de venta y su responsable",
            description = "Crea la unidad, el usuario del responsable y sus datos personales.")
    @ApiResponse(responseCode = "201", description = "Unidad de venta registrada")
    @ApiResponse(responseCode = "400", description = "Datos inválidos o reglas de negocio incumplidas",
            content = @Content(array = @ArraySchema(schema = @Schema(implementation = ErrorCampoDTO.class))))
    @ApiResponse(responseCode = "404", description = "No existe el festival indicado", content = @Content)
    public ResponseEntity<?> registrar(
            @Valid @RequestBody
            @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    description = "Datos del responsable y de la unidad de venta",
                    required = true,
                    content = @Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = @Schema(implementation = RegistroUnidadDTO.class),
                            examples = {
                                    @ExampleObject(name = "Food Truck", value = """
                                            {
                                              "usuario": "resp.ana",
                                              "contrasenia": "Clave123",
                                              "nombre": "Ana",
                                              "apellido": "Gonzalez",
                                              "dni": 30123456,
                                              "fechaNacimiento": "1990-06-15",
                                              "nombreComercial": "Food Truck",
                                              "superficieM2": 20.0,
                                              "codigoUnico": "NRP1345125",
                                              "festivalId": 1,
                                              "tipo": "FOOD_TRUCK",
                                              "patente": "AB123CD"
                                            }
                                            """),
                                    @ExampleObject(name = "Puesto Desarmable", value = """
                                            {
                                              "usuario": "resp.lucíaF",
                                              "contrasenia": "Clave123",
                                              "nombre": "Lucía",
                                              "apellido": "Fernández",
                                              "dni": 32987654,
                                              "fechaNacimiento": "1992-08-14",
                                              "nombreComercial": "Puesto de pastas",
                                              "superficieM2": 20.0,
                                              "codigoUnico": "NRP1345126",
                                              "festivalId": 1,
                                              "tipo": "PUESTO_DESARMABLE",
                                              "carpasComponen": 2,
                                              "tiempoMontaje": 30
                                            }
                                            """)
                            }))
            RegistroUnidadDTO registro) {
        List<ErrorCampoDTO> errores = unidadVentaService.validarReglasDeNegocio(registro);
        if (!errores.isEmpty()) {
            return ResponseEntity.badRequest().body(errores);
        }
        if (festivalService.findById(registro.getFestivalId()).isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        unidadVentaService.registrarConResponsable(registro);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }
}
