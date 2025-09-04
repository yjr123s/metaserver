package cn.granitech.util;

import cn.granitech.business.query.SqlInjectionHelper;
import cn.granitech.business.service.LayoutService;
import cn.granitech.exception.ServiceException;
import cn.granitech.variantorm.pojo.Entity;
import cn.granitech.variantorm.pojo.Field;
import cn.granitech.variantorm.pojo.QuerySchema;
import cn.granitech.web.enumration.*;
import cn.granitech.web.pojo.filter.Filter;
import cn.granitech.web.pojo.filter.FilterItem;
import cn.granitech.web.pojo.filter.SortFilter;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.StrUtil;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.lang3.math.NumberUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * @Author lg
 * @Date 2023/7/3 13:28
 * @Description: 高级筛选工具类
 */
public class FilterHelper {


    public final static String OR = "OR";
    public final static String AND = "AND";
    private final static String CLEAR_REGEX = "[AND|OR|0-9|\\s]";

    private final static String SORT_ASC = "ASC";
    private final static String TRUE = "true";

    private final static String OPERATION_TYPE_SQL = "Sql";
    private final static String OPERATION_TYPE_MEL = "MEL";

    /**
     * 组装排序字段
     *
     * @param sortFilters
     * @return
     */
    public static String toSortFilter(List<SortFilter> sortFilters) {
        if (ObjectUtils.isEmpty(sortFilters)) {
            return "";
        }
        return sortFilters.stream()
                .map(sortFilter -> String.format(" %s %s ", sortFilter.getFieldName(),
                        sortFilter.getType() != null ? sortFilter.getType() : SORT_ASC))
                .collect(Collectors.joining(", "));
    }


    /**
     * Filter 对象转filter查询字符串
     *
     * @param filter
     * @return
     */
    public static String toFilter(Entity entity, Filter filter, Filter advFilter, Filter builtInFilter, Filter defaultFilter,List<Filter> otherFilters, String quickFilter, String modelName, String filterEasySql) {
        //检查sql注入风险
        SqlInjectionHelper.checkSearchTextHasSqlInjection(quickFilter);
        filterEasySql = decodeSearchSqlAndCheck(filterEasySql);

        String filterSql = toFilter(filter);

        String advFilterSql = toFilter(advFilter);

        String builtInFilterSql = toFilter(builtInFilter);

        String defaultFilterSql = toFilter(defaultFilter);

        String quickFilterSql = getQuickFilterSql(entity.getName(), quickFilter,modelName);

        String otherFilterSql = null;
        if(otherFilters != null && !otherFilters.isEmpty()){
            otherFilterSql = joinFilters(AND, otherFilters.stream().map(FilterHelper::toFilter).toArray(String[]::new));
        }
        return joinFilters(AND, defaultFilterSql, builtInFilterSql, advFilterSql, filterSql, quickFilterSql, filterEasySql,otherFilterSql);
    }


    /**
     * 获取快速查询sql
     *
     * @param entityName
     * @param quickFilter
     * @return
     */
    private static String getQuickFilterSql(String entityName, String quickFilter, String modelName) {
        if (StringUtils.isBlank(quickFilter)) {
            return null;
        }

        //清除空格，防止sql注入
        quickFilter.replace(" ","");

        LayoutService layoutService = SpringHelper.getBean(LayoutService.class);
        List<Map<String, Object>> quickFilterFields = layoutService.getQuickFilterFields(entityName,modelName);
        if (CollUtil.isEmpty(quickFilterFields)) {
            return null;
        }
        StringBuffer quickFilterSql = new StringBuffer(" (");
        for (Map<String, Object> field : quickFilterFields) {
            String referTo = (String) field.get("referTo");
            if (referTo != null) {
                Entity entity = EntityHelper.getEntity(referTo);
                if (entity == null) {
                    continue;
                }
                Field nameField = entity.getNameField();
                if (nameField == null) {
                    continue;
                }
                quickFilterSql.append(field.get("name")).append(".").append(nameField.getName());
            } else {
                quickFilterSql.append(field.get("name"));
            }
            quickFilterSql.append(" LIKE '%").append(quickFilter).append("%'").append(" OR ");
        }
        return quickFilterSql.append("false ) ").toString();
    }


