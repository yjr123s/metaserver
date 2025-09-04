package cn.granitech.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 集合相关工具类
 */
public class CollectHelper {


    /**
     * 在尽可能少地修改已有数据排序值的情况下，对数据的排序值做更新。
     *
     * @param displayOrderList 排序值集合
     * @param scale            排序值保留小数位数
     */
    public static void buildDisplayOrder(List<BigDecimal> displayOrderList, int scale) {
        if (displayOrderList == null || displayOrderList.isEmpty()) {
            return;
        }
        int begin = 0;
        while (begin < displayOrderList.size()) {
            if (displayOrderList.get(begin) != null) {
                begin++;
                continue;
            }
            int end = begin + 1;
            while (end < displayOrderList.size()) {
                if (displayOrderList.get(end) != null) {
                    break;
                }
                end++;
            }

            BigDecimal displayOrder = begin == 0 ? BigDecimal.ZERO : displayOrderList.get(begin - 1);

            BigDecimal difference = end >= displayOrderList.size() ? BigDecimal.valueOf(10) : (displayOrderList.get(end).subtract(displayOrder).divide((BigDecimal.valueOf(end - begin + 1)), scale, RoundingMode.DOWN));
            if (difference.compareTo(BigDecimal.ZERO) == 0) {
                //排序值无法继续拆分，重置排序值
                begin = 0;
                end = displayOrderList.size();
                displayOrder = BigDecimal.ZERO;
                difference = BigDecimal.valueOf(10);
            }
            for (int i = begin; i < end; i++) {
                displayOrder = displayOrder.add(difference);
                displayOrderList.set(i, displayOrder);
            }
            begin = end;
        }
    }

    public static List<Map<String, Object>> splitMapIntoBatches(Map<String, ?> sourceMap, int batchSize) {
        List<Map<String, Object>> batches = new ArrayList<>();
        Iterator<? extends Map.Entry<String, ?>> iterator = sourceMap.entrySet().iterator();
        Map<String, Object> currentBatch = new HashMap<>(batchSize);
        while (iterator.hasNext()) {
            Map.Entry<String, ?> entry = iterator.next();
            currentBatch.put(entry.getKey(), entry.getValue());
            if (currentBatch.size() == batchSize) {
                batches.add(currentBatch);
                currentBatch = new HashMap<>(batchSize);
            }
        }
        if (!currentBatch.isEmpty()) {
            batches.add(currentBatch);
        }
        return batches;
    }

}
