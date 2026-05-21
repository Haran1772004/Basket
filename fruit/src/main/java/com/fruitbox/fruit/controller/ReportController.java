package com.fruitbox.fruit.controller;

import com.fruitbox.fruit.service.ExcelReportService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.time.LocalDate;

@RestController
@RequestMapping("/api/v1/admin/reports")
@PreAuthorize("hasRole('ADMIN')") // Only Admins can download reports
public class ReportController {

    @Autowired
    private ExcelReportService excelReportService;

    @GetMapping({"/preparation/tomorrow", "/preparation"})
    public ResponseEntity<byte[]> downloadPreparationReport() {
        try {
            byte[] excelFile = excelReportService.generateTomorrowPreparationReport();

            // Set the filename
            String fileName = "Preparation_Report_" + LocalDate.now().plusDays(1) + ".xlsx";

            // Instruct the browser to download the file instead of displaying text
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
            headers.setContentDispositionFormData("attachment", fileName);
            headers.setCacheControl("must-revalidate, post-check=0, pre-check=0");

            return new ResponseEntity<>(excelFile, headers, HttpStatus.OK);

        } catch (IOException e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}