    /**
     * 筛选合并
     * @param existingFilter 筛选过滤
     * @param readRightFilter 数据读取权限
     * @param shareRightFilter 共享权限
     * @return
     */
    public static String joinQueryFilters(String existingFilter, String readRightFilter, String shareRightFilter) {
        //当前用户有查询所有数据权限时，无需拼接共享查询语句
        if(readRightFilter == null || readRightFilter.isEmpty()  || readRightFilter.equals("true")){
            return existingFilter;
        }
        String rightFilter = joinFilters(FilterHelper.OR, readRightFilter, shareRightFilter);
        return joinFilters(FilterHelper.AND, rightFilter, existingFilter);
    }

    /**
     * 合并多个filter并指定连接条件（AND或OR）
     *
     * @param condition 连接条件，可以是 "AND" 或 "OR"
     * @param filters   要合并的筛选条件数组
     * @return 合并后的筛选条件字符串
     */
    public static String joinFilters(String condition, String... filters) {
        List<String> filterList = Arrays.stream(filters).filter(StringUtils::isNotBlank).collect(Collectors.toList());

        if (filterList.isEmpty()) {
            return "";
        }

        // 添加兜底操作，确保生成有效的括号
        if (!AND.equals(condition) && !OR.equals(condition)) {
            condition = AND; // 默认使用AND作为连接条件
        }

        String joinedFilters = String.join(") " + condition + " (", filterList);
        return "(" + joinedFilters + ")";
    }

    /**
     * Filter 对象转filter查询字符串
     *
     * @param filter
     * @return
     */
    public static String toFilter(Filter filter) {
        return toFilter(filter,OPERATION_TYPE_SQL);
    }

    /**
     * Filter 对象转filter查询字符串
     *
     * @param filter
     * @return
     */
    public static String toMEL(Filter filter) {
        String toFilter = toFilter(filter);
        if (StrUtil.isBlank(toFilter)) {
            return null;
        }
        return String.format("${multiInstanceHandler.checkSequenceFilter(execution,\"(%s)\")}", toFilter);
    }

    /**
     * Filter 对象转filter查询字符串
     *
     * @param filter
     * @param operationType 目前支持 sql 和 mel
     * @return
     */
    public static String toFilter(Filter filter, String operationType) {
        if (ObjectUtils.isEmpty(filter) || ObjectUtils.isEmpty(filter.getItems())) {
            return "";
        }
        String equation = validEquation(filter.getEquation());

        AssertHelper.isNotBlank(equation, "高级表达式格式不正确！");

        StringBuffer filterStr = new StringBuffer(" ");

        //满足全部 或 满足任一
        if (equation.equals(OR) || equation.equals(AND)) {
            ArrayList<String> filterItems = new ArrayList<>();
            filter.getItems().forEach(item -> {
                //TODO 手动添加的过滤sql不进行注入检查，后续需要增加白名单相关逻辑
                if(!OperationEnum.SQL.name().equals(item.getOp())){
                    SqlInjectionHelper.checkSearchTextHasSqlInjection(item.getValue(),item.getValue2());
                }else{
                    item.setValue(decodeSearchSqlAndCheck(item.getValue()));
                }
                filterItems.add(getSqlByFilterItem(item));
            });
            filterStr.append(String.join(String.format(" %s ", equation), filterItems));
            return filterStr.toString();
        }

        //解析高级表达式,校验表达式中索引是否超出筛选项范围
        String[] split = equation.split(" ");
        for (String str : split) {
            if (NumberUtil.isInteger(str)) {
                Integer num = Integer.valueOf(str);
                if (num <= 0 || num > filter.getItems().size()) {
                    throw new ServiceException("高级表达式异常，无效的索引：%s", String.valueOf(num));
                }
            }
        }
        //将高级表达式转化为查询sql
        String equationSql = replaceNumbers(equation,filter.getItems(),operationType);
        filterStr.append(equationSql);
        return filterStr.toString();
    }


