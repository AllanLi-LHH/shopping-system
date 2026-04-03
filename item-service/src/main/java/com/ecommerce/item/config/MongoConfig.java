package com.ecommerce.item.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.mongodb.config.EnableMongoAuditing;

/**
 * MongoDB配置类
 * 启用审计功能，自动设置createdAt和updatedAt时间戳
 */
@Configuration
@EnableMongoAuditing
public class MongoConfig {
}
