package org.ruikun.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC 配置
 */
@Configuration
@RequiredArgsConstructor
public class WebMvcConfig implements WebMvcConfigurer {

    private final FileUploadProperties fileUploadProperties;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // ===== 本地开发配置 =====
        // 将上传目录映射到 /uploads 路径，可以通过 http://localhost:8080/uploads/xxx 访问
        String uploadPath = fileUploadProperties.getBasePath();

        // Windows 路径处理
        if (uploadPath.contains(":")) {
            // Windows: E:/path 需要转换为 file:///E:/path
            uploadPath = uploadPath.replace("\\", "/");
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations("file:///" + uploadPath + "/");
        } else {
            // Linux/Unix 路径处理
            registry.addResourceHandler("/uploads/**")
                    .addResourceLocations("file:" + uploadPath + "/");
        }

        // ===== 生产服务器配置说明 =====
        // 如果使用 Nginx 映射静态资源，可以注释掉上面的代码
        // Nginx 配置示例：
        // location /uploads/ {
        //     alias /data/easymall/uploads/;
        // }
    }
}
