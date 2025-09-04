package cn.granitech.autoconfig.transaction;

import org.springframework.core.NamedThreadLocal;
import org.springframework.transaction.support.TransactionSynchronization;

import java.util.Map;
import java.util.Set;

/**
 * 事务管理器线程变量统一管理
 */
public class ThreadLocalHelper {

    public static final ThreadLocal<Map<Object, Object>> resources =
            new NamedThreadLocal<>("Transactional resources");

    public static final ThreadLocal<Set<TransactionSynchronization>> synchronizations =
            new NamedThreadLocal<>("Transaction synchronizations");

    public static final ThreadLocal<String> currentTransactionName =
            new NamedThreadLocal<>("Current transaction name");

    public static final ThreadLocal<Boolean> currentTransactionReadOnly =
            new NamedThreadLocal<>("Current transaction read-only status");

    public static final ThreadLocal<Integer> currentTransactionIsolationLevel =
            new NamedThreadLocal<>("Current transaction isolation level");

    public static final ThreadLocal<Boolean> actualTransactionActive =
            new NamedThreadLocal<>("Actual transaction active");

}
