package cn.granitech.business.service;

import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.ResponseHelper;
import cn.granitech.util.person.EarlyWarningHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.IDName;
import cn.granitech.web.constant.UnitCardSql;
import cn.granitech.web.pojo.ResponseBean;
import cn.hutool.core.collection.CollectionUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * 用房申请
 */
@Service
public class ApplicationForOccupancyService extends BaseService {
    @Resource
    private CrudService crudService;
    @Resource
    private CallerContext callerContext;
    @Resource
    private EarlyWarningHelper earlyWarningHelper;
    //用房申请实体
    private static final String REAL_APPLICATION_FOR_OCCUPANCY = "Real_application_for_occupancy";
    //房间管理实体
    private static final String REAL_ESTATE_ROOM = "Real_estate_room";

    //房间使用状态  1.自用2.专班3.公用4.预留5.封存6.机动7.借用8.租用9.闲置10.出租出借11.暂用
    //用房申请审核状态  1.草稿2.已审核3. 已提交4.已驳回5. 已取消6.已分配7.已延期8.已结束9.已到期

    //延期
    @Transactional
    public ResponseBean occupancyExtension(ID recordId, Date endDate) {
        //当前操作的数据
        EntityRecord occupancy = crudService.queryRecordById(recordId);
        //先判断房间是否空闲
        EntityRecord tenement = crudService.queryRecordById(occupancy.getFieldValue("use_the_house"));
        if (tenement == null) {
            return ResponseHelper.ok("没有查询到对应的房屋");
        }
        Integer useStatus = tenement.getFieldValue("use_status");
        if (useStatus == null || useStatus == 9) {
            //可以进行延期
            occupancy.setFieldValue("use_status", 7);
            occupancy.setFieldValue("end_time", endDate);
            crudService.updateRecord(occupancy);
            tenement.setFieldValue("use_status", 11);
            crudService.updateRecord(tenement);
            return ResponseHelper.ok();
        }
        //修改预警状态
        earlyWarningHelper.updateEarlyWarningMessage(recordId);
        return ResponseHelper.ok("房屋已被占用");
    }
    @Transactional
    //结束用房
    public boolean endOccupancy(ID recordId) {
        //当前操作的数据
        EntityRecord occupancy = crudService.queryRecordById(recordId);
        occupancy.setFieldValue("use_status", 8);
        Boolean result = crudService.updateRecord(occupancy);
        //修改预警状态
        earlyWarningHelper.updateEarlyWarningMessage(recordId);
        return result;
    }



