package cn.granitech.business.plugins.expand;


/**
 * CrudService切面拓展接口
 * <p>
 * 插件中实现该接口，再将实现类注册进 CrudServiceAspect
 * 即可实现在插件中实现切面的业务逻辑
 */
public interface CrudAspectService {


    /**
     * 前置执行
     * @param name 方法名称
     * @param args 参数集合
     */
    void doBefore(String name, Object[] args);


    /**
     * 前置执行
     * 在doBefore之后执行
     * 执行完成后如果返回的数据不是null,将会终止业务逻辑，直接返回该方法的返回值
     * @param name 方法名称
     * @param args 参数集合
     * @return
     */
    Object doBeforeAndBreak(String name, Object[] args);

    /**
     * 后置执行
     */
    void doAfter(String name, Object[] args);


    /**
     * 环绕执行
     * @param name 方法名称
     * @param args 参数集合
     * @param proceed 返回参数
     * @return
     */
    Object doAround(String name, Object[] args, Object proceed);


}
