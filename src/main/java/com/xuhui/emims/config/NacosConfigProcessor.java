package com.xuhui.emims.config;

import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.exception.NacosException;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.env.EnvironmentPostProcessor;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.core.env.MapPropertySource;
import org.springframework.core.env.MutablePropertySources;
import org.springframework.core.env.PropertySource;
import org.yaml.snakeyaml.Yaml;

import java.util.Map;
import java.util.Properties;

public class NacosConfigProcessor implements EnvironmentPostProcessor {

    private static final String NACOS_SERVER = getEnvOrDefault("NACOS_SERVER", "101.132.173.51:8848");
    private static final String DATA_ID = getEnvOrDefault("NACOS_DATA_ID", "emims");
    private static final String GROUP = getEnvOrDefault("NACOS_GROUP", "DEFAULT_GROUP");
    private static final long TIMEOUT_MS = 5000;

    private static String getEnvOrDefault(String envKey, String defaultValue) {
        return System.getenv().getOrDefault(envKey, defaultValue);
    }

    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, SpringApplication application) {
        try {
            Properties props = new Properties();
            props.setProperty("serverAddr", NACOS_SERVER);

            // Nacos 登录凭证（通过环境变量配置，支持运行时修改）
            String nacosUsername = System.getenv("NACOS_USERNAME");
            String nacosPassword = System.getenv("NACOS_PASSWORD");
            if (nacosUsername != null && !nacosUsername.isEmpty()) {
                props.setProperty("username", nacosUsername);
            }
            if (nacosPassword != null && !nacosPassword.isEmpty()) {
                props.setProperty("password", nacosPassword);
            }

            ConfigService configService = NacosFactory.createConfigService(props);
            String content = configService.getConfig(DATA_ID, GROUP, TIMEOUT_MS);

            if (content != null && !content.isEmpty()) {
                Yaml yaml = new Yaml();
                Map<String, Object> nacosConfig = yaml.load(content);

                // Find the first YAML property source and add Nacos config BEFORE it.
                // We keep the YAML-like nested structure (don't flatten) so Spring Boot's
                // Binder can resolve @ConfigurationProperties correctly.
                String yamlSourceName = null;
                MutablePropertySources sources = environment.getPropertySources();
                for (PropertySource<?> ps : sources) {
                    if (ps.getName().contains(".yml")) {
                        yamlSourceName = ps.getName();
                        break;
                    }
                }

                if (yamlSourceName != null) {
                    sources.addBefore(yamlSourceName,
                            new MapPropertySource("nacos", nacosConfig));
                } else {
                    sources.addFirst(new MapPropertySource("nacos", nacosConfig));
                }

                System.out.println("[Nacos] 配置加载成功，来源: " + DATA_ID);
            }
        } catch (NacosException e) {
            System.err.println("[Nacos] 配置加载失败（使用本地配置作为回退）: " + e.getMessage());
        }
    }
}
