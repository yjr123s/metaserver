package cn.granitech.business.query;

import cn.granitech.business.query.antlr4.MySqlLexer;
import cn.granitech.business.query.antlr4.MySqlParser;
import cn.granitech.util.DbHelper;
import cn.granitech.web.enumration.DatabaseTypeEnum;
import org.antlr.v4.runtime.CharStreams;
import org.antlr.v4.runtime.CommonTokenStream;
import org.antlr.v4.runtime.ParserRuleContext;
import org.antlr.v4.runtime.tree.ParseTree;
import org.antlr.v4.runtime.tree.Trees;

import java.util.Arrays;
import java.util.List;

/**
 * 兼容助手
 * 用于查询sql
 */
public class CompatibleHelper {


    public static String getCompatibleSql(String sql) {
        if (DbHelper.getDataBaseType() == DatabaseTypeEnum.DM) {
            return toDM(sql);
        }else if (DbHelper.getDataBaseType() == DatabaseTypeEnum.PG) {
            return toPgSql(sql);
        }
        return sql;
    }

    ;

    public static String toDM(String sql) {
        MySqlLexer lexer = new MySqlLexer(CharStreams.fromString(sql));
        MySqlParser parser = new MySqlParser(new CommonTokenStream(lexer));

        StringBuffer resultSql = new StringBuffer();
        treeToDMSql(parser.selectStatement(), Arrays.asList(parser.getRuleNames()), resultSql);
        return resultSql.toString();
    }

    private static void treeToDMSql(ParseTree tree, List<String> ruleNames, StringBuffer sql) {
        String nodeText = Trees.getNodeText(tree, ruleNames);

        //字段对象
        if (nodeText.equals("fullColumnName")) {
            ParserRuleContext prContext = (ParserRuleContext) tree;
            String text = prContext.getText();
            sql.append(" ");
            if (!text.contains(".")) {
                sql.append("\"").append(text).append("\"");
            } else {
                int i = text.lastIndexOf(".");
                sql.append(text, 0, i + 1).append("\"").append(text.substring(i + 1)).append("\"");
            }
            return;
        }
        //表名对象
        if (nodeText.equals("tableName")) {
            ParserRuleContext prContext = (ParserRuleContext) tree;
            sql.append(" \"").append(prContext.getText()).append("\"");
            return;
        }

        //查询节点对象
        if (nodeText.equals("selectElement")) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            if (prc.children != null) {
                //这里需要判断是否有AS关键字，暂时以children长度和索引判断，效率比较快。如果有其他情况导致异常，需要更改判断逻辑遍历查询是否包含AS。
                if (prc.children.size() == 3 && prc.children.get(1).getText().trim().equalsIgnoreCase("AS")) {
                    treeToDMSql(prc.children.get(0), ruleNames, sql);
                    sql.append(" AS \"").append(prc.children.get(2).getText()).append("\" ");
                    return;
                }
            }
        }

        //该节点不是最底层节点，递归解析
        if (tree instanceof ParserRuleContext) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            if (prc.children != null) {
                for (ParseTree child : prc.children) {
                    treeToDMSql(child, ruleNames, sql);
                }
                return;
            }
        }


        sql.append(" ");
        sql.append(nodeText);

    }



    public static String toPgSql(String sql) {
        MySqlLexer lexer = new MySqlLexer(CharStreams.fromString(sql));
        MySqlParser parser = new MySqlParser(new CommonTokenStream(lexer));

        StringBuffer resultSql = new StringBuffer();
        treeToPgSql(parser.selectStatement(), Arrays.asList(parser.getRuleNames()), resultSql);
        return resultSql.toString();
    }

    private static void treeToPgSql(ParseTree tree, List<String> ruleNames, StringBuffer sql) {
        String nodeText = Trees.getNodeText(tree, ruleNames);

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

        //该节点不是最底层节点，递归解析
        if (tree instanceof ParserRuleContext) {
            ParserRuleContext prc = (ParserRuleContext) tree;
            if (prc.children != null) {
                for (ParseTree child : prc.children) {
                    treeToPgSql(child, ruleNames, sql);
                }
                return;
            }
        }

        sql.append(" ");
        sql.append(nodeText);
    }

}
