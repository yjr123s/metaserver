package cn.granitech.autoconfig.transaction;

import cn.granitech.variantorm.persistence.PersistenceManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.annotation.Resource;

@Configuration
@EnableTransactionManagement
public class TransactionConfig {


    @Resource
    PersistenceManager pm;

    @Bean
    public PlatformTransactionManager platformTransactionManager() {
        return new CustomDataSourceTransactionManager(pm.getDataSource());
    }
}