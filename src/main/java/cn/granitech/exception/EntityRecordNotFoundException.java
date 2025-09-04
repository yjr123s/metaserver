package cn.granitech.exception;

/**
 * @Description:
 * @Author: VDP 思南
 * @Date: 2023/6/30 14:00
 * @Version: 1.0
 */

public class EntityRecordNotFoundException extends RuntimeException {

    public EntityRecordNotFoundException() {
    }

    public EntityRecordNotFoundException(String message) {
        super(message);
    }

    public EntityRecordNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

    public EntityRecordNotFoundException(Throwable cause) {
        super(cause);
    }


}
