package com.example.practica4.service;

import java.io.IOException;
import java.io.InputStream;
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
import com.example.practica4.exception.EstructuraArchivoException;
import com.example.practica4.exception.FormatoArchivoException;

import org.apache.commons.logging.Log;
import org.apache.commons.logging.LogFactory;

/**
 * Servicio encargado de recibir un archivo y
 * procesarlo según reglas de negocio.
 * 
 * @author Alejandro Pérez
 * @version 1.0
 */

@Service
public class ClienteService {

    private static final Log LOG = LogFactory.getLog(ClienteService.class);

    private final ArchivoValidator archivoValidator;

    public ClienteService(ArchivoValidator archivoValidator) {
        this.archivoValidator = archivoValidator;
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
     * @throws IOException                Cuando ocurre un error de entrada o salida
     *                                    durante la lectura.
     * @throws FormatoArchivoException    Formato de archivo incompatible detectado
     *                                    durante la apertura.
     * @throws EstructuraArchivoException Estructura de archivo .xlsx incompatible
     *                                    detectado durante el procesamiento.
     */

    public void procesarArchivo(MultipartFile archivo) throws IOException {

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

            DataFormatter dataFormatter = new DataFormatter();

            for (Row fila : hoja) {

                if (fila.getRowNum() == 0) {
                    continue;
                }

                String nit = dataFormatter.formatCellValue(fila.getCell(0));
                String dpi = dataFormatter.formatCellValue(fila.getCell(1));
                String primerNombre = dataFormatter.formatCellValue(fila.getCell(2));
                String segundoNombre = dataFormatter.formatCellValue(fila.getCell(3));
                String primerApellido = dataFormatter.formatCellValue(fila.getCell(4));
                String segundoApellido = dataFormatter.formatCellValue(fila.getCell(5));
                String fechaNacimiento = dataFormatter.formatCellValue(fila.getCell(6));
                String telefonos = dataFormatter.formatCellValue(fila.getCell(7));

                LOG.info(nit);
                LOG.info(dpi);
                LOG.info(primerNombre);
                LOG.info(segundoNombre);
                LOG.info(primerApellido);
                LOG.info(segundoApellido);
                LOG.info(fechaNacimiento);
                LOG.info(telefonos);

            }

        }

    }

}
