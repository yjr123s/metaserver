package cn.granitech.business.task;

/**
 * @Author KanXiangGui
 * @Date 2023/9/11
 * @Description
 */
public class TaskResultState {
    /**
     * 总数
     */
    private int total;
    /**
     * 进度
     */
    private double progress;
    /**
     * 完成数量
     */
    private int completed;
    /**
     * 成功数量
     */
    private int succeeded;
    /**
     * 是否完成
     *
     * @return
     */
    private boolean finish;
    /**
     * 是否打断
     */
    private boolean isInterrupted;
    /**
     * 任务已耗时（ms）
     */
    private long elapsedTime;
    /**
     * 错误消息（如有）
     */
    private String errorMessage;

    public TaskResultState(HeavyTask<?> task) {
        this.total = task.getTotal();
        this.progress = task.getCompletedPercent();
        this.completed = task.getCompleted();
        this.succeeded = task.getSucceeded();
        this.finish = task.isCompleted();
        this.isInterrupted = task.isInterrupted();
        this.elapsedTime = task.getElapsedTime();
        this.errorMessage = task.getErrorMessage();
    }

    public int getTotal() {
        return total;
    }

    public void setTotal(int total) {
        this.total = total;
    }

    public double getProgress() {
        return progress;
    }

    public void setProgress(double progress) {
        this.progress = progress;
    }

    public int getCompleted() {
        return completed;
    }

    public void setCompleted(int completed) {
        this.completed = completed;
    }

    public int getSucceeded() {
        return succeeded;
    }

    public void setSucceeded(int succeeded) {
        this.succeeded = succeeded;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public boolean isInterrupted() {
        return isInterrupted;
    }

    public void setInterrupted(boolean interrupted) {
        isInterrupted = interrupted;
    }

    public long getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(long elapsedTime) {
        this.elapsedTime = elapsedTime;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
}
