package cn.granitech.web.constant;

import java.util.Arrays;
import java.util.Collections;
import java.util.stream.Collectors;

/**
 * 单位卡片sql
 */
public class UnitCardSql {
    //查询单位id sql
    public static String queryUnitIdSql(String departmentId) {
        return String.format("select unitid from t_unit where c_dept_id='%s'", departmentId);
    }

    //单位基本信息 面积 自己房间面积和子级的面积总和
    public static String unitInformationSql(String unitId){
        return java.lang.String.format(
                "SELECT \n" +
                        "\t\tSUM(CASE WHEN room_type.real_estate_room_typeid =\n" +
                        "\t\t (select real_estate_room_typeid from t_real_estate_room_type where c_type_name='办公室')\n" +
                        "\t\t\tTHEN room.c_used_area ELSE 0 END) AS sum_building_area,\n" +
                        "    SUM(room.c_building_area) AS gross_floor_area,\n" +
                        "    SUM(room.c_used_area) AS sum_usable_area,\n" +
                        "    COUNT(DISTINCT l.real_estate_locatedid) AS located_count\n" +
                        "FROM \n" +
                        "    t_unit u\n" +
                        "LEFT JOIN \n" +
                        "    t_real_estate_room room\n" +
                        "ON \n" +
                        "    room.c_use_unit_id = u.unitid \n" +
                        "    AND room.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "    t_real_estate_room_type room_type\n" +
                        "ON \n" +
                        "    room.c_room_type = room_type.real_estate_room_typeid \n" +
                        "    AND room_type.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "  t_real_estate_located l ON l.c_unit_id = u.unitid AND l.isdeleted = 0 and l.c_audit_status = 2 " +
                        "WHERE \n" +
                        "    (u.unitid = '%s' \n" +
                        "\t\tor  u.c_parent_id='%s') and u.isdeleted=0",unitId,unitId

        );
    }
    //查询当前单位父级 以及类别等信息
    public static String queryUnitInformation(String unitId){
        return String.format("SELECT \n" +
                "child.c_unified_credit_code,\n"+
                "child.c_longitude,\n"+
                "child.c_latitude,\n"+
                "child.c_unit_picture,\n"+
                "child.c_sequence_type,\n" +
                "child.c_level,\n" +
                "child.c_unit_type,\n" +
                "child.c_administrative_code,\n" +
                "child.c_urban_area,\n" +
                "parent.unitid as parent_id,\n" +
                "    child.c_unit_name AS unit_name,\n" +
                "    parent.c_unit_name AS parent_unit_name\n" +
                "FROM t_unit child\n" +
                "LEFT JOIN t_unit parent ON child.c_parent_id = parent.unitid\n" +
                "WHERE child.unitid = '%s';", unitId);
    }
    //查询指定单位的下的子单位基本信息sql 单位台账
    public static String subunitBasicInformation(String unitId,Integer pageSize,Integer pageNo){
        int offset = (pageNo - 1) * pageSize;
        return java.lang.String.format("WITH room_stats AS (\n" +
                "    SELECT \n" +
                "        room.c_use_unit_id,\n" +
                "        COALESCE(COUNT(room.real_estate_roomid), 0) AS number_of_rooms,\n" +
                "        COALESCE(SUM(room.c_building_area), 0) AS sum_building_area,\n" +
                "        COALESCE(SUM(room.c_used_area), 0) AS sum_used_area,\n" +
                "        room_type.c_type_name,\n" +
                "        room_type.c_type_classify\n" +
                "    FROM \n" +
                "        t_real_estate_room_type AS room_type\n" +
                "    INNER JOIN \n" +
                "        t_real_estate_room AS room\n" +
                "        ON room.c_room_type = room_type.real_estate_room_typeid\n" +
                "        AND room.isdeleted = 0\n" +
                "    WHERE \n" +
                "        room_type.c_parent_id IS NULL \n" +
                "        AND room_type.isdeleted = 0\n" +
                "    GROUP BY \n" +
                "        room.c_use_unit_id,\n" +
                "        room_type.c_type_name, \n" +
                "        room_type.c_type_classify\n" +
                ")\n" +
                "\n" +
                "SELECT \n" +
                "    unit1.unitid AS unitid,\n" +
                "    unit1.c_unit_name AS using_unit,\n" +
                "\t\tunit1.c_main_located,\n" +
                "    located.c_address,\n" +
                "    STRING_AGG(DISTINCT unit2.c_unit_name, ', ') AS owner_units,\n" +
                "    COALESCE(rs.number_of_rooms, 0) AS number_of_rooms,\n" +
                "    COALESCE(rs.sum_building_area, 0) AS sum_building_area,\n" +
                "    COALESCE(rs.sum_used_area, 0) AS sum_used_area,\n" +
                "    rs.c_type_name,\n" +
                "    rs.c_type_classify\n" +
                "FROM \n" +
                "    t_unit AS unit1\n" +
                "LEFT JOIN \n" +
                "    t_real_estate_located AS located\n" +
                "    ON located.real_estate_locatedid = unit1.c_main_located\n" +
                "    AND located.isdeleted = 0 \n" +
                "    AND located.c_audit_status = 2\n" +
                "LEFT JOIN \n" +
                "    t_real_warrant_management AS warrant\n" +
                "    ON unit1.c_main_located = warrant.c_located_address\n" +
                "    AND warrant.isdeleted = 0 \n" +
                "    AND warrant.c_audit_status = 3\n" +
                "LEFT JOIN \n" +
                "    t_unit AS unit2\n" +
                "    ON warrant.c_name_of_ownership_unit = unit2.unitid\n" +
                "    AND unit2.isdeleted = 0\n" +
                "LEFT JOIN \n" +
                "    room_stats AS rs\n" +
                "    ON rs.c_use_unit_id = unit1.unitid\n" +
                "WHERE \n" +
                "    (unit1.c_parent_id = '%s' or unit1.unitid='%s')\n" +
                "    and number_of_rooms !=0  AND unit1.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    unit1.c_unit_name, \n" +
                "    unit1.unitid,\n" +
                "\t\tunit1.c_main_located,\n" +
                "    located.c_address,\n" +
                "    rs.number_of_rooms,\n" +
                "    rs.sum_building_area,\n" +
                "    rs.sum_used_area,\n" +
                "    rs.c_type_name,\n" +
                "    rs.c_type_classify\n" +
            "ORDER BY \n" +
                        "    CASE \n" +
                        "        WHEN unit1.unitid = '%s' THEN 0 \n" +
                        "        ELSE 1 \n" +
                        "    END,\n" +
                        "    unit1.c_unit_name ASC \n"+
                "LIMIT %d OFFSET %d;",unitId,unitId,unitId,pageSize,offset);
    }


