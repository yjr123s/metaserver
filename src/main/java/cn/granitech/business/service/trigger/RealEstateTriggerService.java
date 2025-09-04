package cn.granitech.business.service.trigger;

import cn.granitech.business.service.*;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.util.DataProcessingUtil;
import cn.granitech.util.EntityHelper;
import cn.granitech.util.SpringHelper;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.pojo.OptionModel;
import cn.granitech.web.pojo.vo.RevisionHistoryContentVO;
import cn.hutool.core.util.ObjectUtil;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;
import org.apache.commons.lang3.StringUtils;
import org.nutz.dao.entity.annotation.Id;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.ObjectUtils;

import javax.mail.internet.MailDateFormat;
import java.math.BigDecimal;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 触发器service
 */
public class RealEstateTriggerService {
    private static final Logger log = LoggerFactory.getLogger(RealEstateTriggerService.class);

    private static final CrudService crudService = SpringHelper.getBean(CrudService.class);
    private static final CustomSystemService customSystemService = SpringHelper.getBean(CustomSystemService.class);
    //更新坐落面积信息
    public static void updateLocationAreaInformation(String locatedId){
        // 初始化所有 BigDecimal 变量为 BigDecimal.ZERO
        BigDecimal sumLandArea = BigDecimal.ZERO;  // 总土地面积
        BigDecimal sumFloorArea = BigDecimal.ZERO;  // 总建筑面积
        BigDecimal sumLandAreaNotCertified = BigDecimal.ZERO;  // 总未办证土地面积
        BigDecimal sumFloorAreaNotCertified = BigDecimal.ZERO;  // 总未办证建筑面积
        BigDecimal sumLandAreaCertified = BigDecimal.ZERO;  // 计算总已办证土地面积
        BigDecimal sumFloorAreaCertified = BigDecimal.ZERO;  // 计算总已办证建筑面积
        BigDecimal sumLeasedLandArea = BigDecimal.ZERO;  // 总租借土地面积
        BigDecimal sumLeasedHousingArea = BigDecimal.ZERO;  // 总租借房屋面积


        BigDecimal ownedLandArea= BigDecimal.ZERO;//自有土地面积
        BigDecimal ownedHousingArea= BigDecimal.ZERO;//自有房屋面积
        Map<String, Object> map = crudService.queryMapBySql(queryTotalAreaSql(locatedId));
        if (map!=null){
            // 总土地面积
            sumLandArea = getBigDecimalValue(map.get("sum_land_area"));
            // 总建筑面积
            sumFloorArea = getBigDecimalValue(map.get("sum_floor_area"));
            // 总未办证土地面积
            sumLandAreaNotCertified = getBigDecimalValue(map.get("sum_land_area_not_certified"));
            // 总未办证建筑面积
            sumFloorAreaNotCertified =getBigDecimalValue(map.get("sum_floor_area_not_certified"));
            // 计算总已办证土地面积
            sumLandAreaCertified = sumLandArea.subtract(sumLandAreaNotCertified);
            // 计算总已办证建筑面积
            sumFloorAreaCertified = sumFloorArea.subtract(sumFloorAreaNotCertified);
            //自有土地面积
            ownedLandArea=sumLandArea;
            //自有房屋面积
            ownedHousingArea=sumFloorArea;
        }
        // 查询坐落关联租用借用面积
        Map<String, Object> borrowingMap = crudService.queryMapBySql(queryRentalAndBorrowingRelatedAreaSql(locatedId));
        if (borrowingMap != null){
            // 总租借土地面积
            sumLeasedLandArea =getBigDecimalValue(borrowingMap.get("sum_leased_land_area"));  // 注意这里应该是 borrowingMap 而不是 lendingMap
            sumLandArea=sumLandArea.add(sumLeasedLandArea);
            // 总租借房屋面积
            sumLeasedHousingArea = getBigDecimalValue(borrowingMap.get("sum_rental_housing_area"));
            sumFloorArea=sumFloorArea.add(sumLeasedHousingArea);
        }
        //查询对应坐落
        ID id=new ID(locatedId);
        EntityRecord entityRecord = crudService.queryById(id);
        //修改坐落的面积信息
        entityRecord.setFieldValue("tudi_area", sumLandArea);//总土地
        entityRecord.setFieldValue("jianzhu_area", sumFloorArea);//总建筑
        entityRecord.setFieldValue("tudi_area_ylz", sumLandAreaCertified);//已领证土地面积
        entityRecord.setFieldValue("tudi_area_wlz", sumLandAreaNotCertified);//未领证土地面积
        entityRecord.setFieldValue("jianzhu_area_ylz", sumFloorAreaCertified);//已领证建筑面积
        entityRecord.setFieldValue("jianzhu_area_wlz", sumFloorAreaNotCertified);//未领证建筑面积
        entityRecord.setFieldValue("jianzhu_area_djfwn",sumFloorArea );//登记范围内面积
        entityRecord.setFieldValue("tudi_area_zy", ownedLandArea);//自有土地
        entityRecord.setFieldValue("jianzhu_area_zy",ownedHousingArea );//自有房屋
        entityRecord.setFieldValue("tudi_area_zj", sumLeasedLandArea);//租借土地
        entityRecord.setFieldValue("jianzhu_area_zj",sumLeasedHousingArea );//租借房屋
        crudService.updateRecord(entityRecord);
    }
    //通过房间id更新楼栋面积信息
    public static void  updateBuildingAreaInformation(String roomId){
        //先查询到楼栋id和所对应的权证类型
        Map<String, Object> building = crudService.queryMapBySql(queryBuildingInformationSql(roomId));
        //楼栋id
        if (ObjectUtil.isNotEmpty(building) && ObjectUtil.isNotEmpty(building.get("real_estate_buildingid"))) {
            String buildingId = String.valueOf(building.get("real_estate_buildingid"));
            Object cWarrantType = building.get("c_warrant_type");
            updateBuilding(buildingId, cWarrantType);
        }

    }
    //通过租用借用主键id 更新楼栋
//--每个更新的楼栋 总的都得算
    public static void  updateBuildingAreaInformationByBuilding(String primaryKeyId){
        String filter=String.format("real_estate_renting_borrowingId = '%s'", primaryKeyId);
        EntityRecord entityRecord1 = crudService.queryOneRecord("Real_estate_renting_borrowing", filter, null, null, "location_address");
        ID locatedID = entityRecord1.getFieldValue("location_address");
        //坐落id
        String locatedId = locatedID.getId();
        updateLocationAreaInformation(locatedId);


        //查询所有租用借用所关联的楼栋id
        List<Map<String, Object>> buildingList = crudService.queryListBySql(queryRentAndBorrowBuildings(primaryKeyId));
        List<Map<String, Object>> sumAreaList = crudService.queryListBySql(queryTypeOfWarrantSql(primaryKeyId));
        for (Map<String,Object> building:buildingList){
            String buildingId=String.valueOf(building.get("c_area_decomposition"));
            //更新楼栋面积
            BigDecimal buildingSumArea=BigDecimal.ZERO;//楼栋总建筑面积
            BigDecimal selfOwnedArea=BigDecimal.ZERO;//自有面积
            BigDecimal failureToRegister=BigDecimal.ZERO;//未领证面积
            BigDecimal receivedCertificate=BigDecimal.ZERO;//已领证面积
            BigDecimal sumArea=BigDecimal.ZERO;//租借房屋面积
            //查询总建筑面积
            //查询房屋总建筑面积
            Map<String, Object> map = crudService.queryMapBySql(buildingAreaOfTheHouseSql(buildingId));
            //查询楼栋权证类型
            Map<String, Object> warrantTypeMap = crudService.queryMapBySql(queryBuildingWarrantTypeSql(buildingId));
            Integer warrantType = DataProcessingUtil.parseInteger(warrantTypeMap.get("c_warrant_type"));

            if (map!=null){
                buildingSumArea=getBigDecimalValue(map.get("sum_building_area"));
                selfOwnedArea=buildingSumArea;
                if (warrantType!=null){
                    if (warrantType==4){//未领证
                        failureToRegister=buildingSumArea;
                    }else{//已领证
                        receivedCertificate=buildingSumArea;
                    }
                }
            }
            for (Map<String,Object> area:sumAreaList){
                String areaBuildingId=String.valueOf(area.get("c_area_decomposition"));
                if (buildingId.equals(areaBuildingId)){
                    sumArea=getBigDecimalValue(area.get("sum_area"));
                    buildingSumArea=buildingSumArea.add(sumArea);
                    break;
                }

            }
            EntityRecord entityRecord = crudService.queryById(new ID(buildingId));
            entityRecord.setFieldValue("jianzhu_area_zj", sumArea);//租借房屋
            entityRecord.setFieldValue("jianzhu_area", buildingSumArea);//总建筑
            entityRecord.setFieldValue("jianzhu_area_ylz", receivedCertificate);//已领证建筑面积
            entityRecord.setFieldValue("jianzhu_area_wlz", failureToRegister);//未领证建筑面积
            entityRecord.setFieldValue("jianzhu_area_djfwn",selfOwnedArea );//登记范围内面积
            entityRecord.setFieldValue("jianzhu_area_zy",selfOwnedArea );//自有房屋
            crudService.updateRecord(entityRecord);
        }


    }
    //更新楼栋面积方法
    private static void updateBuilding(String buildingId,Object cWarrantType){
        BigDecimal buildingSumArea=BigDecimal.ZERO;//楼栋总建筑面积
        BigDecimal selfOwnedArea=BigDecimal.ZERO;//自有面积
        BigDecimal failureToRegister=BigDecimal.ZERO;//未领证面积
        BigDecimal receivedCertificate=BigDecimal.ZERO;//已领证面积
        BigDecimal rentalAndBorrowingArea=BigDecimal.ZERO;//租用借用总面积
        //权证类型
        Integer warrantType = ObjectUtils.isEmpty(cWarrantType)?null:Integer.parseInt(cWarrantType.toString());
        //查询房屋总建筑面积
        Map<String, Object> map = crudService.queryMapBySql(buildingAreaOfTheHouseSql(buildingId));
        if (map!=null){
            buildingSumArea=getBigDecimalValue(map.get("sum_building_area"));
            selfOwnedArea=buildingSumArea;
            if (warrantType!=null){
                if (warrantType==4){//未领证
                    failureToRegister=buildingSumArea;
                }else{//已领证
                    receivedCertificate=buildingSumArea;
                }
            }
        }
        //查询租用借用总面积
        Map<String, Object> rentalAndBorrowingAreaMap = crudService.queryMapBySql(queryRentalAndBorrowingAreaSql(buildingId));
        if (rentalAndBorrowingAreaMap!=null){
            rentalAndBorrowingArea = getBigDecimalValue(rentalAndBorrowingAreaMap.get("sum_area"));
            buildingSumArea=buildingSumArea.add(rentalAndBorrowingArea);
        }
        //查询当前楼栋
        ID id = new ID(buildingId);
        EntityRecord entityRecord = crudService.queryById(id);
        //修改楼栋的面积信息
        entityRecord.setFieldValue("jianzhu_area", buildingSumArea);//总建筑
        entityRecord.setFieldValue("jianzhu_area_ylz", receivedCertificate);//已领证建筑面积
        entityRecord.setFieldValue("jianzhu_area_wlz", failureToRegister);//未领证建筑面积
        entityRecord.setFieldValue("jianzhu_area_djfwn",selfOwnedArea );//登记范围内面积
        entityRecord.setFieldValue("jianzhu_area_zy",selfOwnedArea );//自有房屋
        entityRecord.setFieldValue("jianzhu_area_zj",rentalAndBorrowingArea );//租借房屋
        crudService.updateRecord(entityRecord);
    }
    //更新坐落和楼栋的出租出借方法
    public static void updateRentOrLend(String buildingId,String primaryKeyId){
        //查询坐落总的出租出借面积
        Map<String, Object> map = crudService.queryMapBySql(queryRentalAreaSql(buildingId));
        BigDecimal sumRentalLandArea=BigDecimal.ZERO;//出租土地面积
        BigDecimal sumRentalHousingArea=BigDecimal.ZERO;//出租房屋面积
        if (map!=null){
             sumRentalLandArea = getBigDecimalValue(map.get("sum_rental_land_area"));
             sumRentalHousingArea = getBigDecimalValue(map.get("sum_rental_housing_area"));
        }
        //查询 关联楼栋id
        List<Map<String, Object>> buildingIds = crudService.queryListBySql(queryAssociatedBuildingId(primaryKeyId));
        //查询 楼栋总的出租出借面积
        List<Map<String, Object>> mapList =  crudService.queryListBySql(queryBuildingRentalAndLending(primaryKeyId));
        if (!CollectionUtils.isEmpty(buildingIds)){
            for (Map<String,Object> building : buildingIds){
                String cAreaDecomposition = String.valueOf(building.get("c_area_decomposition"));
                BigDecimal totalArea=BigDecimal.ZERO;
                for (Map<String,Object> itemMap:mapList){
                    //楼栋id
                    String areaDecomposition =String.valueOf( itemMap.get("c_area_decomposition"));
                    if (areaDecomposition.equals(cAreaDecomposition)){
                        totalArea = getBigDecimalValue(itemMap.get("total_area"));
                        break;
                    }
                }
                EntityRecord entityRecord = crudService.queryById(new ID(cAreaDecomposition));
                entityRecord.setFieldValue("jianzhu_area_cz", totalArea);
                crudService.updateRecord(entityRecord);
            }

        }
        //坐落实体
        EntityRecord entityRecord = crudService.queryById(new ID(buildingId));
        entityRecord.setFieldValue("tudi_area_cz", sumRentalLandArea);//出租土地
        entityRecord.setFieldValue("jianzhu_area_cz",sumRentalHousingArea );//出租房屋
        crudService.updateRecord(entityRecord);
    }

