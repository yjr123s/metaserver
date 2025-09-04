package cn.granitech.business.task;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.constant.SystemEntityCodes;
import cn.granitech.variantorm.metadata.ID;
import cn.hutool.core.date.DateUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Date;

/**
 * 耗时操作可通过此类进行，例如大批量删除/修改等。此类提供了进度相关的约定，如总计执行条目，已完成条目/百分比等。
 * 继承此类应该处理线程的 <code>isInterrupted</code> 方法，以便任务可以被终止。
 * 使用此类应该总是使用 TaskExecutors 调用。
 *
 * @author KanXiangGui
 * @see TaskExecutors
 * @since 2023/8/28
 */
public abstract class HeavyTask<T> implements Runnable {

    private static final Logger log = LoggerFactory.getLogger(HeavyTask.class);

    volatile private boolean interrupt = false;

    volatile private boolean interruptState = false;

    private ID threadUser;

    // 要处理的数据总数量
    private int total = -1;
    // 完成数量
    private int completed = 0;
    // 成功数量
    private int succeeded = 0;

    final private Date beginTime;

    private Date completedTime;

    protected String errorMessage;

    protected HeavyTask() {
        this.beginTime = DateUtil.date();
    }

    public void setUser(ID user) {
        this.threadUser = user;
    }

    protected void setTotal(int total) {
        this.total = total;
    }

    protected void setCompleted(int completed) {
        this.completed = completed;
    }

    protected void addCompleted() {
        this.completed++;
    }

    protected Date getCompletedTime() {
        return completedTime;
    }

    public void setCompletedTime(Date completedTime) {
        this.completedTime = completedTime;
    }

    protected void addSucceeded() {
        succeeded++;
    }

    /**
     * 任务已耗时（ms）
     *
     * @return
     */
    public long getElapsedTime() {
        if (getCompletedTime() != null) {
            return getCompletedTime().getTime() - beginTime.getTime();
        } else {
            return DateUtil.date().getTime() - beginTime.getTime();
        }
    }

    /**
     * 总计数量
     *
     * @return
     */
    public int getTotal() {
        return total;
    }

    /**
     * 完成数量
     *
     * @return
     */
    public int getCompleted() {
        return completed;
    }

    /**
     * 完成进度百分比
     *
     * @return
     */
    public double getCompletedPercent() {
        if (total == -1 || completed == 0) {
            return 0;
        }
        if (completed >= total) {
            return 1;
        }
        return completed * 1d / total;
    }

    /**
     * 是否完成
     *
     * @return
     */
    public boolean isCompleted() {
        return getCompletedTime() != null || (total != -1 && getCompleted() >= getTotal());
    }

    /**
     * 成功数量
     *
     * @return
     */
    public int getSucceeded() {
        return succeeded;
    }

    /**
     * 错误消息（如有）
     *
     * @return
     */
    public String getErrorMessage() {
        return errorMessage;
    }

    // 中断处理。是否允许中断由子类决定（实现）

    public void interrupt() {
        this.interrupt = true;
    }

    protected boolean isInterrupt() {
        return interrupt;
    }

    protected void setInterrupted() {
        this.interruptState = true;
    }

    public boolean isInterrupted() {
        return interruptState;
    }

    @Override
    final public void run() {
        CallerContext callerContext = SpringHelper.getBean(CallerContext.class);
        if (this.threadUser != null) {
            callerContext.setCallerId(this.threadUser.getId());
        } else {
            callerContext.setCallerId(SystemEntityCodes.ADMIN_USER_ID);
        }

        try {
            execute();
        } catch (Exception ex) {
            log.error("Exception during task execute", ex);
            this.errorMessage = ex.getLocalizedMessage();
        } finally {
            completedAfter();
        }
    }

    /**
     * 子类复写此方法进行实际的任务执行。
     * 不建议直接调用此方法，如直接调用请处理好线程用户问题
     *
     * @return
     * @throws Exception
     */
    abstract protected T execute() throws Exception;

    /**
     * 子类应该在执行完毕后调用此方法。任何情况下，都应保证此方法被调用！
     */
    protected void completedAfter() {
        this.completedTime = DateUtil.date();
    }

    @Override
    public String toString() {
        return "HeavyTask#" + getClass().getSimpleName();
    }
}
