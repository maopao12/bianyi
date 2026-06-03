package com.itheima.bianyi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;

@SpringBootApplication
public class BianyiApplication {

    public static void main(String[] args) {
        SpringApplication.run(BianyiApplication.class, args);
    }

    @EventListener({ApplicationReadyEvent.class})
    public void applicationReadyEvent() {
        System.out.println("🚀 编译器后端服务已启动！正在为您自动打开浏览器...");
        String url = "http://localhost:8080";
        Runtime runtime = Runtime.getRuntime();
        try {
            String os = System.getProperty("os.name").toLowerCase();
            if (os.contains("win")) {
                runtime.exec("rundll32 url.dll,FileProtocolHandler " + url);
            } else if (os.contains("mac")) {
                runtime.exec("open " + url);
            }
        } catch (Exception e) {
            System.err.println("自动打开浏览器失败，请手动访问: " + url);
        }
    }
}