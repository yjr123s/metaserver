package cn.granitech.business.plugins.expand;


import java.util.Map;

public abstract class SaveAspectService implements CrudAspectService {


    @Override
    public void doBefore(String name, Object[] args) {
        doBefore((String) args[0],(String) args[1],(Map<String, Object>) args[2]);
    }

    @Override
    public Object doBeforeAndBreak(String name, Object[] args) {
        return doBeforeAndBreak((String) args[0],(String) args[1],(Map<String, Object>) args[2]);
    }

    @Override
    public void doAfter(String name, Object[] args) {
        doAfter((String) args[0],(String) args[1],(Map<String, Object>) args[2]);
    }

    @Override
    public Object doAround(String name, Object[] args, Object proceed) {
        return doAround((String) args[0],(String) args[1],(Map<String, Object>) args[2],proceed);
    }

    public abstract void doBefore(String entityName, String recordId, Map<String, Object> dataMap);

    public abstract Object doBeforeAndBreak(String entityName, String recordId, Map<String, Object> dataMap);

    public abstract void doAfter(String entityName, String recordId, Map<String, Object> dataMap);

    public abstract Object doAround(String entityName, String recordId, Map<String, Object> dataMap, Object proceed);

}
