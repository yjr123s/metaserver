package cn.granitech.web.pojo.approval.vo;

import com.alibaba.excel.annotation.ExcelIgnoreUnannotated;
import com.alibaba.excel.annotation.ExcelProperty;
import com.alibaba.excel.annotation.format.NumberFormat;
import com.alibaba.excel.annotation.write.style.*;
import com.alibaba.excel.enums.BooleanEnum;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

/**
 * 车辆明细数据 Excel 导出实体类（严格匹配表格格式，集成所有编码映射）
 */
@HeadFontStyle(fontName = "等线",fontHeightInPoints = 11,bold =  BooleanEnum.FALSE)
@HeadStyle(fillBackgroundColor = 22)
@ContentFontStyle(fontName = "等线",fontHeightInPoints = 11)
@ExcelIgnoreUnannotated // 忽略未标注 @ExcelProperty 的字段
public class VehicleDetailedExcelVO {

    // ====================== 1. 静态常量：编码→中文名称映射表（类加载时初始化） ======================
    // 品牌映射（原编码，保留历史配置）
    public static final Map<Integer, String> BRAND_MAP;
    // 车辆类型映射（对应表头“车辆类型”）
    public static final Map<Integer, String> VEHICLE_TYPE_MAP;
    // 动力类型（燃料类型，对应表头“动力类型”）
    public static final Map<Integer, String> POWER_TYPE_MAP;
    // 编制状态映射
    public static final Map<Integer, String> ORGANIZATION_STATUS_MAP;
    // 使用状态映射
    public static final Map<Integer, String> USAGE_STATUS_MAP;
    // 取得方式映射
    public static final Map<Integer, String> ACQUISITION_METHOD_MAP;

    static {
        // 1. 品牌映射（延续历史配置，若需调整直接修改此处）
        BRAND_MAP = new HashMap<>();
        BRAND_MAP.put(1, "丰田");
        BRAND_MAP.put(2, "大众");
        BRAND_MAP.put(3, "长城");
        BRAND_MAP.put(4, "别克");
        BRAND_MAP.put(5, "传祺牌/TRUMPCHI");
        BRAND_MAP.put(6, "大众威然SVW65314JV");
        BRAND_MAP.put(7, "广汽");
        BRAND_MAP.put(8, "迈腾");
        BRAND_MAP.put(9, "迈腾FV7147FADEBHEV");
        BRAND_MAP.put(10, "威然");
        BRAND_MAP.put(11, "金杯");
        BRAND_MAP.put(12, "江陵");
        BRAND_MAP.put(13, "帕萨特领驭");
        BRAND_MAP.put(14, "本田");
        BRAND_MAP.put(15, "大众威然SVW65312JV");
        BRAND_MAP.put(16, "柯斯达");
        BRAND_MAP.put(17, "日产");
        BRAND_MAP.put(18, "福特");
        BRAND_MAP.put(19, "沃尔沃");
        BRAND_MAP.put(20, "大众威然SVW65311JV");
        BRAND_MAP.put(21, "其他品牌");
        BRAND_MAP.put(22, "五十铃");
        BRAND_MAP.put(23, "奥迪");
        BRAND_MAP.put(24, "荣威");
        BRAND_MAP.put(25, "江铃");
        BRAND_MAP.put(26, "迈腾FV7148FADEBHEV");
        BRAND_MAP.put(27, "别克SGM6521UBA6");

        // 2. 车辆类型映射（1→小轿车，对应表头“车辆类型”）
        VEHICLE_TYPE_MAP = new HashMap<>();
        VEHICLE_TYPE_MAP.put(1, "小轿车");
        VEHICLE_TYPE_MAP.put(2, "商务车");
        VEHICLE_TYPE_MAP.put(3, "越野车");
        VEHICLE_TYPE_MAP.put(4, "中型客车");
        VEHICLE_TYPE_MAP.put(5, "大型客车");
        VEHICLE_TYPE_MAP.put(6, "皮卡车");
        VEHICLE_TYPE_MAP.put(7, "货车");
        VEHICLE_TYPE_MAP.put(8, "面包车");
        VEHICLE_TYPE_MAP.put(9, "小型客车");
        VEHICLE_TYPE_MAP.put(10, "特种车");
        VEHICLE_TYPE_MAP.put(11, "小型普通客车");
        VEHICLE_TYPE_MAP.put(12, "其他");

        // 3. 动力类型映射（原燃料类型，对应表头“动力类型”）
        POWER_TYPE_MAP = new HashMap<>();
        POWER_TYPE_MAP.put(1, "汽油");
        POWER_TYPE_MAP.put(2, "柴油");
        POWER_TYPE_MAP.put(4, "插电式");
        POWER_TYPE_MAP.put(5, "混合动力");
        POWER_TYPE_MAP.put(6, "油电混合");
        POWER_TYPE_MAP.put(7, "天然气");
        POWER_TYPE_MAP.put(8, "氢燃料");

        // 4. 编制状态映射（1→编制内，2→编制外）
        ORGANIZATION_STATUS_MAP = new HashMap<>();
        ORGANIZATION_STATUS_MAP.put(1, "编制内");
        ORGANIZATION_STATUS_MAP.put(2, "编制外");

        // 5. 使用状态映射（1→闲置，2→使用中... 共16种状态）
        USAGE_STATUS_MAP = new HashMap<>();
        USAGE_STATUS_MAP.put(1, "闲置");
        USAGE_STATUS_MAP.put(2, "使用中");
        USAGE_STATUS_MAP.put(3, "封车中");
        USAGE_STATUS_MAP.put(4, "报废");
        USAGE_STATUS_MAP.put(5, "其他");
        USAGE_STATUS_MAP.put(6, "在库");
        USAGE_STATUS_MAP.put(7, "运行中");
        USAGE_STATUS_MAP.put(8, "派出");
        USAGE_STATUS_MAP.put(9, "保养中");
        USAGE_STATUS_MAP.put(10, "封存");
        USAGE_STATUS_MAP.put(11, "拍卖");
        USAGE_STATUS_MAP.put(12, "调拨中");
        USAGE_STATUS_MAP.put(13, "退租");
        USAGE_STATUS_MAP.put(14, "维修");
        USAGE_STATUS_MAP.put(15, "锁车");
        USAGE_STATUS_MAP.put(16, "解封");

        // 6. 取得方式映射（1→购买，2→租赁...）
        ACQUISITION_METHOD_MAP = new HashMap<>();
        ACQUISITION_METHOD_MAP.put(1, "购买");
        ACQUISITION_METHOD_MAP.put(2, "租赁");
        ACQUISITION_METHOD_MAP.put(3, "调拨");
        ACQUISITION_METHOD_MAP.put(4, "划转");
        ACQUISITION_METHOD_MAP.put(5, "其他");
    }


