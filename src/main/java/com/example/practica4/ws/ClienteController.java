package com.example.practica4.ws;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.example.practica4.dto.CargaResponseDTO;
import com.example.practica4.exception.EstructuraArchivoException;
import com.example.practica4.exception.FormatoArchivoException;
import com.example.practica4.service.ClienteService;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Controlador REST encargado de recibir las solicitudes de carga de clientes y gestionar sus respuestas HTTP.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@RestController
@RequestMapping("/clientes")
public class ClienteController {

    private static final Log LOG = LogFactory.getLog(ClienteController.class);

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    /**
     * Método encargado de recibir un archivo como parámetro tipo MultipartFile y delegar el siguiente paso al Service.
     * 
     * @param archivo se recibe un archivo de tipo MultipartFile.
     * @return devuelve el DTO de respuesta con el resultado correspondiente.
     */

    @PostMapping(value = "/carga", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CargaResponseDTO> cargarArchivo(@RequestParam("archivo") MultipartFile archivo) {
        
        try {

            return ResponseEntity.ok(clienteService.procesarArchivo(archivo));

        } catch (FormatoArchivoException e) {

            LOG.warn("El archivo proporcionado no es .xlsx " + e.getMessage());
            return ResponseEntity.status(HttpStatus.UNSUPPORTED_MEDIA_TYPE).build();

        } catch (EstructuraArchivoException e) {

            LOG.warn("El archivo proporcionado no cumple con la estructura admitida. " + e.getMessage());
            return ResponseEntity.badRequest().build();

        } catch (Exception e) {

            LOG.error("Error al procesar el archivo.", e);
            return ResponseEntity.internalServerError().build();

        }
        
    }
    


}
