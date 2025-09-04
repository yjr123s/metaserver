package cn.granitech.business.plugins.expand;

import cn.granitech.variantorm.metadata.ID;

public abstract class AssignAspectService implements CrudAspectService{


    @Override
    public void doBefore(String name, Object[] args) {
        doBefore((ID) args[0], (String) args[1]);
    }

    @Override
    public Object doBeforeAndBreak(String name, Object[] args) {
        return doBeforeAndBreak((ID) args[0], (String) args[1]);
    }

    @Override
    public void doAfter(String name, Object[] args) {
        doAfter((ID) args[0], (String) args[1]);
    }

    @Override
    public Object doAround(String name, Object[] args, Object proceed) {
        return doAround((ID) args[0], (String) args[1], proceed);
    }

    public abstract void doBefore(ID recordId, String deletedWith);

    public abstract Object doBeforeAndBreak(ID recordId, String deletedWith);

    public abstract void doAfter(ID recordId, String deletedWith);

    public abstract Object doAround(ID recordId, String deletedWith, Object proceed);



}
