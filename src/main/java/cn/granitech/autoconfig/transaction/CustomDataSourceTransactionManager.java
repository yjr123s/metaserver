package cn.granitech.autoconfig.transaction;

import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.hutool.extra.spring.SpringUtil;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;

import javax.sql.DataSource;

public class CustomDataSourceTransactionManager extends DataSourceTransactionManager {

    public CustomDataSourceTransactionManager() {
        super();
    }

    public CustomDataSourceTransactionManager(DataSource dataSource) {
        super(dataSource);
    }

    @Override
    protected void doRollback(DefaultTransactionStatus status) {
        super.doRollback(status);
        SpringUtil.getBean(PersistenceManager.class).getQueryCache().doRollback();
    }
}
