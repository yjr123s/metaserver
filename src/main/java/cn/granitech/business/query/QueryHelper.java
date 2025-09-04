package cn.granitech.business.query;

import cn.granitech.business.query.antlr4.MySqlLexer;
import cn.granitech.business.query.antlr4.MySqlParser;
import cn.granitech.util.DbHelper;
import cn.granitech.variantorm.metadata.MetadataManager;
import cn.granitech.variantorm.persistence.queryCompiler.SqlCompiler;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;

/**
 * @Author lg
 * @Date 2023/7/14 11:16
 * @Description: easySql编译器
 */
public class QueryHelper implements SqlCompiler {

    private static final Logger log = LoggerFactory.getLogger(QueryHelper.class);

    /**
     * 数据库类型
     * 注意和DataBaseTypeEnum对应
     */
    private String databaseType;
    /**
     * 获取库名（模式名）
     * 前只有达梦数据库可用
     */
    private String databaseName;

    /**
     * sql编译器
     * 低代码项目中，绝大部分使用的都是easySql语法（美乐低代码内部使用）
     * 整体使用语法和常规sql一致，区别如下：
     * <p>
     * 1. 表名和字段名使用实体名称和实体字段名称。不要直接使用数据库表名和字段名。
     * 2. 多表联查不需要手动join，直接使用引用字段.想查询的字段名 查询数据即可
     * 例如： 用户实体有ownerDepartment字段引用部门实体。想要查询用户和用户的所属部门信息。
     *       select userName,ownerDepartment.departmentName from User;
     * 3. 筛选条件逻辑与第2条一致
     * 例如： select * from User where ownerDepartment.departmentName like "%技术部%";
     *
     * <p>
     * 特殊符号：
     * 1. _ 和 _outer 子查询中使用，会自动指向 上层查询的主表。例:  _.companyName -> 上层查询的主表.companyName
     * 2. pn_ 该前缀的字段会自动转化为SpringJdbc的参数语法。 例： pn_companyName -> :companyName
     * ↑ 不支持  '%' pn_companyName '%' 的写法，如果需要，请在最后的入参中拼接 % 符号。
     * <p>
     * 不支持：
     * 1。 sql不支持自带join,需要 查询/判断 关联表的字段可以使用 关联字段.属性 编译器会自动Join对应的表。
     * 也可以通过子查询去 查询/判断 关联表的字段
     * 2. 子查询不支持 关联字段.属性 的用法
     * <p>
     * PS:
     * 最外层的select查询的字段如果是引用字段，会自动增加一列引用实体的名称字段（如果是在函数中使用引用字段则不会自动增加一列名称字段）
     * 例如  select companyId from company  ->   select companyId,companyName from company
     * select COUNT(companyId) from company   ->    select COUNT(companyId) from company
     *
     * @param sql
     * @return
     */
    @Override
    public SelectStatement compileEasySql(MetadataManager metadata, String sql) {

        try {
            MySqlLexer lexer = new MySqlLexer(CharStreams.fromString(sql));
            MySqlParser parser = new MySqlParser(new CommonTokenStream(lexer));
            SelectStatement select;
            if (databaseType.equals("dameng")) {
                select = new cn.granitech.business.query.dm.SelectStatement(parser.selectStatement(), Arrays.asList(parser.getRuleNames()));
            } else if(databaseType.equals("pgsql")){
                select = new cn.granitech.business.query.postgresql.SelectStatement(parser.selectStatement(), Arrays.asList(parser.getRuleNames()));
            }else {
                select = new SelectStatement(parser.selectStatement(), Arrays.asList(parser.getRuleNames()));
            }
            select.compiler(metadata);
            return select;
        } catch (Exception e) {
            log.error("sql编译失败：{}", sql);
            throw e;
        }
    }


    public QueryHelper(String dataBaseType, String databaseName) {
        this.databaseType = dataBaseType;
        this.databaseName = databaseName;
    }

    public static QueryHelper cretedQueryHelper() {
        return new QueryHelper(DbHelper.getDataBaseType().getName(), DbHelper.getDatabaseName());
    }

    @Override
    public String getDatabaseType() {
        return databaseType;
    }

    /**
     * 获取库名（模式名）
     * 目前只有达梦数据库可用
     *
     * @return
     */
    @Override
    public String getDatabaseName() {
        return databaseName;
    }


}
