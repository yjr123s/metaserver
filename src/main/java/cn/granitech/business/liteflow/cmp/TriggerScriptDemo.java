package cn.granitech.business.liteflow.cmp;

import cn.granitech.business.liteflow.context.TriggerScriptContext;
import cn.granitech.business.service.CrudService;
import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.variantorm.persistence.PersistenceManager;
import cn.granitech.variantorm.pojo.UploadItem;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import com.yomahub.liteflow.script.ScriptExecuteWrap;
import com.yomahub.liteflow.script.body.CommonScriptBody;
import com.yomahub.liteflow.spi.holder.ContextAwareHolder;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 触发器JAVA脚本示例
 * 代码位置：cn.granitech.business.liteflow.cmp.TriggerScriptDemo
 * TriggerCompileScriptDemo: 名称可以自行定义(不修改也行)
 * implements: 脚本类必须实现CommonScriptBody接口
 */
public class TriggerScriptDemo implements CommonScriptBody {

    /**
     * 书写业务逻辑
     *
     * @param recordId        数据id
     * @param updateDataCache 修改数据（更新触发时才有值）
     * @return 返回值
     */
    private Object script(ID recordId, Map<String, Object> updateDataCache) {
        //通过ContextAwareHolder.loadContextAware()可以获取到业务需要的bean
        CrudService crudService = ContextAwareHolder.loadContextAware().getBean(CrudService.class);
        PersistenceManager pm = ContextAwareHolder.loadContextAware().getBean(PersistenceManager.class);
        //查询出来出库的详细项
        List<EntityRecord> clothingInOutDetails = crudService.queryListRecord("Clothing_in_out_details", String.format("mdClothing_in_outId = '%s'", recordId), null, null, null);

        for (EntityRecord clothingInOutDetail : clothingInOutDetails) {
            //查询库存明细 仓库-品类-号型全部匹配 号型可能是空的
            String SQL = "SELECT * FROM t_clothing_inventory WHERE isdeleted = 0 AND c_state = 1 AND c_current_year = '%s' AND c_warehouse_id = '%s' AND c_category_id = '%s'";
            //库存明细
            Map<String, Object> clothingInventory;
            if(!ObjectUtil.isNull(clothingInOutDetail.getFieldValue("size_type_id"))){
                SQL = SQL+" AND c_size_type_id = '%s'";
                clothingInventory= crudService.queryMapBySql(String.format(SQL,
                        clothingInOutDetail.getFieldValue("current_year"),
                        clothingInOutDetail.getFieldValue("warehouse_id"),
                        clothingInOutDetail.getFieldValue("category_id"),
                        clothingInOutDetail.getFieldValue("size_type_id")));
            }else{
                SQL = SQL+" AND c_size_type_id IS NULL";
                clothingInventory= crudService.queryMapBySql(String.format(SQL,
                        clothingInOutDetail.getFieldValue("current_year"),
                        clothingInOutDetail.getFieldValue("warehouse_id"),
                        clothingInOutDetail.getFieldValue("category_id")));
            }

            //原来仓库剩余数量
            int current_quantity = (int) clothingInventory.get("c_current_quantity");
            //原来仓库年底结存数量
            int end_quantity = (int) clothingInventory.get("c_end_quantity");
            //出库单数量
            int oper_number = clothingInOutDetail.getFieldValue("oper_number");
            /*System.err.println("仓库剩余current_quantity："+current_quantity);
            System.err.println("年底结存数量end_quantity："+end_quantity);
            System.err.println("出库单数量oper_number："+oper_number);*/
            if(current_quantity < oper_number){
                //如果出库数量大于库存数量 直接抛出异常
                throw new ServiceException("库存剩余不足");
            }
            current_quantity = current_quantity - oper_number;
            end_quantity = end_quantity - oper_number;
            EntityRecord entityRecord = crudService.newRecord("Clothing_inventory");
            entityRecord.setFieldValue("clothing_inventoryId",clothingInventory.get("clothing_inventoryid"));
            entityRecord.setFieldValue("current_quantity",current_quantity);
            entityRecord.setFieldValue("end_quantity",end_quantity);
            crudService.updateRecord(entityRecord);

            //上面处理扣库 下面处理如果是委托收货出库单更新委托收货状态
            System.err.println("================================== 处理委托收货状态 记录入库明细关联单位==================================");
            if(ObjectUtil.isNotNull(clothingInOutDetail.getFieldValue("collection_mandateId"))){
                //将该条委托收货状态变成已出库
                ID collection_mandateId= clothingInOutDetail.getFieldValue("collection_mandateId");
                EntityRecord clothingCollectionMandateEntityRecord = crudService.newRecord("Clothing_collection_mandate");
                clothingCollectionMandateEntityRecord.setFieldValue("clothing_collection_mandateId",collection_mandateId);
                clothingCollectionMandateEntityRecord.setFieldValue("mandate_state",5);
                crudService.update(clothingCollectionMandateEntityRecord);
                //委托收货会在更新状态后去更新发放明细的状态和更新创建末次发放
            }
            //上面单独处理委托收货 下面处理带有生产任务id的 更新发放明细更新创建末次发放 停用更新委托收货状态后更新发放明细的触发器
            if(ObjectUtil.isNotNull(clothingInOutDetail.getFieldValue("contract_productionId"))){
                ID contractProductionId = clothingInOutDetail.getFieldValue("contract_productionId");
                EntityRecord contractProductionRecord = crudService.queryById(contractProductionId);
                EntityRecord outRecord = crudService.queryById(recordId);
                /*for (EntityRecord clothingDistributionDetail : clothingDistributionDetails) {
                    clothingDistributionDetail.setFieldValue("status_info",6);
                    crudService.update(clothingDistributionDetail);
                }*/
                //批量更新发放明细
                Map<String,Object> map = new HashMap<>();
                map.put("status_info",6);
                List<UploadItem> testCertificates = outRecord.getFieldValue("test_certificate");//检验证书
                JSONArray arr = new JSONArray();
                if (CollUtil.isNotEmpty(testCertificates)) {
                    for (UploadItem testCertificate : testCertificates) {
                        arr.add(new JSONObject().set("name",testCertificate.getName()).set("url",testCertificate.getUrl()));
                    }
                }
                map.put("test_certificate",arr.toString());
                String filter = String.format("c_category_id = '%s' AND c_planned_batch_id = '%s' AND c_unit_id = '%s'",
                        contractProductionRecord.getFieldValue("category_id").toString(),
                        contractProductionRecord.getFieldValue("plan_batch_id").toString(),
                        contractProductionRecord.getFieldValue("dept_id").toString());
                pm.batchUpdate("Clothing_distribution_details",map,filter);
                //修改发放明细后修改或者新建末次发放
                List<EntityRecord> clothingDistributionDetails = crudService.queryListRecord("Clothing_distribution_details",
                        String.format("category_id = '%s' AND planned_batch_id = '%s' AND unit_id = '%s'",
                                contractProductionRecord.getFieldValue("category_id").toString(),
                                contractProductionRecord.getFieldValue("plan_batch_id").toString(),
                                contractProductionRecord.getFieldValue("dept_id").toString()),
                        null, null, null);
                Map<String, JSONObject> minjingMap = new HashMap<>();//民警发放明细
                Map<String,JSONObject> fujingMap = new HashMap<>();//辅警发放明细
                Date date = new Date();//当前时间
                //品类id
                ID categoryId = contractProductionRecord.getFieldValue("category_id");
                ID deptId = contractProductionRecord.getFieldValue("dept_id");
                ID planBatchId = contractProductionRecord.getFieldValue("plan_batch_id");
                for (EntityRecord clothingDistributionDetail : clothingDistributionDetails) {//将辅警和民警分离
                    Integer policeType = clothingDistributionDetail.getFieldValue("police_type");

                    Integer apply_num = clothingDistributionDetail.getFieldValue("apply_num") == null?0:clothingDistributionDetail.getFieldValue("apply_num");
                    Integer add_num = clothingDistributionDetail.getFieldValue("add_num") == null?0:clothingDistributionDetail.getFieldValue("add_num");
                    Integer en_num = clothingDistributionDetail.getFieldValue("en_num") == null?0:clothingDistributionDetail.getFieldValue("en_num");
                    Integer re_num = clothingDistributionDetail.getFieldValue("re_num") == null?0:clothingDistributionDetail.getFieldValue("re_num");

                    JSONObject data = new JSONObject();
                    data.set("num",apply_num+add_num+en_num+re_num);//发放数量
                    data.set("category_id",categoryId.getId());//品类
                    data.set("date",date);//末次发放时间
                    if(policeType == 1){//民警
                        ID personalId = clothingDistributionDetail.getFieldValue("personal_id");
                        minjingMap.put(personalId.getId(),data);
                    }else if(policeType == 2){//辅警
                        ID auxiliarypoLice = clothingDistributionDetail.getFieldValue("auxiliarypo_lice");
                        fujingMap.put(auxiliarypoLice.getId(),data);
                    }
                }

                //对民警和辅警分别处理
                if(!minjingMap.isEmpty()){
                    String ids = minjingMap.keySet().stream().collect(Collectors.joining("','", "'", "'"));
                    //查询末次发放表
                    String querySQL = "SELECT\n" +
                            "  cld.clothing_last_distributionid,\n" +
                            "  cld.c_num,\n" +
                            "  cld.c_end_release_year,\n" +
                            "  cld.c_personnel_id\n" +
                            "FROM\n" +
                            "  t_clothing_last_distribution cld\n" +
                            "  LEFT JOIN t_clothing_distribution_details cdd ON cdd.isdeleted = 0 AND cld.c_personnel_id = cdd.c_personal_id\n" +
                            "WHERE\n" +
                            "  cld.isdeleted = 0\n" +
                            "  AND cdd.c_category_id = '%s'\n" +
                            "  AND cdd.c_unit_id = '%s'\n" +
                            "  AND cdd.c_planned_batch_id = '%s'";
                    List<Map<String, Object>> maps = crudService.queryListBySql(String.format(querySQL, categoryId.getId(), deptId.getId(),planBatchId.getId()));
                    for (Map<String, Object> stringObjectMap : maps) {//查询出来的直接更新数量和时间就行
                        String cPersonnelId = (String)stringObjectMap.get("c_personnel_id");
                        if(minjingMap.containsKey(cPersonnelId)){
                            JSONObject data = minjingMap.get(cPersonnelId);
                            EntityRecord entityRecord1 = crudService.newRecord("Clothing_last_distribution");
                            entityRecord1.setFieldValue("clothing_last_distributionId",stringObjectMap.get("clothing_last_distributionid"));
                            entityRecord1.setFieldValue("num",data.getInt("num"));
                            entityRecord1.setFieldValue("end_release_year",data.getDate("date"));
                            crudService.update(entityRecord1);
                            //更新完毕从minjingMap清除该人
                            minjingMap.remove(cPersonnelId);
                        }
                    }
                    //更新完并且将已经更新的人清除掉后 遍历剩余的minjingMap进行insert
                    if(!minjingMap.isEmpty()){
                        minjingMap.forEach((key,value)->{
                            EntityRecord entityRecord1 = crudService.newRecord("Clothing_last_distribution");
                            entityRecord1.setFieldValue("personnel_id",key);
                            System.err.println("===================================category_id:"+value.getStr("category_id"));
                            entityRecord1.setFieldValue("category_id",value.getStr("category_id"));
                            entityRecord1.setFieldValue("end_release_year",value.getDate("date"));
                            entityRecord1.setFieldValue("num",value.getInt("num"));
                            entityRecord1.setFieldValue("police_type",1);
                            crudService.create(entityRecord1);
                        });
                    }
                }

                //对辅警进行处理 和民警差不多 只不过查询的字段不同
                if(!fujingMap.isEmpty()){
                    String ids = fujingMap.keySet().stream().collect(Collectors.joining("','", ",", ","));
                    //查询末次发放表
                    String querySQL = "SELECT\n" +
                            "  cld.clothing_last_distributionid,\n" +
                            "  cld.c_num,\n" +
                            "  cld.c_end_release_year,\n" +
                            "  cld.c_auxiliarypo_lice\n" +
                            "FROM\n" +
                            "  t_clothing_last_distribution cld\n" +
                            "  LEFT JOIN t_clothing_distribution_details cdd ON cdd.isdeleted = 0 AND cld.c_auxiliarypo_lice = cdd.c_auxiliarypo_lice\n" +
                            "WHERE\n" +
                            "  cld.isdeleted = 0\n" +
                            "  AND cdd.c_category_id = '%s'\n" +
                            "  AND cdd.c_unit_id = '%s'\n" +
                            "  AND cdd.c_planned_batch_id = '%s'";
                    List<Map<String, Object>> maps = crudService.queryListBySql(String.format(querySQL, categoryId, deptId,planBatchId));
                    for (Map<String, Object> stringObjectMap : maps) {
                        String c_auxiliarypo_lice = (String) stringObjectMap.get("c_auxiliarypo_lice");
                        if(fujingMap.containsKey(c_auxiliarypo_lice)){
                            JSONObject data = fujingMap.get(c_auxiliarypo_lice);
                            EntityRecord entityRecord1 = crudService.newRecord("Clothing_last_distribution");
                            entityRecord1.setFieldValue("clothing_last_distributionId",stringObjectMap.get("clothing_last_distributionid"));
                            entityRecord1.setFieldValue("num",data.getInt("num"));
                            entityRecord1.setFieldValue("end_release_year",data.getDate("date"));
                            crudService.update(entityRecord1);
                            //更新后 清除fujingMap
                            fujingMap.remove(c_auxiliarypo_lice);
                        }
                    }
                    if(!fujingMap.isEmpty()){
                        fujingMap.forEach((key,value)->{
                            EntityRecord entityRecord1 = crudService.newRecord("Clothing_last_distribution");
                            entityRecord1.setFieldValue("auxiliarypo_lice",key);
                            entityRecord1.setFieldValue("category_id",value.getStr("category_id"));
                            entityRecord1.setFieldValue("end_release_year",value.getDate("date"));
                            entityRecord1.setFieldValue("num",value.getInt("num"));
                            entityRecord1.setFieldValue("police_type",2);
                            crudService.create(entityRecord1);
                        });
                    }
                }


            }
        }

        return null;
    }


    /**
     * 脚本入口函数
     * 无需修改该方法
     */
    public Void body(ScriptExecuteWrap wrap) {
        //脚本上下文
        TriggerScriptContext contextBean = wrap.getCmp().getContextBean(TriggerScriptContext.class);
        contextBean.setResult(this.script(contextBean.getRecordId(), contextBean.getUpdateData()));
        return null;
    }
}