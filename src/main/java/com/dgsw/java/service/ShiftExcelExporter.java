package com.dgsw.java.service;

import com.dgsw.java.domain.enums.ShiftStatus;
import com.dgsw.java.dto.response.ShiftDetailResponse;
import com.dgsw.java.dto.response.StudentResponse;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.DataFormat;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class ShiftExcelExporter {
    private static final List<String> HEADERS = List.of(
            "교시", "이동 실", "신청자", "참여 인원", "참여 명단", "사유", "현재 상태", "신청일시", "승인 교사", "승인 시각");
    private static final List<Integer> COLUMN_WIDTHS = List.of(14, 20, 23, 12, 52, 36, 14, 22, 18, 22);

    public byte[] write(List<ShiftDetailResponse> shifts) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("실이동 신청 내역");
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            CellStyle headerStyle = workbook.createCellStyle();
            headerStyle.setFont(headerFont);

            Row header = sheet.createRow(0);
            for (int column = 0; column < HEADERS.size(); column++) {
                Cell cell = header.createCell(column);
                cell.setCellValue(HEADERS.get(column));
                cell.setCellStyle(headerStyle);
                sheet.setColumnWidth(column, COLUMN_WIDTHS.get(column) * 256);
            }
            sheet.createFreezePane(0, 1);
            sheet.setAutoFilter(new CellRangeAddress(0, shifts.size(), 0, HEADERS.size() - 1));

            DataFormat format = workbook.createDataFormat();
            CellStyle dateTimeStyle = workbook.createCellStyle();
            dateTimeStyle.setDataFormat(format.getFormat("yyyy-mm-dd hh:mm"));

            for (int index = 0; index < shifts.size(); index++) {
                writeRow(sheet.createRow(index + 1), shifts.get(index), dateTimeStyle);
            }

            workbook.write(output);
            return output.toByteArray();
        } catch (IOException exception) {
            throw new UncheckedIOException("실이동 신청 엑셀 생성에 실패했습니다.", exception);
        }
    }

    private void writeRow(Row row, ShiftDetailResponse shift, CellStyle dateTimeStyle) {
        StudentResponse applicant = shift.getApplicant();
        List<StudentResponse> participants = new ArrayList<>(shift.getParticipants());
        if (participants.stream().noneMatch(student -> student.getId().equals(applicant.getId()))) {
            participants.addFirst(applicant);
        }

        row.createCell(0).setCellValue(shift.getCheckPoint().name());
        row.createCell(1).setCellValue(shift.getRoomName());
        row.createCell(2).setCellValue(formatStudent(applicant));
        row.createCell(3).setCellValue(participants.size());
        row.createCell(4).setCellValue(participants.stream().map(this::formatStudent).collect(Collectors.joining(", ")));
        row.createCell(5).setCellValue(shift.getReason());
        row.createCell(6).setCellValue(statusLabel(shift.getStatus()));

        Cell createdAt = row.createCell(7);
        createdAt.setCellValue(shift.getCreatedAt());
        createdAt.setCellStyle(dateTimeStyle);

        if (shift.getStatus() == ShiftStatus.APPROVED) {
            row.createCell(8).setCellValue(shift.getApproverName());
            Cell approvedAt = row.createCell(9);
            approvedAt.setCellValue(shift.getApprovedAt());
            approvedAt.setCellStyle(dateTimeStyle);
        }
    }

    private String formatStudent(StudentResponse student) {
        return "%d-%d-%02d %s".formatted(student.getGrade(), student.getClassNum(), student.getNumber(), student.getName());
    }

    private String statusLabel(ShiftStatus status) {
        return switch (status) {
            case PENDING -> "승인 대기";
            case APPROVED -> "승인";
            case REJECTED -> "거절";
        };
    }
}
