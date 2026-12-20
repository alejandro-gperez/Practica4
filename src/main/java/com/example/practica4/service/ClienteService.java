package com.example.practica4.service;

import java.io.IOException;
import java.io.InputStream;

import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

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

    /**
     * Método encargado de recibir un archivo como parámetro tipo MultipartFile y
     * procesarlo.
     * 
     * @param archivo se recibe un archivo de tipo MultipartFile, que será un .xlsx
     *                con información de clientes.
     * @throws IOException cuando ocurre un error en la lectura del archivo.
     */

    public void procesarArchivo(MultipartFile archivo) throws IOException {

        try (
                InputStream inputStream = archivo.getInputStream();
                Workbook workbook = new XSSFWorkbook(inputStream);
            ) {

            DataFormatter dataFormatter = new DataFormatter();

            Sheet hoja = workbook.getSheetAt(0);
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
