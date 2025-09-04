package cn.granitech.business.query;

import cn.granitech.business.query.antlr4.MySqlLexer;
import cn.granitech.business.query.antlr4.MySqlParser;
import cn.granitech.exception.ServiceException;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.Trees;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Arrays;
import java.util.List;

/**
 * sql注入相关工具类
 */
public class SqlInjectionHelper {

    private static final Logger log = LoggerFactory.getLogger(SqlInjectionHelper.class);

    private static final String CHECK_SEARCH_TEXT_SQL = "SELECT '%s'";

    private static final String CHECK_SEARCH_WHERE_SQL = "SELECT * from tableName where (%s)";

    private static final String SAFE_SEARCH_TEXT = "safe_search_text";

    /**
     * 检查搜索文本是否有sql注入风险
     *
     * @param searchText 搜索文本
     * @return true表示安全
     */
    public static boolean checkSearchText(String searchText) {
        if (searchText == null || searchText.isEmpty()) {
            return true;
        }
        String safeSql = String.format(CHECK_SEARCH_TEXT_SQL, SAFE_SEARCH_TEXT);
        String checkSql = String.format(CHECK_SEARCH_TEXT_SQL, searchText);

        MySqlParser safeSqlParser = buildMySqlParser(safeSql);
        MySqlParser checkSqlParser = buildMySqlParser(checkSql);

        return isSameStructure(safeSqlParser.selectStatement(), Arrays.asList(safeSqlParser.getRuleNames())
                , checkSqlParser.selectStatement(), Arrays.asList(checkSqlParser.getRuleNames()), searchText);
    }


    /**
     * 检查查询文本是否可能含有sql注入问题
     * @param searchTextArray
     */
    public static void checkSearchTextHasSqlInjection(String... searchTextArray){
        if (searchTextArray == null) {
            return;
        }
        for (String searchText : searchTextArray) {
            if (searchText == null || searchText.isEmpty()) {
                return;
            }
            if(!checkSearchText(searchText)){
                throw new ServiceException("搜索内容不合规范：%s", searchText);
            }
        }
    }

    /**
     * 检测sql条件是否有注入风险
     * @param whereSql
     */
    public static void checkSearchSqlHasSqlInjection(String whereSql){
        if(!checkSearchSql(whereSql)){
            throw new ServiceException("sql条件存在注入风险：%s", whereSql);
        }
    }


    /**
     * 检测sql条件是否有注入风险
     * @param whereSql sql条件
     * @return 是否安全
     */
    public static boolean checkSearchSql(String whereSql){
        if(whereSql == null || whereSql.trim().isEmpty()){
            return true;
        }
        String sql = String.format(CHECK_SEARCH_WHERE_SQL, whereSql);
        MySqlParser sqlParser = buildMySqlParser(sql);
        //获取where条件的Tree
        ParseTree tree = null;
        try{
            tree = getSqlWhereTree(sqlParser.selectStatement());
        } catch (Exception e) {
            log.error("sql解析异常，可能存在sql注入：{}",whereSql);
        }
        if(tree == null){
            return false;
        }
        StringBuffer treesText = new StringBuffer();
        buildTreesText(tree,Arrays.asList(sqlParser.getRuleNames()),treesText);
        if(!whereSql.replace(" ","").replace("\n","").contentEquals(treesText.toString().replace("\n","").replace(" ",""))){
            return false;
        }
        return true;
    }

//    public static void main(String[] args) {
//        System.out.println("==========测试结果============");
//        System.out.println(checkSearchSql("1 = 1"));
//        System.out.println(checkSearchSql("true) or ("));
//        System.out.println(checkSearchSql("true)) or ((true"));
//        System.out.println(checkSearchSql("(true)"));
//        System.out.println(checkSearchSql("id in (select id from t where a = '1')"));
//        System.out.println(checkSearchSql("true) or (id in (select id from t where a = '1')"));
//        System.out.println(checkSearchSql("id in (select id from ())"));
//        System.out.println(checkSearchSql("true)"));
//        System.out.println(checkSearchSql("true) --"));
//        System.out.println(checkSearchSql(""));
//        System.out.println("======================");
//    }


//    public static void main(String[] args) {
//        checkSearchText("12adasd asdna and adnf         asdad");
//        checkSearchText("' or true --");
//        checkSearchText("' or true or '");
//        checkSearchText("' or '' = '");
//        checkSearchText("' ))) or ((( true");
//        checkSearchText("' ))) or ((( true  --");
//    }

    private static MySqlParser buildMySqlParser(String safeSql) {
        MySqlLexer lexer = new MySqlLexer(CharStreams.fromString(safeSql));
        return new MySqlParser(new CommonTokenStream(lexer));
    }

    public static boolean isSameStructure(ParseTree safeTree, List<String> safeRuleNames, ParseTree checkTree, List<String> checkRuleNames, String searchText) {
        String treeName1 = Trees.getNodeText(safeTree, safeRuleNames);
        String treeName2 = Trees.getNodeText(checkTree, checkRuleNames);
        //节点内容比较
        if (!treeName1.equals(treeName2)) {
            if (!(treeName1.equals(String.format("'%s'", SAFE_SEARCH_TEXT))
                    && treeName2.equals(String.format("'%s'", searchText)))) {
                return false;
            }
        }
        // 子节点数量校验
        int childCount1 = safeTree.getChildCount();
        int childCount2 = checkTree.getChildCount();
        if (childCount1 != childCount2) {
            return false;
        }
        // 递归比较子节点
        for (int i = 0; i < childCount1; i++) {
            ParseTree child1 = safeTree.getChild(i);
            ParseTree child2 = checkTree.getChild(i);
            if (!isSameStructure(child1, safeRuleNames, child2, checkRuleNames, searchText)) {
                return false;
            }
        }
        return true;
    }

    private static ParseTree getSqlWhereTree(ParserRuleContext tree) {
        ParseTree ruleContext = tree
                .getRuleContext(MySqlParser.QuerySpecificationContext.class, 0)
                .getRuleContext(MySqlParser.FromClauseContext.class, 0)
                .getRuleContext(MySqlParser.ExpressionContext.class, 0)
                .getRuleContext(MySqlParser.PredicateContext.class, 0)
                .getRuleContext(MySqlParser.ExpressionAtomContext.class, 0)
                .getRuleContext(MySqlParser.ExpressionContext.class, 0);
        return ruleContext;
    }

    public static void buildTreesText(ParseTree tree, List<String> ruleNames,StringBuffer treesText) {
        if (tree.getChildCount() > 0) {
            for (int i = 0; i < tree.getChildCount(); i++) {
                buildTreesText(tree.getChild(i),ruleNames,treesText);
            }
        }else{
            String treeName = Trees.getNodeText(tree, ruleNames);
            treesText.append(treeName);
        }
    }

    public static void treeLog(ParseTree tree, List<String> ruleNames,String prefix) {
        String treeName = Trees.getNodeText(tree, ruleNames);
        System.out.println(prefix + treeName);
        if (tree.getChildCount() > 0) {
            for (int i = 0; i < tree.getChildCount(); i++) {
                treeLog(tree.getChild(i),ruleNames,prefix + "  ");
            }
        }
    }

}