    //查询指定单位下的 使用面积等面积...
    public static String unitUsableAreaEtc(String unitId){
        return java.lang.String.format("SELECT \n" +
                "    COALESCE(COUNT(room.real_estate_roomid), 0) AS number_of_rooms,\n" +
                "    COALESCE(SUM(room.c_building_area), 0) AS sum_building_area,\n" +
                "    COALESCE(SUM(room.c_used_area), 0) AS sum_used_area,\n" +
                "    room_type.c_type_name,\n" +
                "    room_type.c_type_classify\n" +
                "FROM \n" +
                "    t_real_estate_room_type AS room_type\n" +
                "inner JOIN \n" +
                "    t_real_estate_room AS room\n" +
                "    ON room.c_room_type = room_type.real_estate_room_typeid\n" +
                "    AND room.isdeleted = 0\n" +
                "    AND room.c_use_unit_id = '%s'\n" +
                "WHERE \n" +
                "    room_type.c_parent_id IS NULL \n" +
                "    AND room_type.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    room_type.c_type_name, room_type.c_type_classify;",unitId);
    }
    //查询各房间使用状态sql
    public static String roomUsageStatusSql(String departmentId) {
        return java.lang.String.format("SELECT \n" +
                "    COUNT(*) AS num,\n" +
                "    room.c_use_status AS use_status,\n" +
                "    SUM(room.c_used_area) AS sum_used_area\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "INNER JOIN \n" +
                "    t_real_estate_room AS room\n" +
                "ON \n" +
                "    unit.unitid = room.c_use_unit_id and room.isdeleted=0\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0\n" +
                "    AND unit.c_parent_id = '%s'\n" +
                "GROUP BY \n" +
                "    room.c_use_status;", departmentId);
    }
    //查询下级单位权属信息sql
    public static String ownershipInformationSql(String departmentId, Integer pageNo, Integer pageSize) {
        int offset = (pageNo - 1) * pageSize;
        return java.lang.String.format("select unit.unitid,warrant.real_warrant_managementid,unit.c_unit_name,warrant.c_warrant_type,warrant.c_certified_address,warrant.c_land_area,warrant.c_floor_area,c_warrant_number from t_unit as  unit\n" +
                "inner JOIN t_real_warrant_management as warrant\n" +
                "on unit.unitid=warrant.c_name_of_ownership_unit and warrant.isdeleted=0 and warrant.c_audit_status=3\n" +
                "where unit.isdeleted =0 and unit.c_parent_id='%s' LIMIT %d OFFSET %d;", departmentId,pageSize,offset);
    }
    //查询下级单位权属信息总记录
    public static String ownershipInformationTotalSql(String departmentId){
        return String.format("select count(*) as total from t_unit as  unit\n" +
                "inner JOIN t_real_warrant_management as warrant\n" +
                "on unit.unitid=warrant.c_name_of_ownership_unit and warrant.isdeleted=0 and warrant.c_audit_status=3\n" +
                "where unit.isdeleted =0 and unit.c_parent_id='%s'", departmentId);
    }
    //查询下级单位出租出借信息
    public static String rentalAndLendingInformationSql(String departmentId, Integer pageNo, Integer pageSize){
        int offset = (pageNo - 1) * pageSize;
        return String.format("SELECT \n" +
                "    borrowing.real_estate_rentingid,\n" +
                "    unit.unitid as unit_id,\n" +
                "    unit.c_unit_name,\n" +
                "    borrowing.c_name_of_rental_unit,\n" +
                "    borrowing.c_usage_mode,\n" +
                "    borrowing.c_rental_address,\n" +
                "    CONCAT_WS(' - ', borrowing.c_starting_time::TEXT, borrowing.c_end_time::TEXT) AS rental_period,\n" +
                "    borrowing.c_rental_land_area,\n" +
                "    borrowing.c_rental_housing_area,\n" +
                "    borrowing.c_annual_rent\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "INNER JOIN \n" +
                "    t_real_estate_renting AS borrowing\n" +
                "ON \n" +
                "    unit.unitid = borrowing.c_rental_units\n" +
                "    AND borrowing.isdeleted = 0\n" +
                "    AND borrowing.c_state = 3\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0\n" +
                "    AND unit.c_parent_id = '%s'\n" +
                "ORDER BY \n" +
                "    unit.unitid\n" +
                "LIMIT %d OFFSET %d;",departmentId,pageSize,offset);

    }
    //查询下级出租出借总记录数
    public static String rentalAndLendingInformationTotalSql(String departmentId){
        return String.format("SELECT \n" +
                "count(*) as total\n" +
                "FROM \n" +
                "  t_unit AS unit\n" +
                "inner JOIN \n" +
                "  t_real_estate_renting AS borrowing\n" +
                "ON \n" +
                "  unit.unitid = borrowing.c_rental_units\n" +
                "  AND borrowing.isdeleted = 0 \n" +
                "  AND borrowing.c_state = 3\n" +
                "WHERE \n" +
                "  unit.isdeleted = 0 \n" +
                "  AND unit.c_parent_id = '%s'",departmentId);
    }
    //查询下级单位租用借用信息
    public static String rentalAndBorrowingInformationSql(String departmentId, Integer pageNo, Integer pageSize){
        int offset = (pageNo - 1) * pageSize;
        return String.format("SELECT \n" +
                "borrowing.real_estate_renting_borrowingid,"+
                "    unit.unitid as unit_id,\n" +
                "    unit.c_unit_name,\n" +
                "    borrowing.c_usage_mode,\n" +
                "    located.c_address,\n" +
                "    CONCAT_WS(' - ', borrowing.c_starting_time::TEXT, borrowing.c_end_time::TEXT) AS rental_period, \n" +
                "    borrowing.c_leased_land_area,\n" +
                "    borrowing.c_rental_housing_area,\n" +
                "    borrowing.c_annual_rent\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "inner JOIN \n" +
                "    t_real_estate_renting_borrowing AS borrowing\n" +
                "    ON unit.unitid = borrowing.c_rental_unit \n" +
                "    AND borrowing.c_state = 1 and borrowing.isdeleted=0\n" +
                "LEFT JOIN \n" +
                "    t_real_estate_located AS located \n" +
                "    ON borrowing.c_location_address = located.real_estate_locatedid \n" +
                "    AND located.isdeleted = 0 \n" +
                "    AND located.c_audit_status = 2\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0 \n" +
                "    AND unit.c_parent_id = '%s'\n" +
                "ORDER BY \n" +
                "    unit.unitid \n" +
                "LIMIT %d OFFSET %d;",departmentId,pageSize,offset);

    }
    //查询下级单位租用借用总记录数
    public static String rentalAndBorrowingInformationTotalSql(String departmentId){
        return String.format("SELECT \n" +
                "    count(*) as total\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "inner JOIN \n" +
                "    t_real_estate_renting_borrowing AS borrowing\n" +
                "    ON unit.unitid = borrowing.c_rental_unit \n" +
                "    AND borrowing.c_state = 1\n" +
                "left JOIN \n" +
                "    t_real_estate_located AS located \n" +
                "    ON borrowing.c_location_address = located.real_estate_locatedid \n" +
                "    AND located.isdeleted = 0 \n" +
                "    AND located.c_audit_status = 2\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0 \n" +
                "    AND unit.c_parent_id = '%s'\n",departmentId);
    }
    // 查询下级单位 所属单位情况
    public static String unitSituationSql(String departmentId,Integer pageNo,Integer pageSize){
        int offset = (pageNo - 1) * pageSize;
        return String.format("SELECT \n" +
                "    realestate.vehicle_unit_rank_realestateid,\n" +
                "    unit.unitid AS unit_id,\n" +
                "    unit.c_unit_name, \n" +
                "    unit.c_business_type, \n" +
                "   located.c_address as c_main_located, \n" +
                "    unit.c_level, \n" +
                "    unit.c_category, \n" +
                "    realestate.c_actual_number\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "left JOIN \n" +
                "    t_vehicle_unit_rank_realestate AS realestate\n" +
                "    ON unit.unitid = realestate.c_unit_id \n" +
                "    AND realestate.isdeleted = 0\n" +
                "left JOIN\n" +
                "\t\tt_real_estate_located as located\n" +
                "\t\ton located.real_estate_locatedid= unit.c_main_located and located.isdeleted=0\n" +
                "\t\tand located.c_audit_status=2\n" +
                "\t\t\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0 \n" +
                "    AND unit.c_parent_id = '%s'\n" +
                "ORDER BY \n" +
                "    unit.unitid\n" +
                "LIMIT %d OFFSET %d;", departmentId,pageSize,offset);
    }
    // 查询下级单位 所属单位情况 总记录数
    public static String unitSituationTotalSql(String departmentId){
        return String.format("SELECT \n" +
                "    COUNT(*) AS total\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0 \n" +
                "    AND unit.c_parent_id = '%s';",departmentId);

    }
    //查询指定单位的基本信息
    public static String designatedUnitBasicInformationSql(String unitId){
        return String.format("WITH room_stats AS (\n" +
                "    SELECT \n" +
                        "        room.c_use_unit_id,\n" +
                        "        COALESCE(COUNT(room.real_estate_roomid), 0) AS number_of_rooms,\n" +
                        "        COALESCE(SUM(room.c_building_area), 0) AS sum_building_area,\n" +
                        "        COALESCE(SUM(room.c_used_area), 0) AS sum_used_area,\n" +
                        "        room_type.c_type_name,\n" +
                        "        room_type.c_type_classify\n" +
                        "    FROM \n" +
                        "        t_real_estate_room_type AS room_type\n" +
                        "    INNER JOIN \n" +
                        "        t_real_estate_room AS room\n" +
                        "        ON room.c_room_type = room_type.real_estate_room_typeid\n" +
                        "        AND room.isdeleted = 0\n" +
                        "    WHERE \n" +
                        "        room_type.c_parent_id IS NULL \n" +
                        "        AND room_type.isdeleted = 0\n" +
                        "    GROUP BY \n" +
                        "        room.c_use_unit_id,\n" +
                        "        room_type.c_type_name, \n" +
                        "        room_type.c_type_classify\n" +
                        ")\n" +
                        "\n" +
                        "SELECT \n" +
                        "    unit1.unitid AS unitid,\n" +
                        "    unit1.c_unit_name AS using_unit,\n" +
                        "\t\tunit1.c_main_located,\n" +
                        "    located.c_address,\n" +
                        "    STRING_AGG(DISTINCT unit2.c_unit_name, ', ') AS owner_units,\n" +
                        "    COALESCE(rs.number_of_rooms, 0) AS number_of_rooms,\n" +
                        "    COALESCE(rs.sum_building_area, 0) AS sum_building_area,\n" +
                        "    COALESCE(rs.sum_used_area, 0) AS sum_used_area,\n" +
                        "    rs.c_type_name,\n" +
                        "    rs.c_type_classify\n" +
                        "FROM \n" +
                        "    t_unit AS unit1\n" +
                        "LEFT JOIN \n" +
                        "    t_real_estate_located AS located\n" +
                        "    ON located.real_estate_locatedid = unit1.c_main_located\n" +
                        "    AND located.isdeleted = 0 \n" +
                        "    AND located.c_audit_status = 2\n" +
                        "LEFT JOIN \n" +
                        "    t_real_warrant_management AS warrant\n" +
                        "    ON unit1.c_main_located = warrant.c_located_address\n" +
                        "    AND warrant.isdeleted = 0 \n" +
                        "    AND warrant.c_audit_status = 3\n" +
                        "LEFT JOIN \n" +
                        "    t_unit AS unit2\n" +
                        "    ON warrant.c_name_of_ownership_unit = unit2.unitid\n" +
                        "    AND unit2.isdeleted = 0\n" +
                        "LEFT JOIN \n" +
                        "    room_stats AS rs\n" +
                        "    ON rs.c_use_unit_id = unit1.unitid\n" +
                        "WHERE \n" +
                        "    unit1.unitid='%s'\n" +
                        "    and unit1.isdeleted = 0\n" +
                        "GROUP BY \n" +
                        "    unit1.c_unit_name, \n" +
                        "    unit1.unitid,\n" +
                        "\t\tunit1.c_main_located,\n" +
                        "    located.c_address,\n" +
                        "    rs.number_of_rooms,\n" +
                        "    rs.sum_building_area,\n" +
                        "    rs.sum_used_area,\n" +
                        "    rs.c_type_name,\n" +
                        "    rs.c_type_classify\n"
                      ,unitId);
    }
    //查询指定单位的房间使用状态
    public static String useInTheDesignatedRoomSql(String unitId){
        return String.format("SELECT \n" +
                "    COUNT(*) AS num,\n" +
                "    room.c_use_status AS use_status,\n" +
                "    SUM(room.c_used_area) AS sum_used_area\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "INNER JOIN \n" +
                "    t_real_estate_room AS room\n" +
                "ON \n" +
                "    unit.unitid = room.c_use_unit_id \n" +
                "    AND room.isdeleted = 0\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0\n" +
                "    AND unit.unitid = '%s'\n" +
                "GROUP BY \n" +
                "    room.c_use_status;", unitId);
    }
    //查询指定单位权属信息sql
    public static String specifyUnitOwnershipInformationSql(String departmentId, Integer pageNo, Integer pageSize) {
        int offset = (pageNo - 1) * pageSize;
        return java.lang.String.format("SELECT \n" +
                "    unit.unitid,\n" +
                "    warrant.real_warrant_managementid,\n" +
                "    unit.c_unit_name,\n" +
                "    warrant.c_warrant_type,\n" +
                "    warrant.c_certified_address,\n" +
                "    warrant.c_land_area,\n" +
                "    warrant.c_floor_area,\n" +
                "    warrant.c_warrant_number\n" +
                "FROM \n" +
                "    t_unit AS unit\n" +
                "INNER JOIN \n" +
                "    t_real_warrant_management AS warrant\n" +
                "ON \n" +
                "    unit.unitid = warrant.c_name_of_ownership_unit \n" +
                "    AND warrant.isdeleted = 0 \n" +
                "    AND warrant.c_audit_status = 3\n" +
                "WHERE \n" +
                "    unit.isdeleted = 0 \n" +
                "    AND unit.unitid = '%s' LIMIT %d OFFSET %d;", departmentId,pageSize,offset);
    }
    //查询下级单位权属信息总记录
    public static String specifyUnitOwnershipInformationTotalSql(String departmentId){
        return String.format("select count(*) as total from t_unit as  unit\n" +
                "inner JOIN t_real_warrant_management as warrant\n" +
                "on unit.unitid=warrant.c_name_of_ownership_unit and warrant.isdeleted=0 and warrant.c_audit_status=3\n" +
                "where unit.isdeleted =0 and unit.unitid='%s'", departmentId);
    }
    //查询指定单位各类用房统计
    public static String  specifyUnitAllKindsOfRoomsSql(String unitId){
        return String.format("SELECT \n" +
                "    COUNT(*) AS num,\n" +
                "    room_type.c_type_name,\n" +
                "    room_type.c_type_classify,\n" +
                "    SUM(room.c_used_area) AS sum_used_area,\n" +
                "\t\tsum(verification.c_verified_area) as sum_verified_area\n" +
                "FROM \n" +
                "    t_real_estate_room AS room\n" +
                "LEFT JOIN \n" +
                "    t_real_estate_room_type AS room_type  \n" +
                "ON \n" +
                "    room.c_room_type = room_type.real_estate_room_typeid\n" +
                "    AND room_type.isdeleted = 0 \n" +
                "    AND room_type.c_parent_id IS NULL\n" +
                "left join t_unit_verification as verification\n" +
                "on verification.c_room_type=room_type.real_estate_room_typeid and  verification.isdeleted=0\n" +
                "WHERE \n" +
                "    room.c_use_unit_id = '%s' \n" +
                "    AND room.isdeleted = 0\n" +
                "GROUP BY \n" +
                "    room_type.c_type_name, \n" +
                "    room_type.c_type_classify;",unitId);

    }
    //通过实体名字和字段查询对应的选项
    public static String queryOptionItemSql(String entityNames, String fieldNames) {
        // 校验输入是否为空
        if (entityNames == null || entityNames.isEmpty() || fieldNames == null || fieldNames.isEmpty()) {
            throw new IllegalArgumentException("实体或字段未传递");
        }

        // 将逗号分隔的字符串转换为单引号包裹的值列表
        String formattedEntityNames = formatCommaSeparatedValues(entityNames);
        String formattedFieldNames = formatCommaSeparatedValues(fieldNames);

        // 生成 SQL 查询语句
        return String.format("SELECT entityname,fieldname,label, value FROM t_option_item WHERE entityname IN (%s) AND fieldname IN (%s)",
                formattedEntityNames, formattedFieldNames);
    }

