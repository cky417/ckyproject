package org.example;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class XinferenceChat {

    private static final String API_URL = "http://127.0.0.1:9997/v1/chat/completions";
    private static final String MODEL_NAME = "qwen2.5-instruct";

    public static String chat(String userMsg) {
        try {
            URL url = new URL(API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            conn.setDoOutput(true);

            // 构造请求（最安全，无转义问题）
            String jsonBody = "{\"model\":\"" + MODEL_NAME + "\","
                    + "\"messages\":[{\"role\":\"user\",\"content\":\"" + userMsg + "\"}]}";

            // 发送请求
            try (OutputStream os = conn.getOutputStream()) {
                os.write(jsonBody.getBytes(StandardCharsets.UTF_8));
            }

            // 读取返回结果
            BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            conn.disconnect();

            String json = response.toString();
            //System.out.println("=== 服务器完整返回 ===");
            //System.out.println(json);

            // 正确解析 content
            String target = "\"content\":\"";
            int index = json.indexOf(target);
            if (index == -1) return "解析失败，未找到回复";

            index += target.length();
            int end = json.indexOf("\"", index);
            return json.substring(index, end);

        } catch (Exception e) {
            e.printStackTrace();
            return "请求失败：" + e.getMessage();
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("===== 对话启动（输入exit退出） =====");

        while (true) {
            System.out.print("你：");
            String input = scanner.nextLine();
            if ("exit".equalsIgnoreCase(input)) break;

            String reply = chat(input);
            System.out.println("AI：" + reply + "\n");
        }
        scanner.close();
    }
}