    /*------------------------------------单位卡片----------------------------------------*/
    //通过部门id查询对应的 单位ID
    public String queryUnitId(String departmentId) {
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.queryUnitIdSql(departmentId));
        if (CollectionUtil.isEmpty(resultMap)) {
            return null;
        }
        return resultMap.get("unitid").toString();
    }

    //查询部门的信息
    public Map<String, Object> queryUnitInformation(String departmentId) {
        Map<String, Object> result = new HashMap<>();
        Map<String, Object> maps = crudService.queryMapBySql(UnitCardSql.unitInformationSql(departmentId));
        result.put("sum_building_area", maps.get("sum_building_area"));// 办公室使用面积
        result.put("gross_floor_area", maps.get("gross_floor_area")); // 总建筑面积
        result.put("sum_usable_area", maps.get("sum_usable_area")); // 总使用面积
        result.put("located_count", maps.get("located_count")); // 坐落数量
        Map<String,Object> entityRecord = crudService.queryMapBySql(UnitCardSql.queryUnitInformation(departmentId));

        // 其他字段
        result.put("unit_picture", entityRecord.get("c_unit_picture"));//单位图片
        result.put("unified_credit_code", entityRecord.get("c_unified_credit_code"));// 统一信用代码
        result.put("administrative_code", entityRecord.get("c_administrative_code"));// 行政区域编码
        result.put("urban_area", entityRecord.get("c_urban_area"));// 名称
        result.put("longitude", entityRecord.get("c_longitude"));// 经度
        result.put("latitude", entityRecord.get("c_latitude"));// 纬度
        result.put("sequence_type",entityRecord.get("c_sequence_type"));
        result.put("level", entityRecord.get("c_level"));
        result.put("unit_type", entityRecord.get("c_unit_type"));
        result.put("parent_id", entityRecord.get("parent_id"));
        result.put("parent_unit_name", entityRecord.get("parent_unit_name"));
        result.put("unit_id", entityRecord.get("departmentId"));
        result.put("unit_name", entityRecord.get("unit_name"));

        return result;
    }

    //查询单位使用台账
    public Map<String, Object> querySubordinateUnitLedger(String departmentId, Integer pageSize, Integer pageNo) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = new ArrayList<>();

        // 查询所有下级单位
        List<Map<String, Object>> maps = crudService.queryListBySql(UnitCardSql.subunitBasicInformation(departmentId, pageSize, pageNo));
        if (CollectionUtil.isEmpty(maps)) {
            result.put("resultData", resultListMap); // 返回空列表
            result.put("resultTotal", 0);          // 总条数为 0
            return result;
        }
        //分组
        Map<Object, List<Map<String, Object>>> groupMap = maps.stream().collect(Collectors.groupingBy(item -> item.get("unitid")));
        groupMap.entrySet().stream().forEach(entry -> {
            List<Map<String, Object>> groupMapValue = entry.getValue();
            if (!CollectionUtil.isEmpty(groupMapValue)) {
                Map<String, Object> itemListMap = new HashMap<>();
// 获取单位基本信息，并判断是否为空
                String unitId = (String) groupMapValue.get(0).get("unitid");
                itemListMap.put("unit_id", unitId); // 单位 ID
                itemListMap.put("using_unit", groupMapValue.get(0).get("using_unit")); // 单位名称
                itemListMap.put("unit_address", groupMapValue.get(0).get("c_address")); // 单位地址
                itemListMap.put("owner", groupMapValue.get(0).get("owner_units")); // 所有权人
                itemListMap.put("real_estate_locatedid", groupMapValue.get(0).get("c_main_located")); // 坐落id
                // 初始化统计变量
                BigDecimal totalUsableArea = BigDecimal.ZERO; // 总使用面积
                BigDecimal officeSpaceArea = BigDecimal.ZERO; // 办公用房使用面积
                BigDecimal businessPremisesArea = BigDecimal.ZERO; // 业务用房使用面积
                BigDecimal attachedArea = BigDecimal.ZERO; // 附属用房使用面积
                BigDecimal totalBuildingArea = BigDecimal.ZERO; // 总建筑面积

                int totalRoomCount = 0; // 总房间数
                int officeRoomCount = 0; // 办公用房房间数
                int businessRoomCount = 0; // 业务用房房间数
                int auxiliaryRoomCount = 0; // 附属用房房间数
                for (Map<String, Object>  areaMap: groupMapValue) {
                    Integer typeClassify = (Integer) areaMap.get("c_type_classify"); // 房间类型分类
                    BigDecimal sumUsedArea = Optional.ofNullable(areaMap.get("sum_used_area"))
                            .map(value -> new BigDecimal(value.toString()))
                            .orElse(BigDecimal.ZERO); // 使用面积，默认为 0
                    BigDecimal sumBuildingArea = Optional.ofNullable(areaMap.get("sum_building_area"))
                            .map(value -> new BigDecimal(value.toString()))
                            .orElse(BigDecimal.ZERO); // 建筑面积，默认为 0
                    Long countLong = (Long) areaMap.get("number_of_rooms");
                    Integer numberOfRooms = countLong != null ? countLong.intValue() : 0;
                    String typeName = (String) areaMap.get("c_type_name"); // 房间类型名称

                    // 累计总使用面积和总房间数、总建筑面积
                    totalUsableArea = totalUsableArea.add(sumUsedArea);
                    totalRoomCount += numberOfRooms;
                    totalBuildingArea = totalBuildingArea.add(sumBuildingArea);

                    if (typeClassify != null) {
                        // 根据房间类型分类累计数据
                        if (typeClassify == 1) { // 办公用房
                            if ("附属用房".equals(typeName)) {
                                attachedArea = attachedArea.add(sumUsedArea);
                                auxiliaryRoomCount += numberOfRooms;
                            } else {
                                officeSpaceArea = officeSpaceArea.add(sumUsedArea);
                                officeRoomCount += numberOfRooms;

                                // 将具体类型的办公用房数据存入 itemListMap
                                itemListMap.put("office_occupancy_area_" + typeName, sumUsedArea);
                                itemListMap.put("office_occupancy_num_" + typeName, numberOfRooms);
                            }
                        } else if (typeClassify == 2) { // 业务用房
                            businessPremisesArea = businessPremisesArea.add(sumUsedArea);
                            businessRoomCount += numberOfRooms;
                        }
                    }
                }
                itemListMap.put("total_area", totalBuildingArea); // 总建筑面积
                // 将统计结果存入 itemListMap
                itemListMap.put("total_usable_area", totalUsableArea);
                itemListMap.put("total_room_count", totalRoomCount);
                itemListMap.put("office_space_area", officeSpaceArea);
                itemListMap.put("office_room_count", officeRoomCount);
                itemListMap.put("business_premises_area", businessPremisesArea);
                itemListMap.put("business_room_count", businessRoomCount);
                itemListMap.put("attached_area", attachedArea);
                itemListMap.put("auxiliary_room_count", auxiliaryRoomCount);

                // 将当前单位的数据添加到结果列表
                resultListMap.add(itemListMap);
            }
        });
        result.put("resultData", resultListMap);
        result.put("resultTotal", groupMap.size());
        return result;
    }


    /*各房间使用状态合计*/
    public List<Map<String, Object>> queryRoomUsageStatus(String departmentId) {
        List<Map<String, Object>> resultMap = crudService.queryListBySql(UnitCardSql.roomUsageStatusSql(departmentId));
        return resultMap;
    }

    /*下级单位权属信息*/
    public Map<String, Object> queryOwnershipInformation(String departmentId, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.ownershipInformationSql(departmentId, pageNo, pageSize));
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.ownershipInformationTotalSql(departmentId));
        result.put("resultListMap", resultListMap);
        result.put("total", resultMap.get("total"));
        return result;
    }

    /*下级单位出租出借信息*/
    public Map<String, Object> queryRentalAndLendingInformation(String departmentId, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.rentalAndLendingInformationSql(departmentId, pageNo, pageSize));
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.rentalAndLendingInformationTotalSql(departmentId));
        result.put("resultListMap", resultListMap);
        result.put("total", resultMap.get("total"));
        return result;
    }

    /*下级租用借用信息*/
    public Map<String, Object> queryRentalAndBorrowingInformation(String departmentId, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.rentalAndBorrowingInformationSql(departmentId, pageNo, pageSize));
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.rentalAndBorrowingInformationTotalSql(departmentId));
        result.put("resultListMap", resultListMap);
        result.put("total", resultMap.get("total"));
        return result;
    }

    /*下级单位所属情况*/
    public Map<String, Object> queryAffiliationOfTheUnit(String departmentId, Integer pageNo, Integer pageSize) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.unitSituationSql(departmentId, pageNo, pageSize));
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.unitSituationTotalSql(departmentId));
        result.put("resultListMap", resultListMap);
        result.put("total", resultMap.get("total"));
        return result;
    }

    /*--------------------------------*/
