package cn.granitech.aop;

import cn.granitech.aop.annotation.DataPermission;
import cn.granitech.business.service.CustomSystemService;
import cn.granitech.business.service.DepartmentService;
import cn.granitech.business.service.RightManager;
import cn.granitech.business.service.UserService;
import cn.granitech.business.service.entity.CustomSqlConfiguration;
import cn.granitech.interceptor.CallerContext;
import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import cn.granitech.web.constant.EntityQueryAuthorityConstant;
import cn.granitech.web.pojo.User;
import net.sf.jsqlparser.JSQLParserException;
import net.sf.jsqlparser.expression.Expression;
import net.sf.jsqlparser.expression.LongValue;
import net.sf.jsqlparser.expression.Parenthesis;
import net.sf.jsqlparser.expression.StringValue;
import net.sf.jsqlparser.expression.operators.conditional.AndExpression;
import net.sf.jsqlparser.expression.operators.conditional.OrExpression;
import net.sf.jsqlparser.expression.operators.relational.EqualsTo;
import net.sf.jsqlparser.expression.operators.relational.ExpressionList;
import net.sf.jsqlparser.expression.operators.relational.InExpression;
import net.sf.jsqlparser.parser.CCJSqlParserUtil;
import net.sf.jsqlparser.schema.Column;
import net.sf.jsqlparser.statement.Statement;
import net.sf.jsqlparser.statement.select.PlainSelect;
import net.sf.jsqlparser.statement.select.Select;
import net.sf.jsqlparser.statement.select.SelectBody;
import org.apache.commons.lang3.StringUtils;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.checkerframework.checker.units.qual.A;
import org.checkerframework.checker.units.qual.C;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.util.CollectionUtils;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

@Aspect
@Component
public class DataPermissionAspect {
    @Autowired
    private CallerContext callerContext;
    @Autowired
    private CustomSystemService customSystemService;
    @Autowired
    private UserService userService;
    @Autowired
    private DepartmentService departmentService;



