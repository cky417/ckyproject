package org.example;


import org.json.JSONObject;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Scanner;

public class OllamaApiCall {
    private static final StringBuilder history = new StringBuilder();
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("===== Qwen2.5:7b 对话程序（输入 exit 退出）=====");

        while (true) {
            System.out.print("你的指令：");
            String input = scanner.nextLine().trim();

            if ("exit".equalsIgnoreCase(input)) {
                System.out.println("[" + now() + "] 对话结束");
                break;
            }
            if (input.isEmpty()) continue;

            try {
                history.append("用户：").append(input).append("\nAI：");

                // ========== 开始计时 ==========
                long start = System.currentTimeMillis();

                JSONObject reqJson = new JSONObject();
                reqJson.put("model", "qwen2.5:7b");
                reqJson.put("prompt", history.toString());
                reqJson.put("stream", false);

                HttpClient client = HttpClient.newHttpClient();
                HttpRequest request = HttpRequest.newBuilder()
                        .uri(URI.create("http://localhost:11434/api/generate"))
                        .header("Content-Type", "application/json")
                        .POST(HttpRequest.BodyPublishers.ofString(reqJson.toString()))
                        .build();

                HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
                JSONObject resJson = new JSONObject(response.body());
                String reply = resJson.optString("response", "未获取到回复");

                // ========== 结束计时 ==========
                long cost = System.currentTimeMillis() - start;

                // 输出：时间 + 回复 + 响应耗时
                System.out.println("AI [" + now() + "]：" + reply);
                System.out.println("【响应耗时：" + cost + " ms】\n");

                history.append(reply).append("\n");

            } catch (Exception e) {
                System.out.println("[" + now() + "] 请求出错：" + e.getMessage());
            }
        }
        scanner.close();
    }

    private static String now() {
        return LocalDateTime.now().format(formatter);
    }
}