package com.example.practica4.service;

import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.zip.ZipException;

import org.apache.poi.ooxml.POIXMLException;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.example.practica4.component.ArchivoValidator;
import com.example.practica4.component.ClienteValidator;
import com.example.practica4.dto.CargaResponseDTO;
import com.example.practica4.dto.ClienteDTO;
import com.example.practica4.dto.ErrorRegistroDTO;
import com.example.practica4.entity.Cliente;
import com.example.practica4.entity.Numero;
import com.example.practica4.exception.EstructuraArchivoException;
import com.example.practica4.exception.FormatoArchivoException;
import com.example.practica4.repository.ClienteRepository;
import com.example.practica4.repository.NumeroRepository;

/**
 * Servicio encargado de recibir un archivo y
 * procesarlo según reglas de negocio.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Service
public class ClienteService {

    private final ArchivoValidator archivoValidator;
    private final ClienteValidator clienteValidator;
    private final ClienteRepository clienteRepository;
    private final NumeroRepository numeroRepository;

    public ClienteService(ArchivoValidator archivoValidator, ClienteValidator clienteValidator,
            ClienteRepository clienteRepository, NumeroRepository numeroRepository) {
        this.archivoValidator = archivoValidator;
        this.clienteValidator = clienteValidator;
        this.clienteRepository = clienteRepository;
        this.numeroRepository = numeroRepository;
    }

    /**
     * Método encargado de abrir un libro Excel y traducir errores de formato.
     * 
     * @param inputStream flujo de entrada del archivo.
     * @return Workbook abierto.
     * @throws IOException             Cuando ocurre un error de entrada o salida
     *                                 durante la lectura.
     * @throws FormatoArchivoException Formato de archivo incompatible detectado
     *                                 durante la apertura.
     */

    private Workbook abrirWorkbook(InputStream inputStream) throws IOException {

        try {
            return new XSSFWorkbook(inputStream);
        } catch (NotOfficeXmlFileException | ZipException | POIXMLException e) {
            throw new FormatoArchivoException("El archivo no es un xlsx válido. ", e);
        }
    }

    /**
     * Método encargado de recibir un archivo como parámetro tipo MultipartFile y
     * procesarlo.
     * 
     * @param archivo se recibe un archivo de tipo MultipartFile.
     * @return CargaResponseDTO con la información de los registros y errores.
     * 
     * @throws IOException                Cuando ocurre un error de entrada o salida
     *                                    durante la lectura.
     * @throws FormatoArchivoException    Formato de archivo incompatible detectado
     *                                    durante la apertura.
     * @throws EstructuraArchivoException Estructura de archivo .xlsx incompatible
     *                                    detectado durante el procesamiento.
     */

    public CargaResponseDTO procesarArchivo(MultipartFile archivo) throws IOException {

        if (!archivoValidator.validarFormato(archivo)) {

            throw new FormatoArchivoException("El formato del archivo no es admitido.");

        }

        try (
                InputStream inputStream = archivo.getInputStream();
                Workbook workbook = abrirWorkbook(inputStream);) {

            if (workbook.getNumberOfSheets() == 0) {
                throw new EstructuraArchivoException("El archivo de excel no contiene hojas de trabajo.");
            }

            Sheet hoja = workbook.getSheetAt(0);

            if (!archivoValidator.validarEstructura(hoja)) {

                throw new EstructuraArchivoException("La estructura del archivo no es admitida.");

            }

            int contadorRegistros = 0;

            int registrosRechazados = 0;

            int registrosGuardados = 0;

            Set<String> nitsRegistrados = new HashSet<>();

            Set<String> dpisRegistrados = new HashSet<>();

            List<ErrorRegistroDTO> errores = new ArrayList<>();

            CargaResponseDTO cargaResponseDTO = new CargaResponseDTO();

            DataFormatter dataFormatter = new DataFormatter();

            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                    .withResolverStyle(ResolverStyle.STRICT);

            for (Row fila : hoja) {

                if (fila.getRowNum() == 0) {
                    continue;
                }

                contadorRegistros += 1;

                ClienteDTO cliente = new ClienteDTO();

                String nitCliente = dataFormatter.formatCellValue(fila.getCell(0));
                cliente.setNit(nitCliente);
                String nitNormalizado = nitCliente.trim().toUpperCase(Locale.ROOT).replace("-", "");

                String dpiCliente = dataFormatter.formatCellValue(fila.getCell(1));
                cliente.setDpi(dpiCliente);

                cliente.setPrimerNombre(dataFormatter.formatCellValue(fila.getCell(2)));
                cliente.setSegundoNombre(dataFormatter.formatCellValue(fila.getCell(3)));
                cliente.setPrimerApellido(dataFormatter.formatCellValue(fila.getCell(4)));
                cliente.setSegundoApellido(dataFormatter.formatCellValue(fila.getCell(5)));

                String fechaNacimientoCliente = dataFormatter.formatCellValue(fila.getCell(6));
                cliente.setFechaNacimiento(fechaNacimientoCliente);

                cliente.setTelefonos(dataFormatter.formatCellValue(fila.getCell(7)));

                List<String> erroresCliente = clienteValidator.validarCamposObligatorios(cliente);

                if (!nitCliente.isBlank()) {
                    if (!clienteValidator.validarNit(nitCliente)) {
                        erroresCliente.add("El NIT no es válido en Guatemala.");
                    } else if (!nitsRegistrados.add(nitNormalizado)) {
                        erroresCliente.add("El NIT se encuentra duplicado en el archivo.");
                    } else if (clienteRepository.existsByNit(nitNormalizado)) {
                        erroresCliente.add("El NIT se encuentra duplicado en la base de datos.");
                    }
                }

                if (!dpiCliente.isBlank()) {
                    if (!clienteValidator.validarDpi(dpiCliente)) {
                        erroresCliente.add("El DPI no es válido en Guatemala.");
                    } else if (!dpisRegistrados.add(dpiCliente)) {
                        erroresCliente.add("El DPI se encuentra duplicado en el archivo.");
                    } else if (clienteRepository.existsByDpi(dpiCliente)) {
                        erroresCliente.add("El DPI se encuentra duplicado en la base de datos.");
                    }
                }

                if (!cliente.getFechaNacimiento().isBlank()
                        && !clienteValidator.validarFechaNacimiento(cliente.getFechaNacimiento())) {
                    erroresCliente.add("La fecha de nacimiento no es válida.");
                }

                if (!erroresCliente.isEmpty()) {
                    registrosRechazados += 1;

                    for (String mensaje : erroresCliente) {

                        ErrorRegistroDTO errorRegistroDTO = new ErrorRegistroDTO(fila.getRowNum() + 1, mensaje);
                        errores.add(errorRegistroDTO);

                    }

                    continue;

                }

                Cliente clienteEntidad = new Cliente();

                clienteEntidad.setNit(nitNormalizado);
                clienteEntidad.setDpi(dpiCliente);
                clienteEntidad.setPrimerNombre(cliente.getPrimerNombre());
                clienteEntidad.setSegundoNombre(cliente.getSegundoNombre());
                clienteEntidad.setPrimerApellido(cliente.getPrimerApellido());
                clienteEntidad.setSegundoApellido(cliente.getSegundoApellido());
                clienteEntidad.setFechaNacimiento(LocalDate.parse(fechaNacimientoCliente, dateTimeFormatter));
                clienteEntidad.setEdad(Period.between(clienteEntidad.getFechaNacimiento(), LocalDate.now()).getYears());

                Cliente clienteDB = clienteRepository.save(clienteEntidad);

                String telefonosCliente = cliente.getTelefonos();
                if (!telefonosCliente.isBlank()) {

                    String[] telefonosSeparados = telefonosCliente.split("\\|", -1);

                    for (String telefono : telefonosSeparados) {

                        if (!clienteValidator.validarTelefono(telefono)) {
                            ErrorRegistroDTO errorTelefono = new ErrorRegistroDTO(fila.getRowNum() + 1,
                                    telefono + " No es un número válido, no fue guardado.");
                            errores.add(errorTelefono);
                            continue;
                        }

                        Numero numeroEntidad = new Numero();
                        numeroEntidad.setCliente(clienteDB);
                        numeroEntidad.setNumeroCliente(telefono);
                        numeroRepository.save(numeroEntidad);
                    }

                }

                registrosGuardados += 1;

            }

            cargaResponseDTO.setMensaje("Carga masiva finalizada");
            cargaResponseDTO.setTotalRegistros(contadorRegistros);
            cargaResponseDTO.setRegistrosRechazados(registrosRechazados);
            cargaResponseDTO.setRegistrosGuardados(registrosGuardados);
            cargaResponseDTO.setErrores(errores);

            return cargaResponseDTO;

        }

    }

}