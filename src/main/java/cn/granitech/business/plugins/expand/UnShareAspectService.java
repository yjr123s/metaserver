package cn.granitech.business.plugins.expand;

import cn.granitech.variantorm.metadata.ID;

import java.util.List;

public abstract class UnShareAspectService implements CrudAspectService{


    @Override
    public void doBefore(String name, Object[] args) {
        doBefore((Integer) args[0], (List<String>) args[1],(List<String>) args[2]);
    }

    @Override
    public Object doBeforeAndBreak(String name, Object[] args) {
        return doBeforeAndBreak((Integer) args[0], (List<String>) args[1],(List<String>) args[2]);
    }

    @Override
    public void doAfter(String name, Object[] args) {
        doAfter((Integer) args[0], (List<String>) args[1],(List<String>) args[2]);
    }

    @Override
    public Object doAround(String name, Object[] args, Object proceed) {
        return doAround((Integer) args[0], (List<String>) args[1],(List<String>) args[2], proceed);
    }

    public abstract void doBefore(Integer userType, List<String> shareRecordsId, List<String> shareUsersId);

    public abstract Object doBeforeAndBreak(Integer userType, List<String> shareRecordsId, List<String> shareUsersId);

    public abstract void doAfter(Integer userType, List<String> shareRecordsId, List<String> shareUsersId);

    public abstract Object doAround(Integer userType, List<String> shareRecordsId, List<String> shareUsersId, Object proceed);



}
