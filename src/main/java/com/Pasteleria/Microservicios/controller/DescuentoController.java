package com.Pasteleria.Microservicios.controller;

import com.Pasteleria.Microservicios.entity.DescuentoCodigo;
import com.Pasteleria.Microservicios.dto.request.AplicarDescuentoRequest;
import com.Pasteleria.Microservicios.dto.request.CrearDescuentoRequest;
import com.Pasteleria.Microservicios.dto.response.ApiResponse;
import com.Pasteleria.Microservicios.dto.response.DescuentoResponse;
import com.Pasteleria.Microservicios.service.DescuentoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/descuentos")
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class DescuentoController {
    
    @Autowired
    private DescuentoService descuentoService;
    
    @PostMapping("/aplicar")
    public ResponseEntity<ApiResponse<?>> aplicarDescuento(@Valid @RequestBody AplicarDescuentoRequest request, HttpSession session) {
        try {
            String usuarioId = (String) session.getAttribute("usuarioId");
            if (usuarioId == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("No autorizado")
                                .error("UNAUTHORIZED")
                                .build());
            }
            
            Optional<DescuentoCodigo> descuento = descuentoService.buscarPorCodigo(request.getCodigoDescuento());
            
            if (descuento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Código de descuento inválido o expirado")
                                .error("INVALID_DISCOUNT")
                                .build());
            }
            
            Double montoOriginal = request.getMontoOriginal() != null ? request.getMontoOriginal() : 0.0;
            Double descuentoMonto = descuentoService.calcularDescuento(request.getCodigoDescuento(), montoOriginal);
            Double montoFinal = montoOriginal - descuentoMonto;
            
            DescuentoResponse response = DescuentoResponse.builder()
                    .valido(true)
                    .porcentaje(descuento.get().getPorcentaje())
                    .descripcion(descuento.get().getDescripcion())
                    .descuento(descuentoMonto)
                    .montoFinal(montoFinal)
                    .build();
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .message("Descuento aplicado exitosamente")
                    .data(response)
                    .build());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message(e.getMessage())
                            .error("BAD_REQUEST")
                            .build());
        }
    }
    
    @GetMapping("/validar/{codigo}")
    public ResponseEntity<ApiResponse<?>> validarCodigo(@PathVariable String codigo) {
        try {
            Optional<DescuentoCodigo> descuento = descuentoService.buscarPorCodigo(codigo);
            
            if (descuento.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(ApiResponse.builder()
                                .success(false)
                                .message("Código de descuento inválido o expirado")
                                .error("INVALID_DISCOUNT")
                                .build());
            }
            
            Map<String, Object> data = new HashMap<>();
            data.put("valido", true);
            data.put("porcentaje", descuento.get().getPorcentaje());
            data.put("descripcion", descuento.get().getDescripcion());
            
            return ResponseEntity.ok(ApiResponse.builder()
                    .success(true)
                    .data(data)
                    .build());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(ApiResponse.builder()
                            .success(false)
                            .message("Error al validar código")
                            .error("SERVER_ERROR")
                            .build());
        }
    }
}
