package org.ruikun.config;

import org.flywaydb.core.Flyway;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class FlywayConfig {

    @Bean
    public Flyway flyway(DataSource dataSource) {
        Flyway flyway = Flyway.configure()
                .dataSource(dataSource)
                .locations("classpath:db/migration")
                .baselineOnMigrate(true)
                .encoding("UTF-8")
                .validateOnMigrate(true)
                .cleanDisabled(false)  // 允许 clean 操作（开发环境）
                .load();

        // 如果迁移失败，先修复再迁移
        try {
            flyway.migrate();
        } catch (Exception e) {
            // 迁移失败时，尝试修复
            flyway.repair();
            // 修复后重试迁移
            flyway.migrate();
        }

        return flyway;
    }
}
