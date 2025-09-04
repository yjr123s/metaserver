package cn.granitech.business.query.postgresql;

import cn.granitech.business.query.antlr4.MySqlParser;
import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.constant.SystemEntities;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.metadata.fieldtype.FieldTypes;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.Trees;

import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/17 9:59
 * @Description: select 语句解析
 */
public class SelectStatement extends cn.granitech.business.query.SelectStatement {

    //sql解析Tree
    private ParseTree tree;
    private List<String> ruleNames;

    //表索引
    private Integer asIndex = 1;

    //父级sql
    private SelectStatement superSelect;
    //父级主表 关键字
    private final List<String> SUPER_TABLE = Arrays.asList("_outer", "_");

    //参数字段关键字
    private final String PARAMETER_NAME = "pn_";


    //自增Id
    private final String AUTO_ID = "autoId";

    //编译后sql
    private StringBuffer sql = new StringBuffer();

    //数据源
    private MetadataManager metadata;

    //数据源
    private List<String> fieldsList = new ArrayList<>();


    //排序相关字段
    private List<String> groupByFieldList = new ArrayList<>();

    //查询主表对应实体
    private Entity mainEntity;
    private String mainTableName;


    //所有字段对应的Field对象
    private Map<String, Field> fieldMap;
    //存储join表的别名
    private Map<String, String> joinAsMap = new HashMap();
    //存储join表的sql
    private StringBuffer joinSql = new StringBuffer();
    //生成删除标识sql
    private StringBuffer isDeleteSql = new StringBuffer();

    //时间函数相关的参数
    private final List<String> unitList = Arrays.stream(new String[]{"MICROSECOND", "SECOND", "MINUTE", "HOUR", "DAY", "WEEK", "MONTH", "QUARTER", "YEAR"}).collect(Collectors.toList());


    public SelectStatement(ParseTree tree, List<String> ruleNames) {
        super(tree, ruleNames);
        this.tree = tree;
        this.ruleNames = ruleNames;
    }

    public SelectStatement(ParseTree tree, SelectStatement superSelect) {
        super(tree, superSelect);
        this.tree = tree;
        this.asIndex = superSelect.asIndex;
        this.ruleNames = superSelect.ruleNames;
        this.superSelect = superSelect;
    }


    /**
     * sql编译器
     *
     * @param metadata 数据源
     */
    public void compiler(MetadataManager metadata) {
        this.metadata = metadata;
        //获取主表相关数据
        String tableName = getTableName();
        mainEntity = metadata.getEntity(tableName);
        mainTableName = createdAsName();

        //获取sql中所有的字段,不包括子查询
        List<ParseTree> fullColumnNames = getFullColumnNames();
        List<String> fullColumnNameList = fullColumnNames.stream().map(ParseTree::getText).filter(text -> !text.equals(AUTO_ID)).collect(Collectors.toList());

        //获取所有字段对应的Field对象
        fieldMap = getFieldMap(new HashSet<>(fullColumnNameList));

        //解析join相关
        List<String> selectFullColumnNames = fullColumnNameList
//                .filter(fullColumnName -> isSelectElement(fullColumnName.getParent()))
                .stream().sorted().collect(Collectors.toList());
        putJoinMap(selectFullColumnNames);

        //解析逻辑删除相关
        putIsDeleteSql(fieldMap, joinAsMap, isDeleteSql);

        //获取参与排序的字段
        groupByFieldList = getGroupByFieldList();

        //解析sqlTree
        treeCompiler(tree);
    }

    /**
     * 获取参与分组的字段集合
     *
     * @return 参与分组的字段集合
     */
    private List<String> getGroupByFieldList() {
        ParseTree ruleContext = ((ParserRuleContext) tree)
                .getRuleContext(MySqlParser.QuerySpecificationContext.class, 0)
                .getRuleContext(MySqlParser.GroupByClauseContext.class, 0);
        if (ruleContext != null) {
            List<ParseTree> referenceNames = new ArrayList<>();
            putFullColumnNames(ruleContext, referenceNames);
            if (!referenceNames.isEmpty()) {
                return referenceNames.stream().map(ParseTree::getText).filter(text -> !text.equals(AUTO_ID)).collect(Collectors.toList());
            }
        }
        return new ArrayList<>();
    }