    // ====================== 2. Excel 字段：严格按表头顺序定义（index 从 0 开始） ======================
    /** 品牌（映射后名称，如“大众”） */
    @ExcelProperty(value = "品牌", index = 0)
    @ColumnWidth(20)
    private String brand;

    /** 型号 */
    @ExcelProperty(value = "型号", index = 1)
    @ColumnWidth(20)
    private String model;

    /** 车辆类型（映射后名称，如“商务车”） */
    @ExcelProperty(value = "车辆类型", index = 2)
    @ColumnWidth(15)
    private String vehicleType;

    /** 车牌号 */
    @ExcelProperty(value = "车牌号", index = 3)
    @ColumnWidth(15)
    private String carNumber;

    /** 车架号（原 vehicleId） */
    @ExcelProperty(value = "车架号", index = 4)
    @ColumnWidth(35)
    private String frameNumber;

    /** 动力类型（映射后名称，如“汽油”） */
    @ExcelProperty(value = "动力类型", index = 5)
    @ColumnWidth(15)
    private String powerType;

    /** 排气量（L/T） */
    @ExcelProperty(value = "排气量（L/T）", index = 6)
    @ColumnWidth(12)
    @NumberFormat("#.00") // 保留2位小数
    private Double displacement;

    /** 购车价格（元） */
    @ExcelProperty(value = "购车价格（元）", index = 7)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00") // 千分位分隔
    private BigDecimal purchasePrice;

    /** 账面净值（元） */
    @ExcelProperty(value = "账面净值（元）", index = 8)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal netBookValue;

    /** 取得方式（映射后名称，如“购买”） */
    @ExcelProperty(value = "取得方式", index = 9)
    @ColumnWidth(12)
    private String acquisitionMethod;

