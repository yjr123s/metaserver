package cn.granitech.web.constant;

import org.springframework.util.ObjectUtils;

/**
 * 食堂管理sql
 */
public class CanteenWarehousingSql {

    public static String queryPurchaseReceiptDetailsSql(Object startDateTime, Object endDateTime, Integer pageNum, Integer pageSize) {
        StringBuilder sqlBuilder = new StringBuilder();
        sqlBuilder.append("SELECT item.*,depot.c_depot_name,unit.c_unit_name,material.c_material_name,supplier.c_supplier_name ")
                .append("FROM t_canteen_purchase_inv_head as head ")
                .append("inner join t_canteen_purchase_inv_item as item on head.canteen_purchase_inv_headid=item.mdcanteen_purchase_inv_headid and item.isdeleted=0 ")
                .append("left join t_canteen_material as material on item.c_select_material=material.canteen_materialid and material.isdeleted=0 ")
                .append("left join t_canteen_depot as depot on item.c_depot_id=depot.canteen_depotid and depot.isdeleted=0 ")
                .append("left join t_canteen_supplier as supplier on item.c_supplier_id=supplier.canteen_supplierid and supplier.isdeleted=0 ")
                .append("left join t_canteen_unit as unit on item.c_unit_id=unit.canteen_unitid and unit.isdeleted=0 ")
                .append("where head.isdeleted=0 ");

        if (!(ObjectUtils.isEmpty(startDateTime) && ObjectUtils.isEmpty(endDateTime))) {
            sqlBuilder.append(String.format("and head.c_oper_time BETWEEN '%s' and '%s' ", startDateTime, endDateTime));
        }

        // 添加排序
        sqlBuilder.append("order by head.c_oper_time desc");

        // 如果提供了分页参数，则添加分页逻辑
        if (pageNum != null && pageSize != null) {
            int offset = (pageNum - 1) * pageSize;
            sqlBuilder.append(String.format(" LIMIT %d OFFSET %d", pageSize, offset));
        }

        return sqlBuilder.toString();
    }

    // 获取总记录数的方法
    public static String getPurchaseReceiptDetailsTotalCountSql(Object startDateTime, Object endDateTime) {
        return "SELECT COUNT(*) as totalCount FROM t_canteen_purchase_inv_head as head "
                + "inner join t_canteen_purchase_inv_item as item on head.canteen_purchase_inv_headid=item.mdcanteen_purchase_inv_headid and item.isdeleted=0 "
                + "WHERE head.isdeleted=0 "
                + (ObjectUtils.isEmpty(startDateTime) || ObjectUtils.isEmpty(endDateTime) ? "" : "AND head.c_oper_time BETWEEN '" + startDateTime + "' AND '" + endDateTime + "'");
    }

    public static String otherPurchaseDetailsSql(Object startDateTime, Object endDateTime, Integer pageNum, Integer pageSize) {
        StringBuilder sqlBuilder = new StringBuilder();

        sqlBuilder.append("SELECT item.*, depot.c_depot_name, unit.c_unit_name, material.c_material_name ")
                .append("FROM t_canteen_other_in_head AS head ")
                .append("INNER JOIN t_canteen_other_in_item AS item ON item.mdcanteen_other_in_headid = head.canteen_other_in_headid AND item.isdeleted = 0 ")
                .append("left JOIN t_canteen_material AS material ON item.c_material_id = material.canteen_materialid AND material.isdeleted = 0 ")
                .append("left JOIN t_canteen_depot AS depot ON item.c_depot_id = depot.canteen_depotid AND depot.isdeleted = 0 ")
                .append("left JOIN t_canteen_unit AS unit ON item.c_unit_id = unit.canteen_unitid AND unit.isdeleted = 0 ")
                .append("WHERE head.isdeleted = 0 ");

        if (!(ObjectUtils.isEmpty(startDateTime) && ObjectUtils.isEmpty(endDateTime))) {
            sqlBuilder.append(String.format(" AND head.c_oper_time BETWEEN '%s' AND '%s'", startDateTime, endDateTime));
        }

        sqlBuilder.append(" ORDER BY head.c_oper_time DESC ");

        // 如果提供了分页参数，则添加 LIMIT/OFFSET
        if (pageNum != null && pageSize != null && pageNum > 0 && pageSize > 0) {
            int offset = (pageNum - 1) * pageSize;
            sqlBuilder.append(String.format(" LIMIT %d OFFSET %d", pageSize, offset));
        }

        return sqlBuilder.toString();
    }
    public static String getOtherPurchaseDetailsTotalCountSql(Object startDateTime, Object endDateTime) {
        return "SELECT COUNT(*) as totalCount FROM t_canteen_other_in_head as head "
                + "inner join t_canteen_other_in_item as item on head.canteen_other_in_headid=item.mdcanteen_other_in_headid and item.isdeleted=0 "
                + "WHERE head.isdeleted=0 "
                + (ObjectUtils.isEmpty(startDateTime) || ObjectUtils.isEmpty(endDateTime) ? "" : "AND head.c_oper_time BETWEEN '" + startDateTime + "' AND '" + endDateTime + "'");
    }
}