    private void treeCompiler(ParseTree tree) {
        String nodeText = Trees.getNodeText(tree, ruleNames);
        //子查询
        if (nodeText.equals("selectStatement") && tree != this.tree) {
            SelectStatement select = new SelectStatement(tree, this);
            select.compiler(metadata);
            sql.append(select.toString());
            return;
        }
        //字段对象
        if (nodeText.equals("fullColumnName")) {
            fullColumnNameCompiler((ParserRuleContext) tree, fieldMap, joinAsMap);
            return;
        }
        //表名对象
        if (nodeText.equals("tableSources")) {
            tableSourcesCompiler((ParserRuleContext) tree, joinSql);

            //sql不包含where关键字，直接拼接 isDeleteSql
            if (!HasWhereNode(tree.getParent())) {
                sql.append(" WHERE ").append(isDeleteSql).append(" (1=1) ");
            }
            return;
        }
        //pgsql对mysql语法的部分适配
        //分页适配 pgsql分页语法语mysql不一致
        if (nodeText.equals("limitClause")) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            List<MySqlParser.LimitClauseAtomContext> ruleContexts = prc.getRuleContexts(MySqlParser.LimitClauseAtomContext.class);
            if (ruleContexts.size() == 1) {
                sql.append(" LIMIT ").append(Trees.getNodeText(ruleContexts.get(0).getChild(0).getChild(0), ruleNames)).append(" OFFSET 0 ");
            } else if (ruleContexts.size() == 2) {
                sql.append(" LIMIT ").append(Trees.getNodeText(ruleContexts.get(1).getChild(0).getChild(0), ruleNames))
                        .append(" OFFSET ").append(Trees.getNodeText(ruleContexts.get(0).getChild(0).getChild(0), ruleNames)).append(" ");
            }
            return;
        }
        //pgsql函数适配
        if (nodeText.equals("functionCall")) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            List<MySqlParser.ScalarFunctionNameContext> scalarFunctionNames = prc.getRuleContexts(MySqlParser.ScalarFunctionNameContext.class);
            // DATE_SUB 函数转 pgsql语法
            if (!scalarFunctionNames.isEmpty() && scalarFunctionNames.get(0).getText().equals("DATE_SUB")) {
                MySqlParser.FunctionArgsContext functionArgs = prc.getRuleContext(MySqlParser.FunctionArgsContext.class, 0);
                sql.append("(");
                treeCompiler(functionArgs.children.get(0));
                sql.append(" - ");
                treeCompiler(functionArgs.children.get(2));
                sql.append(")");
                return;
            }
        }
        //INTERVAL公式处理
        if (nodeText.equals("expressionAtom") && tree.getText().startsWith("INTERVAL")) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            MySqlParser.ExpressionContext expression = prc.getRuleContext(MySqlParser.ExpressionContext.class, 0);
            MySqlParser.IntervalTypeContext intervalType = prc.getRuleContext(MySqlParser.IntervalTypeContext.class, 0);
            sql.append(" INTERVAL ").append("'").append(expression.getText()).append(" ").append(intervalType.getText()).append("'");
            return;
        }
        if(nodeText.equals("predicate")){
            ParserRuleContext prc = (ParserRuleContext) tree;
            //pgsql 非字符串类型使用like语法会报错
            if(prc.children.size() == 3 && prc.getChild(1).getText().equals("LIKE")){
                sql.append(" CAST(");
                treeCompiler(prc.getChild(0));
                sql.append(" AS TEXT) LIKE ");
                treeCompiler(prc.getChild(2));
                return;
            }
        }


        //该节点不是最底层节点，递归解析
        if (tree instanceof ParserRuleContext) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            if (prc.children != null) {
                //条件判断全部增加括号处理，防止不同的筛选逻辑之间条件交错导致查询错误
                boolean isWhereExpression = nodeText.equals("expression") && Trees.getNodeText(tree.getParent(), ruleNames).equals("fromClause");
                if(isWhereExpression){
                    sql.append(" ( ");
                }
                for (ParseTree child : prc.children) {
                    treeCompiler(child);
                }
                if(isWhereExpression){
                    sql.append(" ) ");
                }
                return;
            }
        }
        //左括号特殊处理，防止括号与函数名分离，导致sql异常
        if (!nodeText.equals("(") && !nodeText.equals("=")) {
            sql.append(" ");
        }
        sql.append(nodeText);
        //在拼接完WHERE关键词后，拼接 isDeleteSql
        if (nodeText.equalsIgnoreCase("WHERE")) {
            sql.append(isDeleteSql);
        }
    }


    /************************************** private工具方法 ***************************************************/


    /**
     * 检查是否包含where节点
     *
     * @param parent
     */
    private boolean HasWhereNode(ParseTree parent) {
        if (tree instanceof ParserRuleContext) {
            ParserRuleContext prc = (ParserRuleContext) parent;
            if (prc.children != null) {
                for (ParseTree child : prc.children) {
                    String nodeText = Trees.getNodeText(child, ruleNames);
                    if (nodeText.trim().equalsIgnoreCase("WHERE")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    /**
     * 解析joinMap 生成 IsDeleteSql
     *
     * @param fieldMap
     * @param joinAsMap
     * @param isDeleteSql
     */
    private void putIsDeleteSql(Map<String, Field> fieldMap, Map<String, String> joinAsMap, StringBuffer isDeleteSql) {
        if (SystemEntities.hasDeletedFlag(mainEntity.getName())) {
            putIsDeleteSql(isDeleteSql, mainTableName);
        }
//        for (String key : joinAsMap.keySet()) {
//            Field field = fieldMap.get(key);
//            Entity entity = field.getReferTo().iterator().next();
//            if (SystemEntities.hasDeletedFlag(entity.getName())) {
//                putIsDeleteSql(isDeleteSql, joinAsMap.get(key));
//            }
//        }
    }

    /**
     * 添加 isDelete语句
     *
     * @param isDeleteSql
     * @param tableName
     */
    private void putIsDeleteSql(StringBuffer isDeleteSql, String tableName) {
        isDeleteSql.append(" (").append(tableName).append(".isDeleted = 0 OR ").append(tableName).append(".isDeleted IS NULL)  AND ");
    }


    /**
     * sql中的字段处理
     *
     * @param tree
     * @param fieldMap
     * @param joinAsMap
     */
    private void fullColumnNameCompiler(ParserRuleContext tree, Map<String, Field> fieldMap, Map<String, String> joinAsMap) {
        String text = tree.getText();
        if (text.startsWith(PARAMETER_NAME)) {
            sql.append(" :").append(text.substring(PARAMETER_NAME.length()));
            return;
        }
        if (unitList.contains(text)) {
            sql.append(text);
            return;
        }
        if (AUTO_ID.equals(text)) {
            sql.append(" ").append(mainTableName).append(".").append(AUTO_ID);
            return;
        }

        Field field = fieldMap.get(text);

        //如果是多引用字段，格式化成其实体的id字段
        if (field.getType() == FieldTypes.REFERENCELIST) {
            field = metadata.getEntity(field.getEntityCode()).getIdField();
        }

        //字段处理
        sql.append(" ");
        if (!text.contains(".")) {
            sql.append(mainTableName).append(".").append(field.getPhysicalName());
        } else {
            int lastIndex = text.lastIndexOf('.');
            String table = text.substring(0, lastIndex);
            boolean flag = !SUPER_TABLE.contains(table);
            String tableAs = flag ? joinAsMap.get(table) : superSelect.mainTableName;
            sql.append(tableAs).append(".").append(field.getPhysicalName());
        }

        if (isSelectElement(tree.getParent())) {
            fieldsList.add(text);
            //查询中的引用字段自动增加一列引用实体的名称
            if (field.getType() == FieldTypes.REFERENCE && superSelect == null && !isFunctionCall(tree.getParent()) && !isAtomCall(tree.getParent())) {
                Entity entity = field.getReferTo().iterator().next();
                Field nameField = entity.getNameField() == null ? entity.getIdField() : entity.getNameField();
                if (groupByFieldList.isEmpty()) {
                    sql.append(",").append(joinAsMap.get(text)).append(".").append(nameField.getPhysicalName());
                } else {
                    //在有group by 语句时，如果数据库开启了group by严格模式。直接查询非分组字段会报错，需要增加聚合函数。
                    sql.append(",MAX(").append(joinAsMap.get(text)).append(".").append(nameField.getPhysicalName()).append(")");
                }
                fieldsList.add(text + "." + nameField.getName());
            }
        }


    }


    /**
     * 编译表名及关联表
     *
     * @param tree
     * @param joinSql
     */
    private void tableSourcesCompiler(ParserRuleContext tree, StringBuffer joinSql) {
        sql.append(" ").append(mainEntity.getPhysicalName()).append(" AS ").append(mainTableName);
        //TODO 暂时不支持 源sql中的JOIN,待优化
        sql.append(joinSql);
    }


    /**
     * 解析fullColumnNames,生成join数据
     *
     * @param fullColumnNames 字段集合
     */
    private void putJoinMap(List<String> fullColumnNames) {
        for (String fullColumnName : fullColumnNames) {
            putJoinMap(fullColumnName);
        }
    }

    /**
     * 解析fullColumnNames,生成join数据
     *
     * @param fullColumnName 字段
     */
    private void putJoinMap(String fullColumnName) {
        if (joinAsMap.get(fullColumnName) != null || SUPER_TABLE.contains(fullColumnName)) {
            return;
        }
        if (fullColumnName.startsWith(PARAMETER_NAME) || unitList.contains(fullColumnName)) {
            return;
        }

        //获取字段关联的表名
        int lastIndex = fullColumnName.lastIndexOf('.');
        String partnerAs;
        String fieldName;
        if (lastIndex >= 0) {
            String table = fullColumnName.substring(0, lastIndex);
            if (joinAsMap.get(table) == null) {
                putJoinMap(table);
            }

            if (!SUPER_TABLE.contains(table)) {
                partnerAs = joinAsMap.get(table);
                Entity entity = fieldMap.get(table).getReferTo().iterator().next();
                fieldName = entity.getField(fullColumnName.substring(lastIndex + 1)).getPhysicalName();
            } else {
                partnerAs = superSelect.mainTableName;
                fieldName = superSelect.mainEntity.getField(fullColumnName.substring(lastIndex + 1)).getPhysicalName();
            }
        } else {
            partnerAs = mainTableName;
            fieldName = mainEntity.getField(fullColumnName).getPhysicalName();
        }

        //如果是引用字段，增加join
        Field field = fieldMap.get(fullColumnName);
        //TODO 子查询暂不支持联表查询
        if (field.getType() == FieldTypes.REFERENCE && superSelect == null) {
            String asName = createdAsName();
            Entity entity = field.getReferTo().iterator().next();

            joinAsMap.put(fullColumnName, asName);
            joinSql.append(" LEFT JOIN ").append(entity.getPhysicalName())
                    .append(" AS ").append(asName)
                    .append(" ON ")
                    .append(asName).append(".").append(entity.getIdField().getPhysicalName())
                    .append(" = ")
                    .append(partnerAs).append(".").append(fieldName);
        }

    }

    /**
     * 获取所有字段对应的Field对象
     *
     * @param fullColumnNames
     */
    private Map<String, Field> getFieldMap(Set<String> fullColumnNames) {
        Map<String, Field> fieldMap = new HashMap<>();
        for (String fullColumnName : fullColumnNames) {
            if (fullColumnName.startsWith(PARAMETER_NAME) || unitList.contains(fullColumnName)) {
                continue;
            }
            String[] names = fullColumnName.split("\\.");
            Entity entity = mainEntity;
            Field field;
            String nameText = "";
            for (String name : names) {
                nameText += name;
                if (SUPER_TABLE.contains(name)) {
                    entity = superSelect.mainEntity;
                    nameText += ".";
                    continue;
                }
                field = entity.getField(name);
                if (field.getType() == FieldTypes.REFERENCE) {
                    entity = field.getReferTo().iterator().next();
                }
                fieldMap.put(nameText, field);
                nameText += ".";
            }
        }
        return fieldMap;
    }


    /**
     * 获取sql中所有的字段（包括查询字段，筛选字段，排序字段等。不包括子查询）
     */
    private List<ParseTree> getFullColumnNames() {
        List<ParseTree> names = new ArrayList<>();
        putFullColumnNames(tree, names);
        return names;
    }

    /**
     * 递归获取sql中所有的字段
     *
     * @param tree
     * @param referenceNames
     */
    private void putFullColumnNames(ParseTree tree, List<ParseTree> referenceNames) {
        String nodeText = Trees.getNodeText(tree, ruleNames);
        if (nodeText.equals("fullColumnName")) {
            referenceNames.add(tree);
            return;
        }
        //子查询
        if (nodeText.equals("selectStatement") && tree != this.tree) {
            return;
        }
        if (tree instanceof ParserRuleContext) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            if (prc.children != null) {
                for (ParseTree child : prc.children) {
                    putFullColumnNames(child, referenceNames);
                }
                return;
            }
        }
    }

    /**
     * 获取sql主表名称
     *
     * @return
     */
    private String getTableName() {
        MySqlParser.TableNameContext ruleContext = ((ParserRuleContext) tree)
                .getRuleContext(MySqlParser.QuerySpecificationContext.class, 0)
                .getRuleContext(MySqlParser.FromClauseContext.class, 0)
                .getRuleContext(MySqlParser.TableSourcesContext.class, 0)
                .getRuleContext(MySqlParser.TableSourceContext.class, 0)
                .getRuleContext(MySqlParser.TableSourceItemContext.class, 0)
                .getRuleContext(MySqlParser.TableNameContext.class, 0);
        return ruleContext.getText();
    }


    /**
     * 判断节点是否属于 SelectElement
     *
     * @param tree
     * @return
     */
    private boolean isSelectElement(ParseTree tree) {
        if (Trees.getNodeText(tree, ruleNames).equals("selectElement")) {
            return true;
        }
        if (tree.getParent() != null) {
            return isSelectElement(tree.getParent());
        }
        return false;
    }


    /**
     * 判断节点是否属于 函数节点
     *
     * @param tree
     * @return
     */
    private boolean isFunctionCall(ParseTree tree) {
        if (Trees.getNodeText(tree, ruleNames).equals("functionCall")) {
            return true;
        }
        if (Trees.getNodeText(tree, ruleNames).equals("selectElement")) {
            return false;
        }
        if (tree.getParent() != null) {
            return isFunctionCall(tree.getParent());
        }
        return false;
    }

    /**
     * 判断节点是否属于 Atom节点(被括号括起来)
     *
     * @param tree
     * @return
     */
    private boolean isAtomCall(ParseTree tree) {
        if (Trees.getNodeText(tree, ruleNames).equals("expressionAtom")) {
            return true;
        }
        if (Trees.getNodeText(tree, ruleNames).equals("selectElement")) {
            return false;
        }
        if (tree.getParent() != null) {
            return isAtomCall(tree.getParent());
        }
        return false;
    }

    /**
     * 获取递增表名，统一管理
     *
     * @return
     */
    private String createdAsName() {
        return "t_" + asIndex++;
    }


    @Override
    public String toString() {
//        System.out.println(sql);
        return sql.toString();
    }

    public StringBuffer toStringBuffer() {
        return sql;
    }

    public List<String> getFieldsList() {
        return fieldsList;
    }
}
