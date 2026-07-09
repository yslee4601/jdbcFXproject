package com.shinhan.fx.common;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * 파일 저장/읽기 유틸 (할 일 #8: 국제환율 고시표 파일 저장 기능 재현).
 * - exports/ 폴더에 CSV 로 저장
 * - 저장한 CSV 를 다시 읽어 콘솔에 출력
 * UTF-8 + BOM 으로 저장해 Excel 에서 한글이 깨지지 않게 한다.
 */
public class FileExportUtil {

    private static final String EXPORT_DIR = "exports";
    private static final String BOM = "﻿";

    private FileExportUtil() {
    }

    /**
     * CSV 저장. header 와 rows 는 콤마로 join 한다.
     * @return 저장된 파일의 절대경로
     */
    public static String writeCsv(String fileName, String header, List<String> rows) {
        try {
            Path dir = Paths.get(EXPORT_DIR);
            Files.createDirectories(dir);
            Path file = dir.resolve(fileName);
            try (PrintWriter pw = new PrintWriter(
                    Files.newBufferedWriter(file, StandardCharsets.UTF_8))) {
                pw.print(BOM);
                pw.println(header);
                for (String row : rows) {
                    pw.println(row);
                }
            }
            return file.toAbsolutePath().toString();
        } catch (IOException e) {
            throw new AppException("파일 저장 실패: " + e.getMessage(), e);
        }
    }

    /** 저장된 CSV 파일을 한 줄씩 읽어 반환 (BOM 제거). */
    public static List<String> readLines(String filePath) {
        try {
            Path file = Paths.get(filePath);
            if (!Files.exists(file)) {
                throw new AppException("파일이 존재하지 않습니다: " + filePath);
            }
            try (BufferedReader br = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                return br.lines()
                         .map(l -> l.startsWith(BOM) ? l.substring(1) : l)
                         .toList();
            }
        } catch (IOException e) {
            throw new AppException("파일 읽기 실패: " + e.getMessage(), e);
        }
    }

    /** exports 폴더의 CSV 파일 목록. */
    public static List<String> listExports() {
        try {
            Path dir = Paths.get(EXPORT_DIR);
            if (!Files.exists(dir)) {
                return List.of();
            }
            try (var stream = Files.list(dir)) {
                return stream.filter(p -> p.toString().toLowerCase().endsWith(".csv"))
                             .map(p -> p.getFileName().toString())
                             .sorted()
                             .toList();
            }
        } catch (IOException e) {
            return List.of();
        }
    }

    public static String exportDir() {
        return Paths.get(EXPORT_DIR).toAbsolutePath().toString();
    }
}