    /** 注册日期（建议转字符串，如“2023-01-01”） */
    @ExcelProperty(value = "注册日期", index = 10)
    @ColumnWidth(15)
    private String registrationDate;

    /** 使用性质（直接存储，如“营运”“非营运”） */
    @ExcelProperty(value = "使用性质", index = 11)
    @ColumnWidth(12)
    private String usageNature;

    /** 编制状态（映射后名称，如“编制内”） */
    @ExcelProperty(value = "编制状态", index = 12)
    @ColumnWidth(12)
    private String organizationStatus;

    /** 使用状态（映射后名称，如“使用中”） */
    @ExcelProperty(value = "使用状态", index = 13)
    @ColumnWidth(12)
    private String usageStatus;

    /** 是否国产自主品牌（直接存储，如“是”“否”） */
    @ExcelProperty(value = "是否国产自主品牌", index = 14)
    @ColumnWidth(15)
    private String isDomesticBrand;

    /** 当年出车次数（次） */
    @ExcelProperty(value = "当年出车次数（次）", index = 15)
    @ColumnWidth(12)
    private Integer annualDispatchCount;

    /** 累计行驶里程（公里） */
    @ExcelProperty(value = "累计行驶里程（公里）", index = 16)
    @ColumnWidth(15)
    @NumberFormat("#.00")
    private Double cumulativeMileage;

    /** 当年行驶里程（公里） */
    @ExcelProperty(value = "当年行驶里程（公里）", index = 17)
    @ColumnWidth(15)
    @NumberFormat("#.00")
    private Double annualMileage;

    /** 当年运行费用支出-合计（元） {"当年运行费用支出金额","保险费"}*/
    @ExcelProperty(value = {"当年运行费用支出金额","合计"}, index = 18)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostTotal;

    /** 当年运行费用支出-燃油费（元） */
    @ExcelProperty(value = {"当年运行费用支出金额","燃油费"}, index = 19)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostFuel;

    /** 当年运行费用支出-充电费（元） */
    @ExcelProperty(value = {"当年运行费用支出金额","充电费"}, index = 20)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostElectricity;

    /** 当年运行费用支出-保险费（元） */
    @ExcelProperty(value = {"当年运行费用支出金额","保险费"}, index = 21)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostInsurance;

    /** 当年运行费用支出-维修保养费（元） {"当年运行费用支出金额","其他"}*/
    @ExcelProperty(value = {"当年运行费用支出金额","维修保养费"}, index = 22)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostMaintenance;

    /** 当年运行费用支出-过路过桥费（元） */
    @ExcelProperty(value = {"当年运行费用支出金额","过路过桥费"}, index = 23)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostToll;

    /** 当年运行费用支出-其他（元） */
    @ExcelProperty(value = {"当年运行费用支出金额","其他"}, index = 24)
    @ColumnWidth(15)
    @NumberFormat("#,##0.00")
    private BigDecimal annualCostOther;

    /** 备注 */
    @ExcelProperty(value = "备注", index = 25)
    @ColumnWidth(20)
    private String remarks;

    /** 问题 */
    @ExcelProperty(value = "问题", index = 26)
    @ColumnWidth(20)
    private String issues;


    // ====================== 3. 静态工具方法：编码→中文名称转换（对外调用） ======================
    /** 品牌编码转名称 */
    public static String getBrandName(Integer brandCode) {
        return BRAND_MAP.getOrDefault(brandCode, "其他品牌");
    }

    /** 车辆类型编码转名称 */
    public static String getVehicleTypeName(Integer vehicleTypeCode) {
        return VEHICLE_TYPE_MAP.getOrDefault(vehicleTypeCode, "其他");
    }

    /** 动力类型编码转名称 */
    public static String getPowerTypeName(Integer powerTypeCode) {
        return POWER_TYPE_MAP.getOrDefault(powerTypeCode, "未知动力类型");
    }

    /** 编制状态编码转名称 */
    public static String getOrganizationStatusName(Integer statusCode) {
        return ORGANIZATION_STATUS_MAP.getOrDefault(statusCode, "未知编制状态");
    }

    /** 使用状态编码转名称 */
    public static String getUsageStatusName(Integer statusCode) {
        return USAGE_STATUS_MAP.getOrDefault(statusCode, "未知使用状态");
    }