    @Around("@annotation(permission)")
    public Object enforceDataPermission(ProceedingJoinPoint joinPoint, DataPermission permission) throws Throwable {
        Object[] args = joinPoint.getArgs();
        String sql = (String) args[0];
        int index = permission.fieldParamIndex();
        CustomSqlConfiguration customSqlConfiguration = null;

        if (index >= 0 && index < args.length) {
            customSqlConfiguration = (CustomSqlConfiguration) args[index];
        }

        if (customSqlConfiguration == null) {
            return joinPoint.proceed();
        }

        EntityRecord entityQueryAuthority = customSystemService.queryUserEntityQueryAuthority(
                customSqlConfiguration.getEntityName(), callerContext.getCallerID());

        if (entityQueryAuthority == null) {
            return joinPoint.proceed();
        }

        // 获取权限范围类型
        Integer scopeType = entityQueryAuthority.getFieldValue("scope_type");
        Boolean isUnit = Objects.equals(customSqlConfiguration.getDimension(), CustomSqlConfiguration.UNIT_DIMENSION);
        List<String> obtainAuthorityDataId;

        // 根据权限范围获取数据ID列表
        if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ALL)) {
            return joinPoint.proceed();
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.SELF)) {
            obtainAuthorityDataId = Arrays.asList(callerContext.getCallerId());
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ORG)) {
            obtainAuthorityDataId = isUnit ?
                    customSystemService.departmentsIsUnit(Arrays.asList(callerContext.getDepartmentId())) :
                    Arrays.asList(callerContext.getDepartmentId());
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ORG_AND_SUB)) {
            obtainAuthorityDataId = departmentService.getChildrenDepartment(callerContext.getDepartmentId());
            if (isUnit) {
                obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
            }
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.ANCESTOR_ORG_AND_SELF)) {
            ID parentDepartmentId = userService.getParentDepartmentId(callerContext.getDepartmentID());
            String parentId = parentDepartmentId == null ? callerContext.getDepartmentId() : parentDepartmentId.getId();
            obtainAuthorityDataId = departmentService.getChildrenDepartment(parentId);
            if (isUnit) {
                obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
            }
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.THE_MAIN_ENTITY_AND_BELOW)) {
            ID mainUnitDepartmentId = customSystemService.queryTheSubjectUnit(false, callerContext.getDepartmentID());
            if (mainUnitDepartmentId == null) return joinPoint.proceed();
            obtainAuthorityDataId = departmentService.getChildrenDepartment(mainUnitDepartmentId.getId());
            if (isUnit) {
                obtainAuthorityDataId = customSystemService.departmentsIsUnit(obtainAuthorityDataId);
            }
        } else if (Objects.equals(scopeType, EntityQueryAuthorityConstant.THE_MAIN_UNITS_AND_DEPARTMENTS)) {
            obtainAuthorityDataId = customSystemService.queryTheMainUnitsAndDepartmentsByDepartment(
                    isUnit, callerContext.getDepartmentID());
        } else {
            return joinPoint.proceed();
        }

        // 添加权限SQL条件
        try {
            String newSql = safelyAddConditionToSql(
                    sql,
                    customSqlConfiguration.getPermissionFieldName(),
                    obtainAuthorityDataId
            );
            args[0] = newSql;
        } catch (JSQLParserException e) {
            throw new RuntimeException("权限异常");
        }
        return joinPoint.proceed(args);
    }

    // 添加权限sql条件
    private String safelyAddConditionToSql(
            String originalSql,
            List<String> permissionFields,
            List<String> dataIds
    ) throws JSQLParserException {
        // 不需要添加条件的情况
        if (permissionFields.isEmpty() || dataIds.isEmpty()) return originalSql;
        // 解析SQL
        Statement statement = CCJSqlParserUtil.parse(originalSql);
        if (!(statement instanceof Select)) {
            throw new JSQLParserException("SQL类型错误,当前操作仅支持查询语句");
        }

        Select select = (Select) statement;
        SelectBody selectBody = select.getSelectBody();

        // 处理不同类型的SELECT语句
        if (selectBody instanceof PlainSelect) {
            PlainSelect plainSelect = (PlainSelect) selectBody;
            Expression permissionExpression = buildPermissionExpression(permissionFields, dataIds);

            // 合并到现有WHERE条件
            Expression existingWhere = plainSelect.getWhere();
            if (existingWhere == null) {
                plainSelect.setWhere(new Parenthesis(permissionExpression));
            } else {
                plainSelect.setWhere(new AndExpression(
                        new Parenthesis(existingWhere),
                        new Parenthesis(permissionExpression)
                ));
            }
        } else {
            throw new JSQLParserException("不支持复杂查询");
        }

        return select.toString();
    }

    // 构建权限过滤条件表达式
    private Expression buildPermissionExpression(List<String> fields, List<String> dataIds) {
        if (CollectionUtils.isEmpty(fields) || CollectionUtils.isEmpty(dataIds)) {
            return new EqualsTo(new LongValue(1), new LongValue(0));
        }

        // 构建OR条件列表
        List<Expression> orConditions = new ArrayList<>();

        for (String field : fields) {
            Column column = new Column(field);

            // 创建值列表
            ExpressionList expressionList = new ExpressionList();
            for (String id : dataIds) {
                expressionList.addExpressions(new StringValue(id));
            }

            // 创建IN表达式
            InExpression inExpression = new InExpression();
            inExpression.setLeftExpression(column);
            inExpression.setRightItemsList(expressionList);

            orConditions.add(inExpression);
        }

        // 组合OR条件
        Expression combined = orConditions.get(0);
        for (int i = 1; i < orConditions.size(); i++) {
            combined = new OrExpression(combined, orConditions.get(i));
        }

        return combined;
    }


}