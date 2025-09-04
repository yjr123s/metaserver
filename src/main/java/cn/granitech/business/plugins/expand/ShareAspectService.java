package cn.granitech.business.plugins.expand;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.Cascade;

import java.util.List;

public abstract class ShareAspectService implements CrudAspectService{


    @Override
    public void doBefore(String name, Object[] args) {
        doBefore((List<String>) args[0], (List<String>) args[1],(List<Cascade>) args[2], (boolean) args[3]);
    }

    @Override
    public Object doBeforeAndBreak(String name, Object[] args) {
        return doBeforeAndBreak((List<String>) args[0], (List<String>) args[1],(List<Cascade>) args[2], (boolean) args[3]);
    }

    @Override
    public void doAfter(String name, Object[] args) {
        doAfter((List<String>) args[0], (List<String>) args[1],(List<Cascade>) args[2], (boolean) args[3]);
    }

    @Override
    public Object doAround(String name, Object[] args, Object proceed) {
        return doAround((List<String>) args[0], (List<String>) args[1],(List<Cascade>) args[2], (boolean) args[3], proceed);
    }

    public abstract void doBefore(List<String> shareRecordsId, List<String> shareUsersId, List<Cascade> cascades, boolean withUpdate);

    public abstract Object doBeforeAndBreak(List<String> shareRecordsId, List<String> shareUsersId, List<Cascade> cascades, boolean withUpdate);

    public abstract void doAfter(List<String> shareRecordsId, List<String> shareUsersId, List<Cascade> cascades, boolean withUpdate);

    public abstract Object doAround(List<String> shareRecordsId, List<String> shareUsersId, List<Cascade> cascades, boolean withUpdate, Object proceed);



}