    /** 取得方式编码转名称 */
    public static String getAcquisitionMethodName(Integer methodCode) {
        return ACQUISITION_METHOD_MAP.getOrDefault(methodCode, "未知取得方式");
    }


    // ====================== 4. 基础方法（无参构造 + Getter/Setter） ======================
    public VehicleDetailedExcelVO() {}

    // 以下为所有字段的 Getter 和 Setter（按顺序生成，确保与 Excel 字段对应）
    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getModel() { return model; }
    public void setModel(String model) { this.model = model; }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) { this.vehicleType = vehicleType; }

    public String getCarNumber() { return carNumber; }
    public void setCarNumber(String carNumber) { this.carNumber = carNumber; }

    public String getFrameNumber() { return frameNumber; }
    public void setFrameNumber(String frameNumber) { this.frameNumber = frameNumber; }

    public String getPowerType() { return powerType; }
    public void setPowerType(String powerType) { this.powerType = powerType; }

    public Double getDisplacement() { return displacement; }
    public void setDisplacement(Double displacement) { this.displacement = displacement; }

    public BigDecimal getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(BigDecimal purchasePrice) { this.purchasePrice = purchasePrice; }

    public BigDecimal getNetBookValue() { return netBookValue; }
    public void setNetBookValue(BigDecimal netBookValue) { this.netBookValue = netBookValue; }

    public String getAcquisitionMethod() { return acquisitionMethod; }
    public void setAcquisitionMethod(String acquisitionMethod) { this.acquisitionMethod = acquisitionMethod; }

    public String getRegistrationDate() { return registrationDate; }
    public void setRegistrationDate(String registrationDate) { this.registrationDate = registrationDate; }

    public String getUsageNature() { return usageNature; }
    public void setUsageNature(String usageNature) { this.usageNature = usageNature; }

    public String getOrganizationStatus() { return organizationStatus; }
    public void setOrganizationStatus(String organizationStatus) { this.organizationStatus = organizationStatus; }

    public String getUsageStatus() { return usageStatus; }
    public void setUsageStatus(String usageStatus) { this.usageStatus = usageStatus; }

    public String getIsDomesticBrand() { return isDomesticBrand; }
    public void setIsDomesticBrand(String isDomesticBrand) { this.isDomesticBrand = isDomesticBrand; }

    public Integer getAnnualDispatchCount() { return annualDispatchCount; }
    public void setAnnualDispatchCount(Integer annualDispatchCount) { this.annualDispatchCount = annualDispatchCount; }

    public Double getCumulativeMileage() { return cumulativeMileage; }
    public void setCumulativeMileage(Double cumulativeMileage) { this.cumulativeMileage = cumulativeMileage; }

    public Double getAnnualMileage() { return annualMileage; }
    public void setAnnualMileage(Double annualMileage) { this.annualMileage = annualMileage; }

    public BigDecimal getAnnualCostTotal() { return annualCostTotal; }
    public void setAnnualCostTotal(BigDecimal annualCostTotal) { this.annualCostTotal = annualCostTotal; }

    public BigDecimal getAnnualCostFuel() { return annualCostFuel; }
    public void setAnnualCostFuel(BigDecimal annualCostFuel) { this.annualCostFuel = annualCostFuel; }

    public BigDecimal getAnnualCostElectricity() { return annualCostElectricity; }
    public void setAnnualCostElectricity(BigDecimal annualCostElectricity) { this.annualCostElectricity = annualCostElectricity; }

    public BigDecimal getAnnualCostInsurance() { return annualCostInsurance; }
    public void setAnnualCostInsurance(BigDecimal annualCostInsurance) { this.annualCostInsurance = annualCostInsurance; }

    public BigDecimal getAnnualCostMaintenance() { return annualCostMaintenance; }
    public void setAnnualCostMaintenance(BigDecimal annualCostMaintenance) { this.annualCostMaintenance = annualCostMaintenance; }

    public BigDecimal getAnnualCostToll() { return annualCostToll; }
    public void setAnnualCostToll(BigDecimal annualCostToll) { this.annualCostToll = annualCostToll; }

    public BigDecimal getAnnualCostOther() { return annualCostOther; }
    public void setAnnualCostOther(BigDecimal annualCostOther) { this.annualCostOther = annualCostOther; }

    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }

    public String getIssues() { return issues; }
    public void setIssues(String issues) { this.issues = issues; }
}