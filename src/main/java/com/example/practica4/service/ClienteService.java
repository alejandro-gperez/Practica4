package com.example.practica4.service;

import java.io.IOException;
import java.io.InputStream;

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

            String luis = workbook.getSheetAt(0).getRow(1).getCell(2).getStringCellValue();
            LOG.info(luis);

        }

    }

}
