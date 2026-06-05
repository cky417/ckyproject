package org.example;

import java.io.*;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class CsvReader {

    private final String delimiter;
    private final Charset charset;

    public CsvReader() {
        this(",", StandardCharsets.UTF_8);
    }

    public CsvReader(String delimiter, Charset charset) {
        this.delimiter = delimiter;
        this.charset = charset;
    }

    public List<String[]> readFile(String filePath) {
        List<String[]> csvList = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filePath), charset))) {
            String line;
            while ((line = br.readLine()) != null) {
                csvList.add(line.split(delimiter));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return csvList;
    }

    public static void main(String[] args) {
        CsvReader csvReader = new CsvReader(",", Charset.forName("GBK"));
        List<String[]> csvData = csvReader.readFile("E:/pythonApp/第九周作业/test2.csv");
        for (String[] rowData : csvData) {
            for (String data : rowData) {
                System.out.print(data + "\t");
            }
            System.out.println();
        }
    }
}