    private static String formatCommaSeparatedValues(String input) {
        return Arrays.stream(input.split(","))
                .map(String::trim) // 去除空格
                .map(s -> "'" + s + "'") // 添加单引号
                .collect(Collectors.joining(", "));
    }
    //查询坐落关联权证面积
    public static String queryWarrantsAssociatedAreaSql(String locatedId){
        return String.format("select \n" +
                " SUM(warrant.c_land_area) AS sum_land_area,\n" +
                "    SUM(warrant.c_floor_area) AS sum_floor_area,\n" +
                "    SUM(CASE WHEN warrant.c_warrant_type = 4 THEN warrant.c_land_area ELSE 0 END) AS sum_land_area_not_certified,\n" +
                "    SUM(CASE WHEN warrant.c_warrant_type = 4 THEN warrant.c_floor_area ELSE 0 END) AS sum_floor_area_not_certified\n" +
                " from t_real_warrant_management as warrant\n" +
                "where warrant.c_located_address='%s' and warrant.isdeleted=0 and warrant.c_audit_status=3", locatedId);
    }
    //查询坐落关联租用借用面积
    public static String queryRentalAndBorrowingRelatedAreaSql(String locatedId){
        return String.format("select sum(c_leased_land_area) as sum_leased_land_area,sum(c_rental_housing_area)\n" +
                "    as sum_rental_housing_area from t_real_estate_renting_borrowing\n" +
                "    where  c_location_address='%s' and c_state = 1 and isdeleted=0",locatedId);
    }
    //查询坐落关联出租出借面积
    public static String queryRentalAndLendingRelatedAreaSql(String locatedId){

        return String.format(" select  sum(c_rental_land_area) as sum_rental_land_area,sum(c_rental_housing_area) as " +
                "sum_rental_housing_area from t_real_estate_renting where c_location_address='%s'\n" +
                " and isdeleted=0 and c_state=3",locatedId);
    }






}