package cl.comprasegura.api.controller;

import cl.comprasegura.api.dto.ReporteVentasResponse;
import cl.comprasegura.api.model.Rol;
import cl.comprasegura.api.service.ReporteVentasService;
import cl.comprasegura.api.web.UsuarioActual;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Solo ADMIN. El frontend debe llamar a /api/informes/ventas (el gateway lo traduce). */
@RestController
@RequestMapping("/api/reportes/ventas")
public class ReporteVentasController {

    private final ReporteVentasService reporteVentasService;

    public ReporteVentasController(ReporteVentasService reporteVentasService) {
        this.reporteVentasService = reporteVentasService;
    }

    @GetMapping
    public ReporteVentasResponse generar(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            UsuarioActual usuario) {
        usuario.exigirRol(Rol.ADMIN);
        return reporteVentasService.generar(desde, hasta);
    }
}