    //查询当前坐落下所有的权属信息
    private static String queryTotalAreaSql(String locatedId){
        return String.format("select \n" +
                " SUM(warrant.c_land_area) AS sum_land_area,\n" +
                "    SUM(warrant.c_floor_area) AS sum_floor_area,\n" +
                "    SUM(CASE WHEN warrant.c_warrant_type = 4 THEN warrant.c_land_area ELSE 0 END) AS sum_land_area_not_certified,\n" +
                "    SUM(CASE WHEN warrant.c_warrant_type = 4 THEN warrant.c_floor_area ELSE 0 END) AS sum_floor_area_not_certified\n" +
                " from t_real_warrant_management as warrant\n" +
                "where warrant.c_located_address='%s' and warrant.isdeleted=0 and warrant.c_audit_status=3", locatedId);
    }
    //查询坐落关联租用借用面积
    private static String queryRentalAndBorrowingRelatedAreaSql(String locatedId){
        return String.format("select sum(c_leased_land_area) as sum_leased_land_area,sum(c_rental_housing_area)\n" +
                "    as sum_rental_housing_area from t_real_estate_renting_borrowing\n" +
                "    where  c_location_address='%s' and c_state = 1 and isdeleted=0",locatedId);
    }
    //查询指定楼栋 房屋总建筑面积
    private static String buildingAreaOfTheHouseSql(String buildingId){
        return String.format("SELECT sum(room.c_building_area) as sum_building_area\n" +
                "FROM t_real_estate_room AS room\n" +
                "WHERE \n" +
                "    room.c_building_id = '%s' \n" +
                "    AND room.isdeleted = 0",buildingId);
    }
    //查询楼栋id和它对应权证的类型
    private static String queryBuildingInformationSql(String roomId){
        return String.format("select building.real_estate_buildingid,management.c_warrant_type from  t_real_estate_room as room \n" +
                "inner join t_real_estate_building as building\n" +
                "on room.c_building_id=building.real_estate_buildingid\n" +
                "and building.isdeleted=0\n" +
                "left join t_real_warrant_management as management\n" +
                "on management.real_warrant_managementid=building.c_ownership_certificate\n" +
                "and management.isdeleted=0 and management.c_audit_status=3\n" +
                "where room.real_estate_roomid='%s' and room.isdeleted=0",roomId);
    }
    //查询租用借用总面积
    private static String queryRentalAndBorrowingAreaSql(String buildingId){
        return String.format("select sum(c_area) as sum_area from t_real_estate_rb_decomposition " +
                " where c_area_decomposition='%s' and isdeleted=0",buildingId);
    }
    //查询楼栋所属的权证类型
    private static String queryTypeOfWarrantSql(String mdrealEstateRentingBorrowingId){
        return String.format("select rb.c_area_decomposition,sum(rb.c_area) as sum_area \n" +
                "from t_real_estate_rb_decomposition  AS rb\n" +
                "inner JOIN \n" +
                "    t_real_estate_renting_borrowing AS renting\n" +
                "    ON rb.mdreal_estate_renting_borrowingid = renting.real_estate_renting_borrowingid \n" +
                "    AND renting.isdeleted = 0 \n" +
                "    AND renting.c_state = 1\n" +
                "WHERE \n" +
                "    rb.c_area_decomposition IN (\n" +
                "        SELECT c_area_decomposition \n" +
                "        FROM t_real_estate_rb_decomposition \n" +
                "        WHERE mdreal_estate_renting_borrowingid = '0002353-c3e3ebb6931c475f813d14fa410a2fad'\n" +
                "    )\n" +
                "GROUP BY \n" +
                "    rb.c_area_decomposition;",mdrealEstateRentingBorrowingId);
    }
    //查询租用借用所关联所有的楼栋
    private static String queryRentAndBorrowBuildings(String mdrealEstateRentingBorrowingId){
        return String.format("select rb.c_area_decomposition\n" +
                "from t_real_estate_rb_decomposition  AS rb\n" +
                "\n" +
                "WHERE \n" +
                "    rb.c_area_decomposition IN (\n" +
                "        SELECT c_area_decomposition \n" +
                "        FROM t_real_estate_rb_decomposition \n" +
                "        WHERE mdreal_estate_renting_borrowingid = '%s'\n" +
                "    )\n" +
                "GROUP BY \n" +
                "    rb.c_area_decomposition;\n" +
                "\t\t",mdrealEstateRentingBorrowingId);
    }
    //通过坐落id 查询总的出租出借面积
    private static String queryRentalAreaSql(String buildingId){
        return String.format("select sum(c_rental_land_area) as sum_rental_land_area,\n" +
                " sum(c_rental_housing_area) as sum_rental_housing_area from t_real_estate_renting\n" +
                " where c_location_address='%s'and isdeleted=0 and c_state=3",buildingId);
    }
    //通过出租出借的主键查询对应的楼栋出租出借总面积
    private static String queryBuildingRentalAndLending(String mdrealEstateRentingId){
        return String.format("SELECT \n" +
                "    estate.c_area_decomposition, \n" +
                "    SUM(estate.c_area) AS total_area\n" +
                "FROM \n" +
                "    t_real_estate_r_decomposition AS estate\n" +
                "INNER JOIN \n" +
                "    t_real_estate_renting AS renting\n" +
                "    ON estate.mdreal_estate_rentingid = renting.real_estate_rentingid \n" +
                "    AND renting.isdeleted = 0 \n" +
                "    AND renting.c_state = 3 \n" +
                "WHERE \n" +
                "    estate.c_area_decomposition IN (\n" +
                "        SELECT c_area_decomposition \n" +
                "        FROM t_real_estate_r_decomposition \n" +
                "        WHERE mdreal_estate_rentingid = '%s'\n" +
                "    )\n" +
                "GROUP BY \n" +
                "    estate.c_area_decomposition;\t\t",mdrealEstateRentingId);
    }
    //查询出租出借所关联所有的楼栋
    private static String queryAssociatedBuildingId(String mdrealEstateRentingId){
        return String.format("SELECT \n" +
                "    estate.c_area_decomposition\n" +
                "FROM \n" +
                "    t_real_estate_r_decomposition AS estate\n" +
                "WHERE \n" +
                "    estate.c_area_decomposition IN (\n" +
                "        SELECT c_area_decomposition \n" +
                "        FROM t_real_estate_r_decomposition \n" +
                "        WHERE mdreal_estate_rentingid = '%s'\n" +
                "    )\n" +
                "GROUP BY \n" +
                "    estate.c_area_decomposition;",mdrealEstateRentingId);
    }
    //通过楼栋id查询对应的权证类型
    private static String queryBuildingWarrantTypeSql(String buildingId){
        return String.format("select management.c_warrant_type from t_real_estate_building as building\n" +
                "inner join t_real_warrant_management as management\n" +
                "on building.c_ownership_certificate=management.real_warrant_managementid\n" +
                "and management.isdeleted=0 and management.c_audit_status=3\n" +
                "where building.real_estate_buildingid='%s' and building.isdeleted=0\n" +
                "and building.c_state=1", buildingId);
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
    /*------------------------------------------------工资党费----------------------------------------------------*/
    //修改 添加工资党费异动
    public static void wagesAndPartyDuesUpdate(Map<String,Object> updateDataCache,ID recordId){
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        CallerContext callerContext = ContextAwareHolder.loadContextAware().getBean(CallerContext.class);
        String callerID = callerContext.getCallerId();//当前登录人的用户id
        EntityRecord entityRecord = crudService.queryOneRecord("User", String.format("userId = '%s'", callerID), null, null, "userName");
        String userName =entityRecord.getFieldValue("userName");
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowString = sdf.format(date);
        if (recordId!=null){//更新操作
            String id = recordId.getId();
            //判断是否修改了人员类型
            Object personnelType = updateDataCache.get("personnel_type");
            if (personnelType!=null){
                Integer newPersonnelType=(Integer)personnelType;

                ApplicationForOccupancyService applicationForOccupancyService = ContextAwareHolder
                        .loadContextAware().getBean(ApplicationForOccupancyService.class);
                List<Map<String, Object>> optionItemList = applicationForOccupancyService.queryOptionItem("User_details", "personnel_type");
                Optional<Map<String, Object>> value = optionItemList.stream()
                        .filter(item -> item.get("value").equals(personnelType)).findFirst();
                Object typeString=null;
                if (value.isPresent()){
                    typeString=value.get().get("label");
                }
                EntityRecord entityRecord1 = crudService.queryById(recordId, "unit_id");
                //描述
                String description="操作人:"+userName+",在"+nowString+"修改该用户的人员类型为:"+typeString;
                savePersonnelChanges(crudService, newPersonnelType, description,id,entityRecord1.getFieldValue("unit_id"));
            }
        }
    }
    //删除 添加工资党费异动
    public static void wagesAndPartyDuesDelete(ID recordId){
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        //查询人员类型 label
        CallerContext callerContext = ContextAwareHolder.loadContextAware().getBean(CallerContext.class);
        String callerID = callerContext.getCallerId();//当前登录人的用户id
        EntityRecord entityRecord = crudService.queryOneRecord("User", String.format("userId = '%s'", callerID), null, null, "userName");
        String userName =entityRecord.getFieldValue("userName");
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowString = sdf.format(date);
        if (recordId!=null){
            String id = recordId.getId();
            EntityRecord entityRecord1 = crudService.queryOneRecord("User_details", String.format("user_detailsId ='%s'", id), null, null, "user_name","unit_id");
            //描述
            String description="操作人:"+userName+",在"+nowString+"删除了"+entityRecord1.getFieldValue("user_name");
            savePersonnelChanges(crudService, null, description,id,entityRecord1.getFieldValue("unit_id"));

        }
    }
    //新增 添加工资党费异动
    public static void wagesAndPartyDuesSave(ID recordId){
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        //查询人员类型 label
        CallerContext callerContext = ContextAwareHolder.loadContextAware().getBean(CallerContext.class);
        String callerID = callerContext.getCallerId();//当前登录人的用户id
        EntityRecord entityRecord = crudService.queryOneRecord("User", String.format("userId = '%s'", callerID), null, null, "userName");
        String userName =entityRecord.getFieldValue("userName");
        Date date = new Date();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        String nowString = sdf.format(date);
        if (recordId!=null){
            String id = recordId.getId();
            EntityRecord entityRecord1 = crudService.queryOneRecord("User_details", String.format("user_detailsId ='%s'", id), null, null,"personnel_type","unit_id");
            Integer personnelType = entityRecord1.getFieldValue("personnel_type");
            if (personnelType!=null){
                //描述
                String description="操作人:"+userName+",在"+nowString+"新增了该用户";
                savePersonnelChanges(crudService, personnelType, description,id,entityRecord1.getFieldValue("unit_id"));
            }
        }
    }

    public static void savePersonnelChanges(CrudService crudService, Integer personnelType, String description, String id,ID unitId){

        //修改了 添加工资党费人员异动信息
        EntityRecord personnelChanges = crudService.newRecord("Salary_personnel_changes");
        personnelChanges.setFieldValue("change_personnel_id", id);
        personnelChanges.setFieldValue("change_type", personnelType);
        personnelChanges.setFieldValue("operation_time",new Date() );
        personnelChanges.setFieldValue("change_description",description);
        personnelChanges.setFieldValue("affiliated_unit",unitId);
        crudService.saveRecord("Salary_personnel_changes", null, personnelChanges);
    }
    /*****************************************被装管理*************************************************/
    /**
     * 更新预算金额
     * @param recordId
     */
    public static void updateTotalBudgetAmount(ID recordId,Integer entityCode,Boolean isItDeleted){
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        EntityRecord entityRecord = crudService.queryById(recordId, "batch_id");
        ID batchId = entityRecord.getFieldValue("batch_id");
        Map<String, Object> map = crudService.queryMapBySql(queryTotalBudgetAmountSql(recordId.getId(),batchId.getId(),entityCode,isItDeleted));
        //查询预算批次
        EntityRecord entityRecord1 = crudService.queryById(batchId);

        BigDecimal contractAmount = queryUnpaidAndUnlinkedBudgetAmount(batchId);

        BigDecimal totalSumFromDB = new BigDecimal(map.get("total_sum").toString());
        if (contractAmount ==null){
            contractAmount = BigDecimal.ZERO;
        }
        BigDecimal totalBatchAmount = contractAmount.add(totalSumFromDB);

        entityRecord1.setFieldValue("batch_amount", totalBatchAmount);
        crudService.update(entityRecord1);
    }
    private static String queryTotalBudgetAmountSql(String recordId, String batchId, Integer entityCode, Boolean isItDeleted) {
        if (isItDeleted) { // 删除操作
            String fundsSql = "COALESCE((SELECT SUM(c_amount) FROM t_clothing_batch_funds WHERE c_batch_id = '%s' AND isdeleted = 0";
            String promotionSql = "COALESCE((SELECT SUM(c_promotion_amount) FROM t_clothing_batch_promotion_funds WHERE c_batch_id = '%s' AND isdeleted = 0";
            String testsSql = "COALESCE((SELECT SUM(c_tests_amount) FROM t_clothing_batch_tests_funds WHERE c_batch_id = '%s' AND isdeleted = 0";
            String increaseSql = "COALESCE((SELECT SUM(c_amount) FROM t_clothing_increase_funds WHERE c_batch_id = '%s' AND isdeleted = 0";
            // 根据实体类型添加排除条件
            if (entityCode != null) {
                if (entityCode == 1) {
                    fundsSql += " AND clothing_batch_fundsid != '" + recordId + "'";
                } else if (entityCode == 2) {
                    promotionSql += " AND clothing_batch_promotion_fundsid != '" + recordId + "'";
                } else if (entityCode == 3) {
                    testsSql += " AND clothing_batch_tests_fundsid != '" + recordId + "'";
                } else if (entityCode == 4) {
                    increaseSql += " AND clothing_increase_fundsid != '" + recordId + "'";
                }
            }
            fundsSql += "), 0)";
            promotionSql += "), 0)";
            testsSql += "), 0)";
            increaseSql += "), 0)";

            return String.format("SELECT " +
                            fundsSql + " + " +
                            promotionSql + " + " +
                            testsSql + " + " +
                            increaseSql + " AS total_sum;",
                    batchId, batchId, batchId, batchId);
        }
        return String.format("SELECT \n" +
                "    COALESCE((SELECT SUM(c_amount) FROM t_clothing_batch_funds WHERE c_batch_id = '%s' AND isdeleted = 0), 0) +\n" +
                "    COALESCE((SELECT SUM(c_promotion_amount) FROM t_clothing_batch_promotion_funds WHERE c_batch_id = '%s' AND isdeleted = 0), 0) +\n" +
                "    COALESCE((SELECT SUM(c_tests_amount) FROM t_clothing_batch_tests_funds WHERE c_batch_id = '%s' AND isdeleted = 0), 0) +\n" +
                "    COALESCE((SELECT SUM(c_amount) FROM t_clothing_increase_funds WHERE c_batch_id = '%s' AND isdeleted = 0), 0)\n" +
                "AS total_sum;", batchId, batchId, batchId, batchId);
    }
    //新增编辑批次执行的逻辑
    public static void updateContractsAndBatches(ID batchId) {
        EntityRecord batchRecord = crudService.queryById(batchId);
        Boolean includeUnfinishedBatches = batchRecord.getFieldValue("include_unfinished_batches");//是否包含未结束批次
        if (includeUnfinishedBatches){
            // 查询未支付 且 未关联任何预算批次的合同
            String filter = "is_paid = 0 AND (associated_budget_batches IS NULL OR associated_budget_batches = '')";

            List<EntityRecord> entityRecords = crudService.queryListRecord(
                    "Clothing_contract_info", filter, null, null, null, null);

            // 如果没有匹配记录，返回 0
            if (CollectionUtils.isEmpty(entityRecords)) return;
            // 累加合同金额
            BigDecimal totalAmount = entityRecords.stream()
                    .map(item -> (BigDecimal) item.getFieldValue("contract_amount"))
                    .filter(Objects::nonNull)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            // 更新每条记录，将其关联到当前预算批次
            for (EntityRecord entityRecord : entityRecords) {
                entityRecord.setFieldValue("associated_budget_batches", batchId);
                try {
                    crudService.update(entityRecord);
                } catch (Exception e) {
                    // 建议加日志，避免静默失败
                    log.warn("更新合同记录失败，ID: {}", entityRecord.id(), e);
                }
            }
            Map<String, Object> map = crudService.queryMapBySql(queryTotalBudgetAmountSql(null, batchId.getId(), null, false));
            BigDecimal contractAmount=map==null? BigDecimal.ZERO:new BigDecimal(map.get("total_sum").toString());
            BigDecimal totalBatchAmount = contractAmount.add(totalAmount);

            batchRecord.setFieldValue("batch_amount", totalBatchAmount);
            batchRecord.setFieldValue("uontract_not_settled", totalAmount);//合同未计算金额
        }else {
            emptyAssociatedBatches(batchId);
            Map<String, Object> map = crudService.queryMapBySql(queryTotalBudgetAmountSql(null, batchId.getId(), null, false));
            batchRecord.setFieldValue("batch_amount", map.get("total_sum"));
            batchRecord.setFieldValue("uontract_not_settled", BigDecimal.ZERO);
        }
        crudService.update(batchRecord);//更新批次

    }
    //查询合同未支付并且未关联过预算批次的金额
    public static BigDecimal queryUnpaidAndUnlinkedBudgetAmount(ID batchId){
        // 查询关联当前批次的合同
        String filter = String.format("is_paid = 0 AND  associated_budget_batches = '%s'", batchId.getId());

        List<EntityRecord> entityRecords = crudService.queryListRecord(
                "Clothing_contract_info", filter, null, null, null, null);

        // 如果没有匹配记录，返回 0
        if (CollectionUtils.isEmpty(entityRecords)) {
            return BigDecimal.ZERO;
        }

        // 累加合同金额
        BigDecimal totalAmount = entityRecords.stream()
                .map(item -> (BigDecimal) item.getFieldValue("contract_amount"))
                .filter(Objects::nonNull)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return totalAmount;
    }
    //删除批次时 把所关联的合同都清空
    public static void emptyAssociatedBatches(ID batchId){
        // 查询关联当前批次的合同
        String filter = String.format("is_paid = 0 AND  associated_budget_batches = '%s'", batchId.getId());
        List<EntityRecord> entityRecords = crudService.queryListRecord(
                "Clothing_contract_info", filter, null, null, null, null);

        // 如果没有匹配记录，返回 0
        if (CollectionUtils.isEmpty(entityRecords)) return;
        // 更新每条记录，将其关联到当前预算批次
        for (EntityRecord entityRecord : entityRecords) {
            entityRecord.setFieldValue("associated_budget_batches", null);
            try {
                crudService.update(entityRecord);
            } catch (Exception e) {
                // 建议加日志，避免静默失败
                log.warn("更新合同记录失败，ID: {}", entityRecord.id(), e);
            }
        }
    }
    /*------------------------------------------------人员异动触发器---------------------------------------------*/

    /**
     * 通过单位id获取该单位的单位负责人
     * @param unitId
     * @return
     */
    public static ID[] getPersonInChargeOfObtainingUnit(ID unitId){
        //查询单位负责人
        List<String> userId = customSystemService.queryPersonInChargeOfTheUnit(unitId);
        List<ID> userToIDList = userId.stream().filter(item -> StringUtils.isNotBlank(item))
                .map(item -> ID.valueOf(item)).collect(Collectors.toList());
        return userToIDList.toArray(new ID[0]);
    }


    /**
     * 新增人员异动 添加单位负责人
     * @param recordId
     */
    public static void addUnitLeader(ID recordId){
        EntityRecord entityRecord = crudService.queryById(recordId);
        ID transferUnit = entityRecord.getFieldValue("transfer_unit");
        //调出类型
        Integer callUpType = entityRecord.getFieldValue("call_up_type");
        if (callUpType!=null && callUpType==2){//如果是单位内调出  需要查询当前调出单位的主体单位的负责人
            EntityRecord unitRecord = crudService.queryById(transferUnit, "related_entity_units", "is_main_unit");
            Boolean isMainUnit=unitRecord.getFieldValue("is_main_unit");
            if (isMainUnit!=null && !isMainUnit){
                transferUnit=unitRecord.getFieldValue("related_entity_units");
            }
        }

        entityRecord.setFieldValue("person_in_charge",getPersonInChargeOfObtainingUnit(transferUnit));
        entityRecord.setFieldValue("audit_status", 5);//草稿状态
        entityRecord.setFieldValue("call_up_the_time", new Date());
        crudService.update(entityRecord);
    }
    /**
     * 人员调出审核通过--往调入表添加数据
     * @param recordId
     */
    public static void personnelTransferApproved(ID recordId){
        EntityRecord entityRecord = crudService.queryById(recordId);
        //判断当前调出的类型 只要不是人员减少 就往调入表添加数据
        Integer callUpType = entityRecord.getFieldValue("call_up_type");//1 人员减少 2 单位内调出 3 单位间调出
        ID userDetails = entityRecord.getFieldValue("user_details");
        if (callUpType!=null && callUpType!=1){
            EntityRecord personnelChangesRecord = crudService.newRecord("Personnel_Changes");
            personnelChangesRecord.setFieldValue("call_up_type",entityRecord.getFieldValue("call_up_type"));//调出类型
            personnelChangesRecord.setFieldValue("user_id",entityRecord.getFieldValue("user_id"));//权限用户
            personnelChangesRecord.setFieldValue("user_details",userDetails);//用户详情
            personnelChangesRecord.setFieldValue("audit_status",5);//审核状态 草稿
            personnelChangesRecord.setFieldValue("loaded_in_status",1); //调入状态  待调入
            personnelChangesRecord.setFieldValue("input_time",new Date());
            crudService.saveRecord("Personnel_Changes", "", personnelChangesRecord);

        }else {
            //如果是人员减少 修改用户详情用户的状态 和房产人员的状态
            EntityRecord userDetailRecord = crudService.queryById(userDetails);
            userDetailRecord.setFieldValue("employment_status",entityRecord.getFieldValue("reduce_types"));
            EntityRecord realEstateRoomPeopleRecord = crudService.queryOneRecord("Real_estate_room_people", String.format("user_details = '%s'", userDetails.getId()), null, null, null);
            realEstateRoomPeopleRecord.setFieldValue("employment_status", entityRecord.getFieldValue("reduce_types"));
            crudService.update(realEstateRoomPeopleRecord);
            crudService.update(userDetailRecord);
        }
    }

    /**
     * 人员调入审核通过--更新用户单位
     */
    public static void personnelTransferredApproved(ID recordId){
        EntityRecord entityRecord = crudService.queryById(recordId);
        EntityRecord userDetailsRecord = crudService.queryById(entityRecord.getFieldValue("user_details"));
        userDetailsRecord.setFieldValue("unit_id",entityRecord.getFieldValue("the_unit_of_transfer"));
        crudService.update(userDetailsRecord);
    }

    /**
     * 人员调入 调入单位该表时更新单位负责人
     * @param recordId
     */
    public static void personnelTransferUpdatePersonInCharge(ID recordId){
        EntityRecord entityRecord = crudService.queryById(recordId);
        ID transferUnit = entityRecord.getFieldValue("the_unit_of_transfer");
        //调出类型
        Integer callUpType = entityRecord.getFieldValue("call_up_type");
        if (callUpType!=null && callUpType==2){//如果是单位内调出  需要查询当前调出单位的主体单位的负责人
            EntityRecord unitRecord = crudService.queryById(transferUnit, "related_entity_units", "is_main_unit");
            Boolean isMainUnit=unitRecord.getFieldValue("is_main_unit");
            if (isMainUnit!=null && !isMainUnit){
                transferUnit=unitRecord.getFieldValue("related_entity_units");
            }
        }
        //查询单位负责人
        entityRecord.setFieldValue("person_in_charge",getPersonInChargeOfObtainingUnit(transferUnit));
        crudService.update(entityRecord);
    }

    /**
     * 主要业务逻辑处理方法
     *
     * @param recordId        数据id
     * @param updateDataCache 修改数据（更新触发时才有值）
     * @return 返回值
     */
    public static Object testScript(ID recordId, Map<String, Object> updateDataCache) {
        // 获取业务需要的bean
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        EntityRecord entityRecord = crudService.queryRecordById(recordId);

        ID modifiedBy = entityRecord.getFieldValue("modifiedBy");
        String filter = String.format("user_detail = '%s'", recordId.getId());
        int police_type = 0;

        // 查询两个不同的实体列表
        List<EntityRecord> clothingUser = crudService.queryListRecord("Clothing_user", filter, null, null, null);
        List<EntityRecord> ClothingAuxiliary = crudService.queryListRecord("Clothing_auxiliary", filter, null, null, null);

        if (!clothingUser.isEmpty()) {
            // 处理clothingUser情况
            EntityRecord clothing_user_entity = clothingUser.get(0);
            police_type = 1;
            processEntity(clothing_user_entity, updateDataCache, entityRecord, modifiedBy, police_type);
        } else if (ObjectUtil.isNotEmpty(ClothingAuxiliary)) {
            // 处理ClothingAuxiliary情况
            EntityRecord clothing_user_entity = ClothingAuxiliary.get(0);
            police_type = 2;
            processEntity(clothing_user_entity, updateDataCache, entityRecord, modifiedBy, police_type);
        }

        return null;
    }

    /**
     * 处理实体的公共逻辑
     *
     * @param entity          当前处理的实体
     * @param updateDataCache 更新的数据缓存
     * @param entityRecord    实体记录
     * @param modifiedBy      修改人
     * @param policeType      警员类型
     */
    private static void processEntity(EntityRecord entity, Map<String, Object> updateDataCache, EntityRecord entityRecord,
                               ID modifiedBy, int policeType) {
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        RevisionHistoryService revisionHistoryService = ContextAwareHolder.loadContextAware().getBean(RevisionHistoryService.class);
        String sql = "SELECT revisionhistoryid FROM t_revision_history WHERE entityId = '" + entityRecord.id().getId() + "' AND revisionType = 1 ORDER BY revisionon DESC LIMIT 1";
        List<Map<String, Object>> maps = crudService.queryListBySql(sql);

        String revisionHistoryId = maps.get(0).get("revisionhistoryid").toString();

        List<RevisionHistoryContentVO> revisionHistoryContentVOS = revisionHistoryService.detailsById(ID.valueOf(revisionHistoryId));
        for (RevisionHistoryContentVO all:revisionHistoryContentVOS){
            switch (all.getLabel()){
                case "着装分类":
                    handleClothingClassification(entity,Integer.parseInt(all.getBefore().toString()) ,Integer.parseInt(all.getAfter().toString()), modifiedBy, policeType);
                    break;
                case "所属单位":
                    all(entity.id(), all.getBefore().toString(), all.getAfter().toString(), modifiedBy, 3, policeType);
                    break;
                case "警衔级":
                    all(entity.id(), all.getBefore().toString(), all.getAfter().toString(), modifiedBy, 1, policeType);
                    break;
            }
        }

    }


    /**
     * 处理着装分类变更
     *
     * @param entity         当前处理的实体
     * @param modifiedBy     修改人
     * @param policeType     警员类型
     */
    private static void handleClothingClassification(EntityRecord entity, int oldValue,int newValue,
                                              ID modifiedBy, int policeType) {

        String oldLabel = trigger(oldValue, "clothing_classification");
        String newLabel = trigger(newValue, "clothing_classification");
        all(entity.id(), oldLabel, newLabel, modifiedBy, 2, policeType);
    }



    /**
     * 创建信息变动表数据
     *
     * @param recordId    数据id
     * @param old_value   变更前值
     * @param new_value   变更后值
     * @param modifiedBy  修改人
     * @param type        变更类型
     * @param police_type 警员类型
     */
    private static void all(ID recordId, String old_value, String new_value, ID modifiedBy, int type, Integer police_type) {
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        EntityRecord clothing_personnel_history = crudService.newRecord("Clothing_personnel_history");

        clothing_personnel_history.setFieldValue("police_type", police_type);
        if (police_type == 1) {
            clothing_personnel_history.setFieldValue("personnel_id", recordId); // 人员
        } else {
            clothing_personnel_history.setFieldValue("auxiliarypo_lice", recordId);
        }

        clothing_personnel_history.setFieldValue("old_value", old_value); // 变更前值
        clothing_personnel_history.setFieldValue("new_value", new_value); // 变更后值
        clothing_personnel_history.setFieldValue("update_by", modifiedBy.getId()); // 变更人
        clothing_personnel_history.setFieldValue("update_date", new Date()); // 变更日期
        clothing_personnel_history.setFieldValue("update_type", type); // 1-警衔变更, 2-着装分类变更, 3-单位调动,4-其他

        crudService.createRecord(clothing_personnel_history);
    }

    /**
     * 查询单选字段对应的标签
     *
     * @param type       字段值
     * @param fieldName  字段名称
     * @return           对应的标签
     */
    private static String trigger(int type, String fieldName) {
        OptionManagerService optionManagerService = ContextAwareHolder.loadContextAware().getBean(OptionManagerService.class);
        List<OptionModel> optionModelList = optionManagerService.getOptionList("User_details", fieldName);

        for (OptionModel optionModel : optionModelList) {
            if (optionModel.getValue() == type) {
                return optionModel.getLabel();
            }
        }

        return "";
    }


}
