package com.fruitbox.fruit.service;

import com.fruitbox.fruit.entity.Order;
import com.fruitbox.fruit.repository.OrderRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExcelReportService {

    @Autowired
    private OrderRepository orderRepository;

    public byte[] generateTomorrowPreparationReport() throws IOException {
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        
        // Fetch all orders that need to be delivered tomorrow
        List<Order> tomorrowOrders = orderRepository.findByDeliveryDate(tomorrow);

        // Create a new Excel Workbook in memory
        try (Workbook workbook = new XSSFWorkbook(); 
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {

            Sheet sheet = workbook.createSheet("Preparation Report - " + tomorrow.toString());

            // 1. Create Header Row
            Row headerRow = sheet.createRow(0);
            String[] columns = {"Order #", "Customer Name", "Delivery Address", "Delivery Time", "Fruit Box Type", "Subscription Type"};
            
            // Add some basic styling to the header
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < columns.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(columns[i]);
                cell.setCellStyle(headerStyle);
            }

            // 2. Populate Data Rows
            int rowIdx = 1;
            for (Order order : tomorrowOrders) {
                Row row = sheet.createRow(rowIdx++);

                row.createCell(0).setCellValue(order.getOrderNumber());
                String fullName = order.getUser().getFirstName() + " " + order.getUser().getLastName();
                row.createCell(1).setCellValue(fullName);
                row.createCell(2).setCellValue(order.getDeliveryAddress());
                row.createCell(3).setCellValue(order.getDeliveryTime() != null ? order.getDeliveryTime() : "Anytime");
                
                if (order.getSubscription() != null) {
                    row.createCell(4).setCellValue(order.getSubscription().getFruitBox().getName());
                    row.createCell(5).setCellValue(order.getSubscription().getSubscriptionType().name());
                } else {
                    row.createCell(4).setCellValue("N/A");
                    row.createCell(5).setCellValue("ONE-TIME");
                }
            }

            // Auto-size columns to fit the text perfectly
            for (int i = 0; i < columns.length; i++) {
                sheet.autoSizeColumn(i);
            }

            // Write the data to the ByteArrayOutputStream
            workbook.write(out);
            return out.toByteArray();
        }
    }
}