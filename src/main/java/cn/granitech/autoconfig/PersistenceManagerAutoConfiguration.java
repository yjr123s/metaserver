package cn.granitech.autoconfig;

import cn.granitech.business.query.QueryHelper;
import cn.granitech.business.service.cache.QueryCacheImpl;
import cn.granitech.util.RedisUtil;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.persistence.impl.PersistenceManagerImpl;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.annotation.Resource;
import javax.sql.DataSource;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2020/8/21 12:28
 * @Version: 1.0
 */

@Configuration
@EnableConfigurationProperties
public class PersistenceManagerAutoConfiguration {

    @Resource
    DataSource dataSource;

    @Resource
    RedisUtil redisUtil;

    @Resource
    DatabaseConfig databaseConfig;


    @Bean
    PersistenceManager persistenceManager() {
        PersistenceManagerImpl persistenceManager = new PersistenceManagerImpl(dataSource,new QueryHelper(databaseConfig.getDataBaseType().getName(),databaseConfig.getDatabaseName()));
        persistenceManager.setQueryCache(new QueryCacheImpl(redisUtil,persistenceManager));
        return persistenceManager;
    }

}
