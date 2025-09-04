package cn.granitech.business.plugins.expand;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.web.pojo.Cascade;

import java.util.List;
import java.util.Map;

public abstract class DeleteAspectService implements CrudAspectService {


    @Override
    public void doBefore(String name, Object[] args) {
        doBefore((ID) args[0], (ID) args[1], (ID) args[2]);
    }

    @Override
    public Object doBeforeAndBreak(String name, Object[] args) {
        return doBeforeAndBreak((ID) args[0], (ID) args[1], (ID) args[2]);
    }

    @Override
    public void doAfter(String name, Object[] args) {
        doAfter((ID) args[0], (ID) args[1], (ID) args[2]);
    }

    @Override
    public Object doAround(String name, Object[] args, Object proceed) {
        return doAround((ID) args[0], (ID) args[1], (ID) args[2], proceed);
    }

    public abstract void doBefore(ID recordId, ID toUserId, ID toDepartment);

    public abstract Object doBeforeAndBreak(ID recordId, ID toUserId, ID toDepartment);

    public abstract void doAfter(ID recordId, ID toUserId, ID toDepartment);

    public abstract Object doAround(ID recordId, ID toUserId, ID toDepartment, Object proceed);


}