    /**
     * 替换高级表达式中的数字
     * @param equationSql
     * @param items
     * @param operationType
     * @return
     */
    public static String replaceNumbers(String equationSql, List<FilterItem> items,String operationType) {
        Pattern pattern = Pattern.compile("\\b\\d+\\b");
        Matcher matcher = pattern.matcher(equationSql);

        StringBuffer result = new StringBuffer();
        while (matcher.find()) {
            int index = Integer.parseInt(matcher.group()) - 1;
            if (index < items.size()) {
                FilterItem filterItem = items.get(index);
                matcher.appendReplacement(result, getSqlByFilterItem(filterItem));
            } else {
                matcher.appendReplacement(result, matcher.group());
            }
        }
        matcher.appendTail(result);

        return result.toString();
    }


    /**
     * 测试高级表达式
     *
     * @param equation
     * @return null 表示无效
     */
    public static String validEquation(String equation) {
        if (StringUtils.isBlank(equation)) {
            return OR;
        }
        if (OR.equalsIgnoreCase(equation) || AND.equalsIgnoreCase(equation)) {
            return equation;
        }
        equation = equation.replace("）",")").replace("（","(");

        String clearEquation = equation.toUpperCase()
                .replace(OR, " OR ")
                .replace(AND, " AND ")
                .replaceAll("\\s+", " ")
                .trim();
        equation = clearEquation;

        if (clearEquation.startsWith(AND) || clearEquation.startsWith(OR)
                || clearEquation.endsWith(AND) || clearEquation.endsWith(OR)) {
            return null;
        }
        if (clearEquation.contains("()") || clearEquation.contains("( )")) {
            return null;
        }

        for (String token : clearEquation.split(" ")) {
            token = token.replace("(", "");
            token = token.replace(")", "");

            // 数字不能大于 10
            if (NumberUtils.isNumber(token)) {
                if (NumberUtils.toInt(token) > 10) {
//                    return null;
                    // 允许超过10个
                } else {
                    // 允许
                }
            } else if (token.isEmpty() || AND.equals(token) || OR.equals(token) || "(".equals(token) || ")".equals(token)) {
                // 允许
            } else {
                return null;
            }
        }

        // 去除 AND OR 0-9 及空格
        // noinspection RegExpDuplicateCharacterInClass
        clearEquation = clearEquation.replaceAll(CLEAR_REGEX, "");
        // 括弧成对出现
        for (int i = 0; i < 20; i++) {
            clearEquation = clearEquation.replace("()", "");
            if (clearEquation.isEmpty()) {
                return equation;
            }
        }
        return null;
    }

    public static String getSqlByFilterItem(FilterItem filterItem){
        if(DbHelper.getDataBaseType().equals(DatabaseTypeEnum.DM) && OperationDMEnum.contains(filterItem.getOp())){
            return OperationDMEnum.valueOf(filterItem.getOp()).getSearch(filterItem);
        }else if(DbHelper.getDataBaseType().equals(DatabaseTypeEnum.PG) && OperationPGEnum.contains(filterItem.getOp())){
            return OperationPGEnum.valueOf(filterItem.getOp()).getSearch(filterItem);
        }else{
            return OperationEnum.valueOf(filterItem.getOp()).getSearch(filterItem);
        }
    }


    public static String decodeSearchSqlAndCheck(String searchSql){
        searchSql = SearchSql(searchSql);
        SqlInjectionHelper.checkSearchSqlHasSqlInjection(searchSql);
        return searchSql;
    }

    /**
     * 查询sql解密
     * @param searchSql
     * @return
     */
    public static String SearchSql(String searchSql){
        if(searchSql == null){
            return null;
        }
        if(Base64.isBase64(searchSql.getBytes())){
            return new String(Base64.decode(searchSql));
        }
        return searchSql;
    }


    /**
     * 判断文本内的是否有非法空格
     * 已废弃,转而使用 SqlInjectionHelper.checkSearchText 检查sql注入
     * @param str
     * @return
     */
    @Deprecated
    public static boolean areBracketsMatched(String str) {
        if(str == null || str.isEmpty()){
            return true;
        }
        Stack<Character> stack = new Stack<>();
        for (int i = 0; i < str.length(); i++) {
            char current = str.charAt(i);
            if (current == '(') {
                stack.push(current);
            } else if (current == ')') {
                if (stack.isEmpty()) {
                    return false; // 右括号多于左括号
                }
                stack.pop();
            }
        }
        return stack.isEmpty(); // 如果栈为空，说明括号匹配
    }


}