//查询指定单位基本信息
    public Map<String, Object> queryDesignatedUnitBasicInformation(String unitId) {
        Map<String,Object> itemListMap=new HashMap<>();
        // 查询所有下级单位
        List<Map<String, Object>> maps = crudService.queryListBySql(UnitCardSql.designatedUnitBasicInformationSql(unitId));
        //分组
        Map<Object, List<Map<String, Object>>> groupMap = maps.stream().collect(Collectors.groupingBy(item -> item.get("unitid")));
        groupMap.entrySet().stream().forEach(entry -> {
            List<Map<String, Object>> groupMapValue = entry.getValue();
            if (!CollectionUtil.isEmpty(groupMapValue)) {
// 获取单位基本信息，并判断是否为空
                String cuurentUnitId = (String) groupMapValue.get(0).get("unitid");
                itemListMap.put("unit_id", cuurentUnitId); // 单位 ID
                itemListMap.put("using_unit", groupMapValue.get(0).get("using_unit")); // 单位名称
                itemListMap.put("unit_address", groupMapValue.get(0).get("c_address")); // 单位地址
                itemListMap.put("owner", groupMapValue.get(0).get("owner_units")); // 所有权人
                itemListMap.put("real_estate_locatedid", groupMapValue.get(0).get("c_main_located")); // 坐落id
                // 初始化统计变量
                BigDecimal totalUsableArea = BigDecimal.ZERO; // 总使用面积
                BigDecimal officeSpaceArea = BigDecimal.ZERO; // 办公用房使用面积
                BigDecimal businessPremisesArea = BigDecimal.ZERO; // 业务用房使用面积
                BigDecimal attachedArea = BigDecimal.ZERO; // 附属用房使用面积
                BigDecimal totalBuildingArea = BigDecimal.ZERO; // 总建筑面积

                int totalRoomCount = 0; // 总房间数
                int officeRoomCount = 0; // 办公用房房间数
                int businessRoomCount = 0; // 业务用房房间数
                int auxiliaryRoomCount = 0; // 附属用房房间数
                for (Map<String, Object> areaMap : groupMapValue) {
                    Integer typeClassify = (Integer) areaMap.get("c_type_classify"); // 房间类型分类
                    BigDecimal sumUsedArea = Optional.ofNullable(areaMap.get("sum_used_area"))
                            .map(value -> new BigDecimal(value.toString()))
                            .orElse(BigDecimal.ZERO); // 使用面积，默认为 0
                    BigDecimal sumBuildingArea = Optional.ofNullable(areaMap.get("sum_building_area"))
                            .map(value -> new BigDecimal(value.toString()))
                            .orElse(BigDecimal.ZERO); // 建筑面积，默认为 0
                    Long countLong = (Long) areaMap.get("number_of_rooms");
                    Integer numberOfRooms = countLong != null ? countLong.intValue() : 0;
                    String typeName = (String) areaMap.get("c_type_name"); // 房间类型名称

                    // 累计总使用面积和总房间数、总建筑面积
                    totalUsableArea = totalUsableArea.add(sumUsedArea);
                    totalRoomCount += numberOfRooms;
                    totalBuildingArea = totalBuildingArea.add(sumBuildingArea);

                    if (typeClassify != null) {
                        // 根据房间类型分类累计数据
                        if (typeClassify == 1) { // 办公用房
                            if ("附属用房".equals(typeName)) {
                                attachedArea = attachedArea.add(sumUsedArea);
                                auxiliaryRoomCount += numberOfRooms;
                            } else {
                                officeSpaceArea = officeSpaceArea.add(sumUsedArea);
                                officeRoomCount += numberOfRooms;

                                // 将具体类型的办公用房数据存入 itemListMap
                                itemListMap.put("office_occupancy_area_" + typeName, sumUsedArea);
                                itemListMap.put("office_occupancy_num_" + typeName, numberOfRooms);
                            }
                        } else if (typeClassify == 2) { // 业务用房
                            businessPremisesArea = businessPremisesArea.add(sumUsedArea);
                            businessRoomCount += numberOfRooms;
                        }
                    }
                }
                itemListMap.put("total_area", totalBuildingArea); // 总建筑面积
                // 将统计结果存入 itemListMap
                itemListMap.put("total_usable_area", totalUsableArea);
                itemListMap.put("total_room_count", totalRoomCount);
                itemListMap.put("office_space_area", officeSpaceArea);
                itemListMap.put("office_room_count", officeRoomCount);
                itemListMap.put("business_premises_area", businessPremisesArea);
                itemListMap.put("business_room_count", businessRoomCount);
                itemListMap.put("attached_area", attachedArea);
                itemListMap.put("auxiliary_room_count", auxiliaryRoomCount);
            }
        });
        return itemListMap;
    }


    //查询指定房间的使用状态
    public List<Map<String, Object>> querySpecifyUnitDesignatedRoom(String unitId) {
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.useInTheDesignatedRoomSql(unitId));
        return resultListMap;
    }

    //查询指定单位的权属信息
    public Map<String, Object> querySpecifyUnitOwnershipInformation(String unitId, Integer pageSize, Integer pageNo) {
        Map<String, Object> result = new HashMap<>();
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.specifyUnitOwnershipInformationSql(unitId, pageNo, pageSize));
        Map<String, Object> resultMap = crudService.queryMapBySql(UnitCardSql.specifyUnitOwnershipInformationTotalSql(unitId));
        result.put("resultListMap", resultListMap);
        result.put("total", resultMap.get("total"));
        return result;
    }

    // 查询指定单位各类用房统计
    public List<Map<String, Object>> querySpecifyUnitAllKindsOfRooms(String unitId) {
        List<Map<String, Object>> result = new ArrayList<>();

        // c_type_classify  1为办公用房 2.业务用房
        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.specifyUnitAllKindsOfRoomsSql(unitId));

        BigDecimal businessPremises = BigDecimal.ZERO; // 业务用房使用面积
        BigDecimal officeSpace = BigDecimal.ZERO; // 办公用房使用面积
        BigDecimal businessPremisesVerification = BigDecimal.ZERO; // 业务用房核定面积
        BigDecimal officeSpaceVerification = BigDecimal.ZERO; // 办公用房核定面积
        Integer businessPremisesNum = 0; // 业务用房房间数量
        Integer officeSpaceNum = 0; // 办公用房房间数量
        for (Map<String, Object> resultMap : resultListMap) {
            Map<String, Object> item = new HashMap<>();
            // 获取每个类型的数据
            BigDecimal totalUsedArea = Optional.ofNullable(resultMap.get("sum_used_area"))
                    .map(value -> new BigDecimal(value.toString()))
                    .orElse(BigDecimal.ZERO); // 每个类型总使用面积
            BigDecimal sumVerifiedArea = Optional.ofNullable(resultMap.get("sum_verified_area"))
                    .map(value -> new BigDecimal(value.toString()))
                    .orElse(BigDecimal.ZERO); // 每个类型总核定面积
            Integer typeClassify = (Integer) resultMap.get("c_type_classify");
            Long roomNum = (Long) resultMap.get("num");
            Integer newRoomNum = roomNum == null ? 0 : roomNum.intValue();

            // 根据分类累加数据
            if (typeClassify != null) {
                if (typeClassify == 1) { // 办公用房
                    officeSpaceVerification = officeSpaceVerification.add(sumVerifiedArea);
                    officeSpace = officeSpace.add(totalUsedArea);
                    officeSpaceNum += newRoomNum;
                } else if (typeClassify == 2) { // 业务用房
                    businessPremises = businessPremises.add(totalUsedArea);
                    businessPremisesVerification = businessPremisesVerification.add(sumVerifiedArea);
                    businessPremisesNum += newRoomNum;
                }
            }

            // 计算超标面积 超标=实有-核定
            BigDecimal excessiveArea = totalUsedArea.subtract(sumVerifiedArea);

            // 添加当前类型的数据到结果集
            item.put("excessive_area", excessiveArea); // 超标面积
            item.put("sum_used_area", totalUsedArea); // 实有面积
            item.put("sum_verified_area", sumVerifiedArea); // 核定面积
            item.put("num", newRoomNum); // 房间数量
            item.put("type_name", resultMap.get("c_type_name")); // 类型
            result.add(item);
        }

        // 将业务用房和办公用房的汇总数据添加到结果集中
        if (officeSpaceNum != 0) {
            Map<String, Object> officeSpaceItem = new HashMap<>();
            officeSpaceItem.put("type_name", "办公用房");
            officeSpaceItem.put("sum_used_area", officeSpace);
            officeSpaceItem.put("sum_verified_area", officeSpaceVerification);
            officeSpaceItem.put("excessive_area", officeSpace.subtract(officeSpaceVerification));
            officeSpaceItem.put("num", officeSpaceNum);
            result.add(officeSpaceItem);
        }
        if (businessPremisesNum != 0) {
            Map<String, Object> businessPremisesItem = new HashMap<>();
            businessPremisesItem.put("type_name", "业务用房");
            businessPremisesItem.put("sum_used_area", businessPremises);
            businessPremisesItem.put("sum_verified_area", businessPremisesVerification);
            businessPremisesItem.put("excessive_area", businessPremises.subtract(businessPremisesVerification));
            businessPremisesItem.put("num", businessPremisesNum);
            result.add(businessPremisesItem);
        }


        return result;
    }
    //通过实体名字和字段查询对应的选项
    public List<Map<String, Object>> queryOptionItem(String entityNames,String fieldNames){

        List<Map<String, Object>> resultListMap = crudService.queryListBySql(UnitCardSql.queryOptionItemSql(entityNames, fieldNames));
        return resultListMap;
    }
    // 查询指定坐落 土地信息和房屋信息
    public Map<String, Object> queryAreaInformation(String locationAddressId) {
        // 初始化所有 BigDecimal 变量为 BigDecimal.ZERO
        BigDecimal sumLandArea = BigDecimal.ZERO;  // 总土地面积
        BigDecimal sumFloorArea = BigDecimal.ZERO;  // 总建筑面积
        BigDecimal sumLandAreaNotCertified = BigDecimal.ZERO;  // 总未办证土地面积
        BigDecimal sumFloorAreaNotCertified = BigDecimal.ZERO;  // 总未办证建筑面积
        BigDecimal sumLandAreaCertified = BigDecimal.ZERO;  // 计算总已办证土地面积
        BigDecimal sumFloorAreaCertified = BigDecimal.ZERO;  // 计算总已办证建筑面积

        BigDecimal sumRentalLandArea = BigDecimal.ZERO;  // 总出租土地面积
        BigDecimal sumRentalHousingArea = BigDecimal.ZERO;  // 总出租房屋面积

        BigDecimal sumLeasedLandArea = BigDecimal.ZERO;  // 总租借土地面积
        BigDecimal sumLeasedHousingArea = BigDecimal.ZERO;  // 总租借房屋面积

        BigDecimal ownedLandArea= BigDecimal.ZERO;//自有土地面积
        BigDecimal ownedHousingArea= BigDecimal.ZERO;//自有房屋面积

        // 查询坐落关联权证面积
        Map<String, Object> associatedAreaMap = crudService.queryMapBySql(UnitCardSql.queryWarrantsAssociatedAreaSql(locationAddressId));
        if (associatedAreaMap != null){
            // 总土地面积
            sumLandArea = getBigDecimalValue(associatedAreaMap.get("sum_land_area"));
            ownedLandArea=sumLandArea;
            // 总建筑面积
            sumFloorArea = getBigDecimalValue(associatedAreaMap.get("sum_floor_area"));
            ownedHousingArea=sumFloorArea;
            // 总未办证土地面积
            sumLandAreaNotCertified = getBigDecimalValue(associatedAreaMap.get("sum_land_area_not_certified"));
            // 总未办证建筑面积
            sumFloorAreaNotCertified = getBigDecimalValue(associatedAreaMap.get("sum_floor_area_not_certified"));

            // 计算总已办证土地面积 和 已办证建筑面积
            sumLandAreaCertified = sumLandArea.subtract(sumLandAreaNotCertified);
            sumFloorAreaCertified = sumFloorArea.subtract(sumFloorAreaNotCertified);
        }



        // 查询坐落关联租用借用面积
        Map<String, Object> borrowingMap = crudService.queryMapBySql(UnitCardSql.queryRentalAndBorrowingRelatedAreaSql(locationAddressId));
        if (borrowingMap != null){
            // 总租借土地面积
            sumLeasedLandArea =getBigDecimalValue(borrowingMap.get("sum_leased_land_area"));  // 注意这里应该是 borrowingMap 而不是 lendingMap
            sumLandArea.add(sumLeasedLandArea);
            // 总租借房屋面积
            sumLeasedHousingArea = getBigDecimalValue(borrowingMap.get("sum_leased_housing_area"));
            sumFloorArea.add(sumLeasedHousingArea);
        }

        // 最终可以构造一个结果 Map 返回给调用方
        Map<String, Object> result = new HashMap<>();
        result.put("sumLandArea", sumLandArea);
        result.put("sumFloorArea", sumFloorArea);
        result.put("sumLandAreaNotCertified", sumLandAreaNotCertified);
        result.put("sumFloorAreaNotCertified", sumFloorAreaNotCertified);
        result.put("sumLandAreaCertified", sumLandAreaCertified);
        result.put("sumFloorAreaCertified", sumFloorAreaCertified);

        result.put("sumRentalLandArea", sumRentalLandArea);
        result.put("sumRentalHousingArea", sumRentalHousingArea);

        result.put("sumLeasedLandArea", sumLeasedLandArea);
        result.put("sumLeasedHousingArea", sumLeasedHousingArea);

        result.put("ownedLandArea", ownedLandArea);
        result.put("ownedHousingArea", ownedHousingArea);

        result.put("areaWithinRegistrationRange",ownedHousingArea);//登记范围内面积

        return result;
    }


    private static BigDecimal getBigDecimalValue(Object value) {
        if (value == null) {
            return BigDecimal.ZERO;
        }
        if (value instanceof BigDecimal) {
            return (BigDecimal) value;
        }
        if (value instanceof Number) {
            return BigDecimal.valueOf(((Number) value).doubleValue());
        }
        if (value instanceof String) {
            try {
                return new BigDecimal((String) value);
            } catch (NumberFormatException e) {
                return BigDecimal.ZERO;
            }
        }
        return BigDecimal.ZERO;
    }
//        // 查询坐落关联出租出借面积
//        Map<String, Object> lendingMap = crudService.queryMapBySql(UnitCardSql.queryRentalAndLendingRelatedAreaSql(locationAddressId));
//        if (lendingMap != null){
//            // 总出租土地面积
//            sumRentalLandArea =getBigDecimalValue(lendingMap.get("sum_rental_land_area"));
//            // 总出租房屋面积
//            sumRentalHousingArea = getBigDecimalValue(lendingMap.get("sum_rental_housing_area"));
//        }
}