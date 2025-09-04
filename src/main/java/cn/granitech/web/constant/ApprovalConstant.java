package cn.granitech.web.constant;

/**
 * 审核流程静态类
 *
 * @author Kan XiangGui
 * @date 2023-07-05
 * @Description
 */
public class ApprovalConstant {

    private ApprovalConstant() {

    }
    //------------------------------流程类型
    /**
     * 简易
     */
    public static final int FLOW_TYPE_EASY = 1;
    /**
     * 复杂
     */
    public static final int FLOW_TYPE_COMPLEX = 2;

    //------------------------------审核文案
    /**
     * 审核结束文案
     */
    public static final String APPROVAL_STR_END = "流程已结束";
    /**
     * 系统自动审批文案
     */
    public static final String APPROVAL_STR_AUTO = "系统自动审批";
    /**
     * 系统自动处理文案
     */
    public static final String APPROVAL_STR_SKIP = "系统自动处理";
    /**
     * 审核节点无审核人文案
     */
    public static final String APPROVAL_NO_USER = "该节点无审核人，自动跳过节点";

    /**
     * 子流程审批完成
     */
    public static final String SUB_APPROVAL_COMPLETED = "子流程审批完成!";

    /**
     * 子流程审批驳回
     */
    public static final String SUB_APPROVAL_REJECTED = "子流程审批驳回!";

    /**
     * 父流程被驳回
     */
    public static final String PARTNER_APPROVAL_REJECTED = "父流程审批被驳回!";

    /**
     * 等待子流程审批完成
     */
    public static final String AWAIT_SUB_APPROVAL = "等待子流程审批完成!";

    /**
     * 流程已被中止
     */
    public static final String APPROVAL_STR_DISCONTINUE = "流程已被中止";

    /**
     * 流程已被挂起
     */
    public static final String APPROVAL_STR_SUSPENDED = "流程已被挂起";


    //------------------------------实体类名称key
    /**
     * 流程ID字段
     */
    public static final String APPROVAL_FLOW_ID_KEY = "approvalFlowId";
    /**
     * 流程关联实体ID字段
     */
    public static final String APPROVAL_ENTITY_ID_KEY = "entityId";
    /**
     * 流程实体字段
     */
    public static final String APPROVAL_ENTITY_CODE_KEY = "entityCode";
    /**
     * 流程定义json字段
     */
    public static final String APPROVAL_FLOW_DEFINITION_KEY = "flowDefinition";

    //------------------------------节点类型

    /**
     * 节点类型->发起
     */
    public static final int APPROVAL_TYPE_START = 0;
    /**
     * 节点类型->审批人
     */
    public static final int APPROVAL_TYPE_APPROVE = 1;
    /**
     * 驳回(审核历史前端渲染)
     */
    public static final int APPROVAL_TYPE_APPROVE_REJECTED = 11;
    /**
     * 撤销(审核历史前端渲染)
     */
    public static final int APPROVAL_TYPE_APPROVE_REVOKE = 12;
    /**
     * 结束(审核历史前端渲染)
     */
    public static final int APPROVAL_TYPE_APPROVE_END = 13;
    /**
     * 中止(审核历史前端渲染)
     */
    public static final int APPROVAL_TYPE_APPROVE_DISCONTINUE = 15;
    /**
     * 挂起(审核历史前端渲染)
     */
    public static final int APPROVAL_TYPE_APPROVE_SUSPENDED = 16;
    /**
     * 节点类型->抄送人
     */
    public static final int APPROVAL_TYPE_SEND = 2;
    /**
     * 节点类型->条件
     */
    public static final int APPROVAL_TYPE_CONDITION = 3;
    /**
     * 节点类型->条件路由
     */
    public static final int APPROVAL_TYPE_ROUTE = 4;
    /**
     * 节点结束
     */
    public static final int APPROVAL_TYPE_END = -1;


    //------------------------------用户审批类型

    /**
     * 审批类型->所有人
     */
    public static final int APPROVAL_USER_ALL = 1;
    /**
     * 审批类型->发起人自己
     */
    public static final int APPROVAL_USER_SELF = 2;
    /**
     * 审批类型->指定用户
     */
    public static final int APPROVAL_USER_APPOINT = 3;
    /**
     * 审批类型->指定部门负责人
     */
    public static final int APPROVAL_DEP_OWNER_SPECIFIC = 4;
    /**
     * 审批类型->发起人部门负责人
     */
    public static final int APPROVAL_DEP_OWNER_INITIATOR = 5;
    /**
     * 审批类型->数据所属部门负责人
     */
    public static final int APPROVAL_DEP_OWNER_DATA = 6;
    /**
     * 审批类型->实体字段 （只有用户、部门类型）
     */
    public static final int APPROVAL_ENTITY_FIELD = 7;


    /**
     * 审批类型-> 指定数据所属部门上级审批人
     */
    public static final int APPROVAL_USER_APPOINT_DATA = 91;


    //------------------------------审批方式
    /**
     * 会签
     */
    public static final int APPROVAL_COUNTER_SIGN = 1;
    /**
     * 或签
     */
    public static final int APPROVAL_OR_SIGN = 2;
    /**
     * 部分会签
     */
    public static final int APPROVAL_PART_SIGN = 3;


    //------------------------------审批状态

    /**
     * 未提交
     */
    public static final int APPROVAL_STATUS_PENDING = 0;
    /**
     * 审核中
     */
    public static final int APPROVAL_STATUS_UNDER_REVIEW = 1;
    /**
     * 已驳回
     */
    public static final int APPROVAL_STATUS_REJECTED = 2;
    /**
     * 已完成
     */
    public static final int APPROVAL_STATUS_COMPLETED = 3;
    /**
     * 撤销
     *
     */
    public static final int APPROVAL_STATUS_REVOCATION = 4;
    /**
     * 已中止
     */
    public static final int APPROVAL_STATUS_DISCONTINUE = 5;
    /**
     * 已挂起
     */
    public static final int APPROVAL_STATUS_SUSPENDED = 6;



    //------------------------------流程操作类型
    /**
     * 转审
     */
    public static final int APPROVAL_OPERATION_REFERRAL = 1;
    /**
     * 加签
     */
    public static final int APPROVAL_OPERATION_SIGN = 2;

    //-------------------------审批Json
    /**
     * 自动审批节点json
     */
    public static final String AUTO_APPROVAL_NODE_JSON = "[{\"type\":1,\"nodeName\":\"系统自动审批\",\"nodeRoleList\":[],\"nodeRoleType\":1,\"multiPersonApproval\":1}]";
    /**
     * 无审核节点json
     */
    public static final String NO_APPROVAL_NODE_JSON = "[{\"type\":1,\"nodeName\":\"无审核节点,审核结束\",\"nodeRoleList\":[],\"nodeRoleType\":1,\"multiPersonApproval\":1}]";




    /**
     * 审核节点无审核人标识（用于保证流程不会自动跳过）
     * flowable节点获取不到审批人会字段进入下一个节点，如果没有后续的有效节点，任务会自动完成。
     * 如果第一个节点审批人就为空，且没有后续节点，flowable就不会创建任务，导致主项目审批逻辑不自洽。
     */
    public static final String APPROVAL_USER_NOTHING = "NOTHING";



}
