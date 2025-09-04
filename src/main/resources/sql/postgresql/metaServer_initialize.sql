--
-- PostgreSQL database dump
--

-- Dumped from database version 16.1
-- Dumped by pg_dump version 16.1

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET search_path TO public;

--
-- Name: public; Type: SCHEMA; Schema: -; Owner: postgres

--
-- Name: on_update_current_timestamp_t_option_item(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.on_update_current_timestamp_t_option_item() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
   NEW.timestamp = now();
RETURN NEW;
END;
$$;


ALTER FUNCTION public.on_update_current_timestamp_t_option_item() OWNER TO postgres;

--
-- Name: on_update_current_timestamp_t_reference_cache(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.on_update_current_timestamp_t_reference_cache() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
   NEW.timestamp = now();
RETURN NEW;
END;
$$;


ALTER FUNCTION public.on_update_current_timestamp_t_reference_cache() OWNER TO postgres;

--
-- Name: on_update_current_timestamp_t_reference_list_map(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.on_update_current_timestamp_t_reference_list_map() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
   NEW.timestamp = now();
RETURN NEW;
END;
$$;


ALTER FUNCTION public.on_update_current_timestamp_t_reference_list_map() OWNER TO postgres;

--
-- Name: on_update_current_timestamp_t_status_item(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.on_update_current_timestamp_t_status_item() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
   NEW.timestamp = now();
RETURN NEW;
END;
$$;


ALTER FUNCTION public.on_update_current_timestamp_t_status_item() OWNER TO postgres;

--
-- Name: on_update_current_timestamp_t_tag_item(); Type: FUNCTION; Schema: public; Owner: postgres
--

CREATE FUNCTION public.on_update_current_timestamp_t_tag_item() RETURNS trigger
    LANGUAGE plpgsql
    AS $$
BEGIN
   NEW.timestamp = now();
RETURN NEW;
END;
$$;


ALTER FUNCTION public.on_update_current_timestamp_t_tag_item() OWNER TO postgres;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: t_approval_config; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_approval_config (
                                          autoid bigint NOT NULL,
                                          approvalconfigid character(40) NOT NULL,
                                          approvalflowid character(40),
                                          entitycode integer DEFAULT 0 NOT NULL,
                                          flowname character varying(100) NOT NULL,
                                          runningtotal bigint DEFAULT '0'::bigint NOT NULL,
                                          completetotal bigint DEFAULT '0'::bigint NOT NULL,
                                          isdisabled smallint DEFAULT '0'::smallint,
                                          isdeleted smallint DEFAULT '0'::smallint,
                                          createdby character(40) NOT NULL,
                                          createdon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                          modifiedby character(40),
                                          modifiedon timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
                                          wfprocdefid character varying(60),
                                          flowtype smallint DEFAULT '1'::smallint,
                                          configtag character varying(300)
);


ALTER TABLE public.t_approval_config OWNER TO postgres;

--
-- Name: TABLE t_approval_config; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_approval_config IS '审批流程总表';


--
-- Name: COLUMN t_approval_config.approvalflowid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.approvalflowid IS '最新的流程定义id';


--
-- Name: COLUMN t_approval_config.entitycode; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.entitycode IS '实体code';


--
-- Name: COLUMN t_approval_config.flowname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.flowname IS '流程名称';


--
-- Name: COLUMN t_approval_config.runningtotal; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.runningtotal IS '运行中的流程统计';


--
-- Name: COLUMN t_approval_config.completetotal; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.completetotal IS '结束的流程统计';


--
-- Name: COLUMN t_approval_config.isdisabled; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.isdisabled IS '是否禁用';


--
-- Name: COLUMN t_approval_config.isdeleted; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.isdeleted IS '是否删除';


--
-- Name: COLUMN t_approval_config.createdby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.createdby IS '创建人';


--
-- Name: COLUMN t_approval_config.createdon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.createdon IS '创建时间';


--
-- Name: COLUMN t_approval_config.modifiedby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.modifiedby IS '修改人';


--
-- Name: COLUMN t_approval_config.modifiedon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.modifiedon IS '修改时间';


--
-- Name: COLUMN t_approval_config.wfprocdefid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.wfprocdefid IS 'wf定义ID';


--
-- Name: COLUMN t_approval_config.flowtype; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.flowtype IS '工作流类型';


--
-- Name: COLUMN t_approval_config.configtag; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_config.configtag IS '配置标签';


--
-- Name: t_approval_config_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_approval_config_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_approval_config_autoid_seq OWNER TO postgres;

--
-- Name: t_approval_config_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_approval_config_autoid_seq OWNED BY public.t_approval_config.autoid;


--
-- Name: t_approval_flow; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_approval_flow (
                                        autoid bigint NOT NULL,
                                        approvalflowid character(40) NOT NULL,
                                        approvalconfigid character(40) NOT NULL,
                                        flowdefinition text,
                                        createdon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                        createdby character(40) NOT NULL,
                                        wfprocdefid character varying(60),
                                        wflogicflow text
);


ALTER TABLE public.t_approval_flow OWNER TO postgres;

--
-- Name: TABLE t_approval_flow; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_approval_flow IS '审批-流程定义';


--
-- Name: COLUMN t_approval_flow.approvalflowid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.approvalflowid IS '流程定义id';


--
-- Name: COLUMN t_approval_flow.approvalconfigid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.approvalconfigid IS '审批流程id';


--
-- Name: COLUMN t_approval_flow.flowdefinition; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.flowdefinition IS '流程定义json';


--
-- Name: COLUMN t_approval_flow.createdon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.createdon IS '创建时间';


--
-- Name: COLUMN t_approval_flow.createdby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.createdby IS '创建人';


--
-- Name: COLUMN t_approval_flow.wfprocdefid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.wfprocdefid IS 'wf定义Id';


--
-- Name: COLUMN t_approval_flow.wflogicflow; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_flow.wflogicflow IS 'logicFlow的Json对象';


--
-- Name: t_approval_flow_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_approval_flow_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_approval_flow_autoid_seq OWNER TO postgres;

--
-- Name: t_approval_flow_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_approval_flow_autoid_seq OWNED BY public.t_approval_flow.autoid;


--
-- Name: t_approval_history; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_approval_history (
                                           autoid bigint NOT NULL,
                                           approvalhistoryid character(40) NOT NULL,
                                           approvaltaskid character(40) NOT NULL,
                                           approver character(40),
                                           stepname character(40) NOT NULL,
                                           currentnode smallint DEFAULT '0'::smallint NOT NULL,
                                           nodetype smallint DEFAULT '1'::smallint NOT NULL,
                                           remark character varying(600),
                                           isbacked smallint DEFAULT '0'::smallint,
                                           approvalon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                           attrmore character varying(700),
                                           createdby character(40) NOT NULL,
                                           createdon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                           modifiedby character(40),
                                           modifiedon timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
                                           signatureimage text
);


ALTER TABLE public.t_approval_history OWNER TO postgres;

--
-- Name: TABLE t_approval_history; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_approval_history IS '审批-历史表';


--
-- Name: COLUMN t_approval_history.approvalhistoryid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.approvalhistoryid IS '流程历史id';


--
-- Name: COLUMN t_approval_history.approvaltaskid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.approvaltaskid IS '流程任务id';


--
-- Name: COLUMN t_approval_history.approver; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.approver IS '审批人';


--
-- Name: COLUMN t_approval_history.stepname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.stepname IS '步骤名称';


--
-- Name: COLUMN t_approval_history.currentnode; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.currentnode IS '当前节点';


--
-- Name: COLUMN t_approval_history.nodetype; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.nodetype IS '审核类型';


--
-- Name: COLUMN t_approval_history.remark; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.remark IS '批注';


--
-- Name: COLUMN t_approval_history.isbacked; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.isbacked IS '是否驳回';


--
-- Name: COLUMN t_approval_history.approvalon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.approvalon IS '审批时间';


--
-- Name: COLUMN t_approval_history.attrmore; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.attrmore IS '扩展属性 (JSON Map)';


--
-- Name: COLUMN t_approval_history.createdby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.createdby IS '创建人';


--
-- Name: COLUMN t_approval_history.createdon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.createdon IS '创建时间';


--
-- Name: COLUMN t_approval_history.modifiedby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.modifiedby IS '修改人';


--
-- Name: COLUMN t_approval_history.modifiedon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.modifiedon IS '修改时间';


--
-- Name: COLUMN t_approval_history.signatureimage; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_history.signatureimage IS '签名图片';


--
-- Name: t_approval_history_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_approval_history_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_approval_history_autoid_seq OWNER TO postgres;

--
-- Name: t_approval_history_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_approval_history_autoid_seq OWNED BY public.t_approval_history.autoid;


--
-- Name: t_approval_task; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_approval_task (
                                        autoid bigint NOT NULL,
                                        approvaltaskid character(40) NOT NULL,
                                        approvalflowid character(40),
                                        approvalconfigid character(40),
                                        approvalstatus smallint DEFAULT '0'::smallint NOT NULL,
                                        entityid character(40) NOT NULL,
                                        currentnode smallint DEFAULT '0'::smallint NOT NULL,
                                        signtype smallint DEFAULT '2'::smallint NOT NULL,
                                        stepname character varying(200),
                                        approvaluser character(40) NOT NULL,
                                        approvalon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                        remark character varying(600),
                                        attrmore text,
                                        createdby character(40) NOT NULL,
                                        createdon timestamp with time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
                                        modifiedby character(40),
                                        modifiedon timestamp with time zone DEFAULT CURRENT_TIMESTAMP,
                                        wfprocinsid character varying(60),
                                        wftaskid character varying(60)
);


ALTER TABLE public.t_approval_task OWNER TO postgres;

--
-- Name: TABLE t_approval_task; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_approval_task IS '审批-任务表';


--
-- Name: COLUMN t_approval_task.approvaltaskid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvaltaskid IS '流程任务id';


--
-- Name: COLUMN t_approval_task.approvalflowid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvalflowid IS '流程定义id';


--
-- Name: COLUMN t_approval_task.approvalconfigid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvalconfigid IS '流程配置id';


--
-- Name: COLUMN t_approval_task.approvalstatus; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvalstatus IS '审核状态';


--
-- Name: COLUMN t_approval_task.entityid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.entityid IS '实体Id';


--
-- Name: COLUMN t_approval_task.currentnode; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.currentnode IS '当前节点';


--
-- Name: COLUMN t_approval_task.signtype; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.signtype IS '1：会签 2：或签';


--
-- Name: COLUMN t_approval_task.approvaluser; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvaluser IS '审批人';


--
-- Name: COLUMN t_approval_task.approvalon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.approvalon IS '审批时间';


--
-- Name: COLUMN t_approval_task.remark; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.remark IS '批注';


--
-- Name: COLUMN t_approval_task.attrmore; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.attrmore IS '扩展属性 (JSON Map)';


--
-- Name: COLUMN t_approval_task.createdby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.createdby IS '创建人';


--
-- Name: COLUMN t_approval_task.createdon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.createdon IS '创建时间';


--
-- Name: COLUMN t_approval_task.modifiedby; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.modifiedby IS '修改人';


--
-- Name: COLUMN t_approval_task.modifiedon; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.modifiedon IS '修改时间';


--
-- Name: COLUMN t_approval_task.wfprocinsid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.wfprocinsid IS 'wf流程实例Id';


--
-- Name: COLUMN t_approval_task.wftaskid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_approval_task.wftaskid IS 'wf流程任务Id';


--
-- Name: t_approval_task_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_approval_task_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_approval_task_autoid_seq OWNER TO postgres;

--
-- Name: t_approval_task_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_approval_task_autoid_seq OWNED BY public.t_approval_task.autoid;


--
-- Name: t_attachment; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_attachment (
                                     autoid bigint NOT NULL,
                                     attachmentid character(40) NOT NULL,
                                     createdon timestamp with time zone NOT NULL,
                                     createdby character(40) NOT NULL,
                                     modifiedon timestamp with time zone,
                                     modifiedby character(40),
                                     isdeleted smallint DEFAULT '0'::smallint,
                                     filename character varying(200),
                                     fileurl text,
                                     filesize numeric(18,6),
                                     recordid character varying(200),
                                     parentdirectory character(40),
                                     filetype character varying(200),
                                     entitycode bigint
);


ALTER TABLE public.t_attachment OWNER TO postgres;

--
-- Name: COLUMN t_attachment.filename; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.filename IS '文件名称';


--
-- Name: COLUMN t_attachment.fileurl; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.fileurl IS 'url';


--
-- Name: COLUMN t_attachment.filesize; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.filesize IS '文件大小';


--
-- Name: COLUMN t_attachment.recordid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.recordid IS '所属记录';


--
-- Name: COLUMN t_attachment.parentdirectory; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.parentdirectory IS '上级目录';


--
-- Name: COLUMN t_attachment.filetype; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.filetype IS '类型';


--
-- Name: COLUMN t_attachment.entitycode; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_attachment.entitycode IS '实体Code';


--
-- Name: t_attachment_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_attachment_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_attachment_autoid_seq OWNER TO postgres;

--
-- Name: t_attachment_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_attachment_autoid_seq OWNED BY public.t_attachment.autoid;


--
-- Name: t_backup_database; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_backup_database (
                                          autoid bigint NOT NULL,
                                          backupdatabaseid character(40) NOT NULL,
                                          createdon timestamp with time zone NOT NULL,
                                          createdby character(40) NOT NULL,
                                          modifiedon timestamp with time zone,
                                          modifiedby character(40),
                                          isdeleted smallint DEFAULT '0'::smallint,
                                          database character varying(200),
                                          errorlog text,
                                          backupfile text,
                                          state smallint,
                                          overdue smallint
);


ALTER TABLE public.t_backup_database OWNER TO postgres;

--
-- Name: t_backup_database_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_backup_database_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_backup_database_autoid_seq OWNER TO postgres;

--
-- Name: t_backup_database_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_backup_database_autoid_seq OWNED BY public.t_backup_database.autoid;


--
-- Name: t_chart; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_chart (
                                autoid bigint NOT NULL,
                                chartid character(40) NOT NULL,
                                chartname character varying(200),
                                chartdata text,
                                createdon timestamp with time zone NOT NULL,
                                createdby character(40) NOT NULL,
                                owneruser character(40) NOT NULL,
                                ownerdepartment character(40) NOT NULL,
                                modifiedon timestamp with time zone,
                                modifiedby character(40),
                                isdeleted smallint DEFAULT '0'::smallint,
                                defaultchart smallint,
                                mobilechartdata text
);


ALTER TABLE public.t_chart OWNER TO postgres;

--
-- Name: t_chart_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_chart_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_chart_autoid_seq OWNER TO postgres;

--
-- Name: t_chart_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_chart_autoid_seq OWNED BY public.t_chart.autoid;


--
-- Name: t_data_list_view; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_data_list_view (
                                         autoid bigint NOT NULL,
                                         datalistviewid character(40) NOT NULL,
                                         createdon timestamp with time zone NOT NULL,
                                         createdby character(40) NOT NULL,
                                         modifiedon timestamp with time zone,
                                         modifiedby character(40),
                                         entitycode bigint,
                                         viewname character varying(190),
                                         headerjson text,
                                         filterjson text,
                                         paginationjson text,
                                         sortjson text,
                                         presetfilter text
);


ALTER TABLE public.t_data_list_view OWNER TO postgres;

--
-- Name: t_data_list_view_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_data_list_view_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_data_list_view_autoid_seq OWNER TO postgres;

--
-- Name: t_data_list_view_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_data_list_view_autoid_seq OWNED BY public.t_data_list_view.autoid;


--
-- Name: t_department; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_department (
                                     autoid bigint NOT NULL,
                                     departmentid character(40) NOT NULL,
                                     isdeleted smallint DEFAULT '0'::smallint,
                                     parentdepartmentid character(40),
                                     departmentname character varying(190),
                                     description text,
                                     wxworkdepartmentid character varying(200),
                                     dingdepartmentid character varying(200),
                                     departmentowneruser character varying(40),
                                     displayorder bigint
);


ALTER TABLE public.t_department OWNER TO postgres;

--
-- Name: COLUMN t_department.wxworkdepartmentid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_department.wxworkdepartmentid IS '企业微信部门ID';


--
-- Name: COLUMN t_department.dingdepartmentid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_department.dingdepartmentid IS '钉钉部门ID';


--
-- Name: COLUMN t_department.departmentowneruser; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_department.departmentowneruser IS '部门负责人';


--
-- Name: COLUMN t_department.displayorder; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_department.displayorder IS '排序';


--
-- Name: t_department_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_department_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_department_autoid_seq OWNER TO postgres;

--
-- Name: t_department_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_department_autoid_seq OWNED BY public.t_department.autoid;


--
-- Name: t_external_form; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_external_form (
                                        autoid bigint NOT NULL,
                                        externalformid character(40) NOT NULL,
                                        createdon timestamp with time zone NOT NULL,
                                        createdby character(40) NOT NULL,
                                        modifiedon timestamp with time zone,
                                        modifiedby character(40),
                                        isdeleted smallint DEFAULT '0'::smallint,
                                        bindusers character(40),
                                        isdisabled smallint,
                                        entitycode bigint,
                                        externalformname character varying(200)
);


ALTER TABLE public.t_external_form OWNER TO postgres;

--
-- Name: COLUMN t_external_form.entitycode; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_external_form.entitycode IS '实体Code';


--
-- Name: COLUMN t_external_form.externalformname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_external_form.externalformname IS '外置表单名称';


--
-- Name: t_external_form_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_external_form_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_external_form_autoid_seq OWNER TO postgres;

--
-- Name: t_external_form_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_external_form_autoid_seq OWNED BY public.t_external_form.autoid;


--
-- Name: t_follow_up; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_follow_up (
                                    autoid bigint NOT NULL,
                                    followupid character(40) NOT NULL,
                                    createdon timestamp with time zone NOT NULL,
                                    createdby character(40) NOT NULL,
                                    modifiedon timestamp with time zone,
                                    modifiedby character(40),
                                    isdeleted smallint DEFAULT '0'::smallint,
                                    content text,
                                    recordid character(40),
                                    attachment text,
                                    waytype smallint,
                                    picture text
);


ALTER TABLE public.t_follow_up OWNER TO postgres;

--
-- Name: t_follow_up_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_follow_up_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_follow_up_autoid_seq OWNER TO postgres;

--
-- Name: t_follow_up_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_follow_up_autoid_seq OWNED BY public.t_follow_up.autoid;


--
-- Name: t_form_layout; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_form_layout (
                                      autoid bigint NOT NULL,
                                      formlayoutid character(40) NOT NULL,
                                      createdon timestamp with time zone NOT NULL,
                                      createdby character(40) NOT NULL,
                                      modifiedon timestamp with time zone,
                                      modifiedby character(40),
                                      layoutname character varying(190),
                                      entitycode bigint,
                                      layoutjson text,
                                      shareto text
);


ALTER TABLE public.t_form_layout OWNER TO postgres;

--
-- Name: t_form_layout_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_form_layout_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_form_layout_autoid_seq OWNER TO postgres;

--
-- Name: t_form_layout_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_form_layout_autoid_seq OWNED BY public.t_form_layout.autoid;


--
-- Name: t_layout_config; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_layout_config (
                                        autoid bigint NOT NULL,
                                        layoutconfigid character(40) NOT NULL,
                                        configname character varying(200),
                                        entitycode bigint,
                                        config text,
                                        applytype character varying(200),
                                        shareto text,
                                        createdon timestamp with time zone NOT NULL,
                                        createdby character(40) NOT NULL,
                                        owneruser character(40) NOT NULL,
                                        ownerdepartment character(40) NOT NULL,
                                        modifiedon timestamp with time zone,
                                        modifiedby character(40),
                                        isdeleted smallint DEFAULT '0'::smallint,
                                        modelname character varying(200)
);


ALTER TABLE public.t_layout_config OWNER TO postgres;

--
-- Name: COLUMN t_layout_config.modelname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_layout_config.modelname IS '模组名称';


--
-- Name: t_layout_config_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_layout_config_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_layout_config_autoid_seq OWNER TO postgres;

--
-- Name: t_layout_config_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_layout_config_autoid_seq OWNED BY public.t_layout_config.autoid;


--
-- Name: t_login_log; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_login_log (
                                    autoid bigint NOT NULL,
                                    loginlogid character(40) NOT NULL,
                                    loginuser character(40),
                                    sessionid character varying(200),
                                    ip character varying(200),
                                    browsername character varying(200),
                                    logout smallint,
                                    logouttype character varying(200),
                                    logouttime timestamp with time zone,
                                    createdon timestamp with time zone NOT NULL,
                                    createdby character(40) NOT NULL,
                                    modifiedon timestamp with time zone,
                                    modifiedby character(40),
                                    isdeleted smallint DEFAULT '0'::smallint
);


ALTER TABLE public.t_login_log OWNER TO postgres;

--
-- Name: t_login_log_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_login_log_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_login_log_autoid_seq OWNER TO postgres;

--
-- Name: t_login_log_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_login_log_autoid_seq OWNED BY public.t_login_log.autoid;


--
-- Name: t_meta_api; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_meta_api (
                                   autoid bigint NOT NULL,
                                   metaapiid character(40) NOT NULL,
                                   appid character(24) NOT NULL,
                                   appsecret character(64),
                                   binduser character(40),
                                   bindips character varying(200),
                                   createdon timestamp with time zone NOT NULL,
                                   createdby character(40) NOT NULL,
                                   modifiedon timestamp with time zone,
                                   modifiedby character(40),
                                   isdeleted smallint DEFAULT '0'::smallint
);


ALTER TABLE public.t_meta_api OWNER TO postgres;

--
-- Name: t_meta_api_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_meta_api_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_meta_api_autoid_seq OWNER TO postgres;

--
-- Name: t_meta_api_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_meta_api_autoid_seq OWNED BY public.t_meta_api.autoid;


--
-- Name: t_meta_entity; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_meta_entity (
                                      autoid bigint NOT NULL,
                                      entityid character(40) NOT NULL,
                                      name character varying(190) NOT NULL,
                                      label character varying(190) NOT NULL,
                                      physicalname character varying(190) NOT NULL,
                                      entitycode smallint NOT NULL,
                                      detailentityflag smallint NOT NULL,
                                      mainentity character varying(190),
                                      layoutable smallint NOT NULL,
                                      listable smallint NOT NULL,
                                      authorizable smallint NOT NULL,
                                      shareable smallint NOT NULL,
                                      assignable smallint NOT NULL,
                                      tags character varying(500),
                                      extraattrs text
);


ALTER TABLE public.t_meta_entity OWNER TO postgres;

--
-- Name: TABLE t_meta_entity; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_meta_entity IS '元数据实体表';


--
-- Name: COLUMN t_meta_entity.tags; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_meta_entity.tags IS '分类标签';


--
-- Name: COLUMN t_meta_entity.extraattrs; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_meta_entity.extraattrs IS '扩展属性json';


--
-- Name: t_meta_entity_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_meta_entity_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_meta_entity_autoid_seq OWNER TO postgres;

--
-- Name: t_meta_entity_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_meta_entity_autoid_seq OWNED BY public.t_meta_entity.autoid;


--
-- Name: t_meta_field; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_meta_field (
                                     autoid bigint NOT NULL,
                                     fieldid character(40) NOT NULL,
                                     entitycode smallint NOT NULL,
                                     name character varying(190) NOT NULL,
                                     label character varying(190) NOT NULL,
                                     physicalname character varying(190) NOT NULL,
                                     type character varying(50) NOT NULL,
                                     description character varying(500),
                                     displayorder smallint DEFAULT '0'::smallint,
                                     nullable smallint NOT NULL,
                                     creatable smallint NOT NULL,
                                     updatable smallint NOT NULL,
                                     idfieldflag smallint NOT NULL,
                                     namefieldflag smallint NOT NULL,
                                     maindetailfieldflag smallint NOT NULL,
                                     defaultmemberoflistflag smallint NOT NULL,
                                     referto character varying(500) DEFAULT ''::character varying NOT NULL,
                                     referencesetting text,
                                     fieldviewmodel text,
                                     extraattrs text
);


ALTER TABLE public.t_meta_field OWNER TO postgres;

--
-- Name: TABLE t_meta_field; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_meta_field IS '元数据实体字段表';


--
-- Name: COLUMN t_meta_field.extraattrs; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_meta_field.extraattrs IS '扩展属性json';


--
-- Name: t_meta_field_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_meta_field_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_meta_field_autoid_seq OWNER TO postgres;

--
-- Name: t_meta_field_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_meta_field_autoid_seq OWNED BY public.t_meta_field.autoid;


--
-- Name: t_notification; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_notification (
                                       autoid bigint NOT NULL,
                                       notificationid character(40) NOT NULL,
                                       fromuser character(40) NOT NULL,
                                       touser character(40) NOT NULL,
                                       relatedrecord character(40) DEFAULT ''::bpchar NOT NULL,
                                       message text NOT NULL,
                                       type smallint DEFAULT '0'::smallint NOT NULL,
                                       unread smallint DEFAULT '1'::smallint NOT NULL,
                                       createdon timestamp with time zone NOT NULL,
                                       createdby character(40) NOT NULL,
                                       modifiedon timestamp with time zone,
                                       modifiedby character(40),
                                       isdeleted smallint DEFAULT '0'::smallint
);


ALTER TABLE public.t_notification OWNER TO postgres;

--
-- Name: COLUMN t_notification.relatedrecord; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_notification.relatedrecord IS '相关记录Id';


--
-- Name: t_notification_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_notification_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_notification_autoid_seq OWNER TO postgres;

--
-- Name: t_notification_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_notification_autoid_seq OWNED BY public.t_notification.autoid;


--
-- Name: t_option_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_option_item (
                                      autoid bigint NOT NULL,
                                      optionitemid character varying(40) NOT NULL,
                                      entityname character varying(150) NOT NULL,
                                      fieldname character varying(150) NOT NULL,
                                      value smallint NOT NULL,
                                      label character varying(190) NOT NULL,
                                      displayorder smallint DEFAULT '0'::smallint NOT NULL,
                                      systemflag smallint DEFAULT '0'::smallint NOT NULL,
                                      "timestamp" timestamp with time zone
);


ALTER TABLE public.t_option_item OWNER TO postgres;

--
-- Name: COLUMN t_option_item.systemflag; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_option_item.systemflag IS '1为系统选项，禁用修改';


--
-- Name: t_option_item_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_option_item_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_option_item_autoid_seq OWNER TO postgres;

--
-- Name: t_option_item_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_option_item_autoid_seq OWNED BY public.t_option_item.autoid;


--
-- Name: t_recycle_bin; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_recycle_bin (
                                      autoid bigint NOT NULL,
                                      recyclebinid character(40) NOT NULL,
                                      entitycode smallint,
                                      entityid character varying(200),
                                      entityname character varying(200),
                                      deletedby character(40),
                                      deletedon timestamp with time zone,
                                      deletedwith character varying(200),
                                      restoreby character(40),
                                      restoreon timestamp with time zone,
                                      detailentityids text
);


ALTER TABLE public.t_recycle_bin OWNER TO postgres;

--
-- Name: t_recycle_bin_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_recycle_bin_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_recycle_bin_autoid_seq OWNER TO postgres;

--
-- Name: t_recycle_bin_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_recycle_bin_autoid_seq OWNED BY public.t_recycle_bin.autoid;


--
-- Name: t_reference_cache; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_reference_cache (
                                          autoid bigint NOT NULL,
                                          cacheid character(40) NOT NULL,
                                          referenceid character(40) NOT NULL,
                                          recordlabel character varying(190) NOT NULL,
                                          "timestamp" timestamp with time zone
);


ALTER TABLE public.t_reference_cache OWNER TO postgres;

--
-- Name: TABLE t_reference_cache; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_reference_cache IS '所有实体主键和名称字段值缓存表。';


--
-- Name: t_reference_cache_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_reference_cache_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_reference_cache_autoid_seq OWNER TO postgres;

--
-- Name: t_reference_cache_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_reference_cache_autoid_seq OWNED BY public.t_reference_cache.autoid;


--
-- Name: t_reference_list_map; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_reference_list_map (
                                             autoid bigint NOT NULL,
                                             mapid character(40) NOT NULL,
                                             entityname character varying(150) NOT NULL,
                                             fieldname character varying(150) NOT NULL,
                                             objectid character(40) NOT NULL,
                                             toid character(40) NOT NULL,
                                             "timestamp" timestamp with time zone
);


ALTER TABLE public.t_reference_list_map OWNER TO postgres;

--
-- Name: TABLE t_reference_list_map; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_reference_list_map IS '多对多引用字段中间表';


--
-- Name: t_reference_list_map_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_reference_list_map_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_reference_list_map_autoid_seq OWNER TO postgres;

--
-- Name: t_reference_list_map_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_reference_list_map_autoid_seq OWNED BY public.t_reference_list_map.autoid;


--
-- Name: t_report_config; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_report_config (
                                        autoid bigint NOT NULL,
                                        reportconfigid character(40) NOT NULL,
                                        entitycode bigint,
                                        reportname character varying(200),
                                        reportjson text,
                                        modifiedby character(40),
                                        modifiedon timestamp with time zone,
                                        createdby character(40) NOT NULL,
                                        createdon timestamp with time zone NOT NULL,
                                        isdeleted smallint DEFAULT '0'::smallint,
                                        isdisabled smallint DEFAULT '0'::smallint,
                                        pdfwatermark text
);


ALTER TABLE public.t_report_config OWNER TO postgres;

--
-- Name: COLUMN t_report_config.pdfwatermark; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_report_config.pdfwatermark IS 'pdf水印';


--
-- Name: t_report_config_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_report_config_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_report_config_autoid_seq OWNER TO postgres;

--
-- Name: t_report_config_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_report_config_autoid_seq OWNED BY public.t_report_config.autoid;


--
-- Name: t_revision_history; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_revision_history (
                                           autoid bigint NOT NULL,
                                           revisionhistoryid character(40) NOT NULL,
                                           isdeleted smallint DEFAULT '0'::smallint,
                                           entitycode bigint,
                                           entityid character varying(40),
                                           revisiontype smallint,
                                           revisioncontent text,
                                           revisionby character(40),
                                           revisionon timestamp with time zone
);


ALTER TABLE public.t_revision_history OWNER TO postgres;

--
-- Name: t_revision_history_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_revision_history_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_revision_history_autoid_seq OWNER TO postgres;

--
-- Name: t_revision_history_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_revision_history_autoid_seq OWNED BY public.t_revision_history.autoid;


--
-- Name: t_role; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_role (
                               autoid bigint NOT NULL,
                               roleid character(40) NOT NULL,
                               rolename character varying(190),
                               createdon timestamp with time zone NOT NULL,
                               createdby character(40) NOT NULL,
                               modifiedon timestamp with time zone,
                               modifiedby character(40),
                               isdeleted smallint DEFAULT '0'::smallint,
                               description text,
                               disabled smallint,
                               rightjson text
);


ALTER TABLE public.t_role OWNER TO postgres;

--
-- Name: t_role_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_role_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_role_autoid_seq OWNER TO postgres;

--
-- Name: t_role_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_role_autoid_seq OWNED BY public.t_role.autoid;


--
-- Name: t_router_menu; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_router_menu (
                                      autoid bigint NOT NULL,
                                      routermenuid character(40) NOT NULL,
                                      createdon timestamp with time zone NOT NULL,
                                      createdby character(40) NOT NULL,
                                      modifiedon timestamp with time zone,
                                      modifiedby character(40),
                                      isdeleted smallint DEFAULT '0'::smallint,
                                      menujson text
);


ALTER TABLE public.t_router_menu OWNER TO postgres;

--
-- Name: t_router_menu_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_router_menu_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_router_menu_autoid_seq OWNER TO postgres;

--
-- Name: t_router_menu_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_router_menu_autoid_seq OWNED BY public.t_router_menu.autoid;


--
-- Name: t_share_access; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_share_access (
                                       autoid bigint NOT NULL,
                                       shareaccessid character(40) NOT NULL,
                                       entitycode bigint,
                                       entityid character(40),
                                       shareto character(40),
                                       withupdate smallint DEFAULT '0'::smallint,
                                       createdon timestamp with time zone NOT NULL,
                                       createdby character(40) NOT NULL,
                                       modifiedon timestamp with time zone,
                                       modifiedby character(40)
);


ALTER TABLE public.t_share_access OWNER TO postgres;

--
-- Name: t_share_access_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_share_access_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_share_access_autoid_seq OWNER TO postgres;

--
-- Name: t_share_access_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_share_access_autoid_seq OWNED BY public.t_share_access.autoid;


--
-- Name: t_status_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_status_item (
                                      autoid bigint NOT NULL,
                                      statusitemid character varying(40) NOT NULL,
                                      fieldname character varying(150) NOT NULL,
                                      value smallint NOT NULL,
                                      label character varying(190) NOT NULL,
                                      displayorder smallint DEFAULT '0'::smallint NOT NULL,
                                      "timestamp" timestamp with time zone
);


ALTER TABLE public.t_status_item OWNER TO postgres;

--
-- Name: TABLE t_status_item; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_status_item IS '系统状态选项表';


--
-- Name: COLUMN t_status_item.statusitemid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_status_item.statusitemid IS 'id';


--
-- Name: COLUMN t_status_item.fieldname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_status_item.fieldname IS '状态字段名称';


--
-- Name: COLUMN t_status_item.value; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_status_item.value IS '状态值';


--
-- Name: COLUMN t_status_item.label; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_status_item.label IS '状态label';


--
-- Name: COLUMN t_status_item.displayorder; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_status_item.displayorder IS '显示顺序';


--
-- Name: t_status_item_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_status_item_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_status_item_autoid_seq OWNER TO postgres;

--
-- Name: t_status_item_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_status_item_autoid_seq OWNED BY public.t_status_item.autoid;


--
-- Name: t_system_setting; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_system_setting (
                                         autoid bigint NOT NULL,
                                         systemsettingid character(40) NOT NULL,
                                         createdon timestamp with time zone NOT NULL,
                                         createdby character(40) NOT NULL,
                                         modifiedon timestamp with time zone,
                                         modifiedby character(40),
                                         settingname character varying(190),
                                         settingvalue text,
                                         defaultvalue text
);


ALTER TABLE public.t_system_setting OWNER TO postgres;

--
-- Name: t_system_setting_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_system_setting_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_system_setting_autoid_seq OWNER TO postgres;

--
-- Name: t_system_setting_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_system_setting_autoid_seq OWNED BY public.t_system_setting.autoid;


--
-- Name: t_tag_item; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_tag_item (
                                   autoid bigint NOT NULL,
                                   tagitemid character(40) NOT NULL,
                                   entityname character varying(150) NOT NULL,
                                   fieldname character varying(150) NOT NULL,
                                   value character varying(190) NOT NULL,
                                   displayorder smallint DEFAULT '0'::smallint NOT NULL,
                                   "timestamp" timestamp with time zone
);


ALTER TABLE public.t_tag_item OWNER TO postgres;

--
-- Name: t_tag_item_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_tag_item_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_tag_item_autoid_seq OWNER TO postgres;

--
-- Name: t_tag_item_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_tag_item_autoid_seq OWNED BY public.t_tag_item.autoid;


--
-- Name: t_team; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_team (
                               autoid bigint NOT NULL,
                               teamid character(40) NOT NULL,
                               teamname character varying(190),
                               principalid character(40),
                               disabled smallint DEFAULT '0'::smallint,
                               createdon timestamp with time zone NOT NULL,
                               createdby character(40) NOT NULL,
                               owneruser character(40) NOT NULL,
                               ownerdepartment character(40) NOT NULL,
                               modifiedon timestamp with time zone,
                               modifiedby character(40),
                               isdeleted smallint DEFAULT '0'::smallint
);


ALTER TABLE public.t_team OWNER TO postgres;

--
-- Name: TABLE t_team; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON TABLE public.t_team IS '团队表';


--
-- Name: COLUMN t_team.teamid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_team.teamid IS '主键ID';


--
-- Name: COLUMN t_team.teamname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_team.teamname IS '团队名称';


--
-- Name: COLUMN t_team.principalid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_team.principalid IS '负责人ID';


--
-- Name: COLUMN t_team.disabled; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_team.disabled IS '是否禁用';


--
-- Name: t_team_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_team_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_team_autoid_seq OWNER TO postgres;

--
-- Name: t_team_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_team_autoid_seq OWNED BY public.t_team.autoid;


--
-- Name: t_todo_task; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_todo_task (
                                    autoid bigint NOT NULL,
                                    todotaskid character(40) NOT NULL,
                                    createdon timestamp with time zone NOT NULL,
                                    createdby character(40) NOT NULL,
                                    owneruser character(40) NOT NULL,
                                    ownerdepartment character(40) NOT NULL,
                                    modifiedon timestamp with time zone,
                                    modifiedby character(40),
                                    isdeleted smallint DEFAULT '0'::smallint,
                                    todoitem text,
                                    tododate date,
                                    remindtype character varying(300),
                                    recordid character(40)
);


ALTER TABLE public.t_todo_task OWNER TO postgres;

--
-- Name: t_todo_task_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_todo_task_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_todo_task_autoid_seq OWNER TO postgres;

--
-- Name: t_todo_task_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_todo_task_autoid_seq OWNED BY public.t_todo_task.autoid;


--
-- Name: t_transform; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_transform (
                                    autoid bigint NOT NULL,
                                    transformid character(40) NOT NULL,
                                    createdon timestamp with time zone NOT NULL,
                                    createdby character(40) NOT NULL,
                                    modifiedon timestamp with time zone,
                                    modifiedby character(40),
                                    isdeleted smallint DEFAULT '0'::smallint,
                                    sourceentity character varying(200),
                                    targetentity character varying(200),
                                    fieldmapping text,
                                    backfill text,
                                    transformname character varying(200),
                                    ispreview smallint,
                                    disabled smallint
);


ALTER TABLE public.t_transform OWNER TO postgres;

--
-- Name: COLUMN t_transform.sourceentity; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.sourceentity IS '源实体';


--
-- Name: COLUMN t_transform.targetentity; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.targetentity IS '目标实体';


--
-- Name: COLUMN t_transform.fieldmapping; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.fieldmapping IS '字段映射';


--
-- Name: COLUMN t_transform.backfill; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.backfill IS '字段回填';


--
-- Name: COLUMN t_transform.transformname; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.transformname IS '转化名称';


--
-- Name: COLUMN t_transform.ispreview; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.ispreview IS '预览模式';


--
-- Name: COLUMN t_transform.disabled; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_transform.disabled IS '是否禁用';


--
-- Name: t_transform_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_transform_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_transform_autoid_seq OWNER TO postgres;

--
-- Name: t_transform_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_transform_autoid_seq OWNED BY public.t_transform.autoid;


--
-- Name: t_trigger_config; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_trigger_config (
                                         autoid bigint NOT NULL,
                                         triggerconfigid character(40) NOT NULL,
                                         name character varying(200),
                                         entitycode bigint,
                                         whennum bigint,
                                         whencron character varying(200),
                                         actiontype smallint,
                                         actionfilter text,
                                         actioncontent text,
                                         priority bigint,
                                         isdisabled smallint,
                                         isdeleted smallint DEFAULT '0'::smallint,
                                         modifiedby character(40),
                                         modifiedon timestamp with time zone,
                                         createdby character(40) NOT NULL,
                                         createdon timestamp with time zone NOT NULL
);


ALTER TABLE public.t_trigger_config OWNER TO postgres;

--
-- Name: t_trigger_config_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_trigger_config_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_trigger_config_autoid_seq OWNER TO postgres;

--
-- Name: t_trigger_config_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_trigger_config_autoid_seq OWNED BY public.t_trigger_config.autoid;


--
-- Name: t_trigger_log; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_trigger_log (
                                      autoid bigint NOT NULL,
                                      triggerlogid character(40) NOT NULL,
                                      createdon timestamp with time zone NOT NULL,
                                      createdby character(40) NOT NULL,
                                      modifiedon timestamp with time zone,
                                      modifiedby character(40),
                                      isdeleted smallint DEFAULT '0'::smallint,
                                      actiontype smallint,
                                      triggerreason character varying(200),
                                      recordid character varying(200),
                                      executeflag smallint,
                                      triggerconfigid character(40),
                                      errorlog text
);


ALTER TABLE public.t_trigger_log OWNER TO postgres;

--
-- Name: t_trigger_log_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_trigger_log_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_trigger_log_autoid_seq OWNER TO postgres;

--
-- Name: t_trigger_log_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_trigger_log_autoid_seq OWNED BY public.t_trigger_log.autoid;


--
-- Name: t_user; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_user (
                               autoid bigint NOT NULL,
                               userid character(40) NOT NULL,
                               createdon timestamp with time zone NOT NULL,
                               createdby character(40) NOT NULL,
                               owneruser character(40) NOT NULL,
                               ownerdepartment character(40) NOT NULL,
                               modifiedon timestamp with time zone,
                               modifiedby character(40),
                               isdeleted smallint DEFAULT '0'::smallint,
                               departmentid character(40),
                               username character varying(190),
                               loginpwd character varying(300),
                               loginname character varying(190),
                               jobtitle smallint,
                               disabled smallint,
                               mobilephone character varying(200),
                               email character varying(200),
                               avatar text,
                               wxworkuserid character varying(200),
                               dingtalkuserid character varying(200),
                               wechatopenid character varying(200),
                               displayorder bigint
);


ALTER TABLE public.t_user OWNER TO postgres;

--
-- Name: COLUMN t_user.wxworkuserid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_user.wxworkuserid IS '企业微信用户ID';


--
-- Name: COLUMN t_user.dingtalkuserid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_user.dingtalkuserid IS '钉钉用户ID';


--
-- Name: COLUMN t_user.wechatopenid; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_user.wechatopenid IS 'openId';


--
-- Name: COLUMN t_user.displayorder; Type: COMMENT; Schema: public; Owner: postgres
--

COMMENT ON COLUMN public.t_user.displayorder IS '排序';


--
-- Name: t_user_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_user_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_user_autoid_seq OWNER TO postgres;

--
-- Name: t_user_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_user_autoid_seq OWNED BY public.t_user.autoid;


--
-- Name: t_yanshishiti; Type: TABLE; Schema: public; Owner: postgres
--

CREATE TABLE public.t_yanshishiti (
                                      autoid bigint NOT NULL,
                                      yanshishitiid character(40) NOT NULL,
                                      createdon timestamp with time zone NOT NULL,
                                      createdby character(40) NOT NULL,
                                      owneruser character(40) NOT NULL,
                                      ownerdepartment character(40) NOT NULL,
                                      modifiedon timestamp with time zone,
                                      modifiedby character(40),
                                      isdeleted smallint DEFAULT '0'::smallint,
                                      c_mingcheng character varying(200),
                                      c_shuliang bigint,
                                      c_jine numeric(18,6),
                                      c_shijian date,
                                      c_beizhu text
);


ALTER TABLE public.t_yanshishiti OWNER TO postgres;

--
-- Name: t_yanshishiti_autoid_seq; Type: SEQUENCE; Schema: public; Owner: postgres
--

CREATE SEQUENCE public.t_yanshishiti_autoid_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.t_yanshishiti_autoid_seq OWNER TO postgres;

--
-- Name: t_yanshishiti_autoid_seq; Type: SEQUENCE OWNED BY; Schema: public; Owner: postgres
--

ALTER SEQUENCE public.t_yanshishiti_autoid_seq OWNED BY public.t_yanshishiti.autoid;


--
-- Name: t_approval_config autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_config ALTER COLUMN autoid SET DEFAULT nextval('public.t_approval_config_autoid_seq'::regclass);


--
-- Name: t_approval_flow autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_flow ALTER COLUMN autoid SET DEFAULT nextval('public.t_approval_flow_autoid_seq'::regclass);


--
-- Name: t_approval_history autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_history ALTER COLUMN autoid SET DEFAULT nextval('public.t_approval_history_autoid_seq'::regclass);


--
-- Name: t_approval_task autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_task ALTER COLUMN autoid SET DEFAULT nextval('public.t_approval_task_autoid_seq'::regclass);


--
-- Name: t_attachment autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_attachment ALTER COLUMN autoid SET DEFAULT nextval('public.t_attachment_autoid_seq'::regclass);


--
-- Name: t_backup_database autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_backup_database ALTER COLUMN autoid SET DEFAULT nextval('public.t_backup_database_autoid_seq'::regclass);


--
-- Name: t_chart autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_chart ALTER COLUMN autoid SET DEFAULT nextval('public.t_chart_autoid_seq'::regclass);


--
-- Name: t_data_list_view autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_data_list_view ALTER COLUMN autoid SET DEFAULT nextval('public.t_data_list_view_autoid_seq'::regclass);


--
-- Name: t_department autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_department ALTER COLUMN autoid SET DEFAULT nextval('public.t_department_autoid_seq'::regclass);


--
-- Name: t_external_form autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_external_form ALTER COLUMN autoid SET DEFAULT nextval('public.t_external_form_autoid_seq'::regclass);


--
-- Name: t_follow_up autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_follow_up ALTER COLUMN autoid SET DEFAULT nextval('public.t_follow_up_autoid_seq'::regclass);


--
-- Name: t_form_layout autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_form_layout ALTER COLUMN autoid SET DEFAULT nextval('public.t_form_layout_autoid_seq'::regclass);


--
-- Name: t_layout_config autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_layout_config ALTER COLUMN autoid SET DEFAULT nextval('public.t_layout_config_autoid_seq'::regclass);


--
-- Name: t_login_log autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_login_log ALTER COLUMN autoid SET DEFAULT nextval('public.t_login_log_autoid_seq'::regclass);


--
-- Name: t_meta_api autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_api ALTER COLUMN autoid SET DEFAULT nextval('public.t_meta_api_autoid_seq'::regclass);


--
-- Name: t_meta_entity autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_entity ALTER COLUMN autoid SET DEFAULT nextval('public.t_meta_entity_autoid_seq'::regclass);


--
-- Name: t_meta_field autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_field ALTER COLUMN autoid SET DEFAULT nextval('public.t_meta_field_autoid_seq'::regclass);


--
-- Name: t_notification autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_notification ALTER COLUMN autoid SET DEFAULT nextval('public.t_notification_autoid_seq'::regclass);


--
-- Name: t_option_item autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_option_item ALTER COLUMN autoid SET DEFAULT nextval('public.t_option_item_autoid_seq'::regclass);


--
-- Name: t_recycle_bin autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_recycle_bin ALTER COLUMN autoid SET DEFAULT nextval('public.t_recycle_bin_autoid_seq'::regclass);


--
-- Name: t_reference_cache autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_reference_cache ALTER COLUMN autoid SET DEFAULT nextval('public.t_reference_cache_autoid_seq'::regclass);


--
-- Name: t_reference_list_map autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_reference_list_map ALTER COLUMN autoid SET DEFAULT nextval('public.t_reference_list_map_autoid_seq'::regclass);


--
-- Name: t_report_config autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_report_config ALTER COLUMN autoid SET DEFAULT nextval('public.t_report_config_autoid_seq'::regclass);


--
-- Name: t_revision_history autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_revision_history ALTER COLUMN autoid SET DEFAULT nextval('public.t_revision_history_autoid_seq'::regclass);


--
-- Name: t_role autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_role ALTER COLUMN autoid SET DEFAULT nextval('public.t_role_autoid_seq'::regclass);


--
-- Name: t_router_menu autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_router_menu ALTER COLUMN autoid SET DEFAULT nextval('public.t_router_menu_autoid_seq'::regclass);


--
-- Name: t_share_access autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_share_access ALTER COLUMN autoid SET DEFAULT nextval('public.t_share_access_autoid_seq'::regclass);


--
-- Name: t_status_item autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_status_item ALTER COLUMN autoid SET DEFAULT nextval('public.t_status_item_autoid_seq'::regclass);


--
-- Name: t_system_setting autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_system_setting ALTER COLUMN autoid SET DEFAULT nextval('public.t_system_setting_autoid_seq'::regclass);


--
-- Name: t_tag_item autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_tag_item ALTER COLUMN autoid SET DEFAULT nextval('public.t_tag_item_autoid_seq'::regclass);


--
-- Name: t_team autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_team ALTER COLUMN autoid SET DEFAULT nextval('public.t_team_autoid_seq'::regclass);


--
-- Name: t_todo_task autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_todo_task ALTER COLUMN autoid SET DEFAULT nextval('public.t_todo_task_autoid_seq'::regclass);


--
-- Name: t_transform autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_transform ALTER COLUMN autoid SET DEFAULT nextval('public.t_transform_autoid_seq'::regclass);


--
-- Name: t_trigger_config autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_trigger_config ALTER COLUMN autoid SET DEFAULT nextval('public.t_trigger_config_autoid_seq'::regclass);


--
-- Name: t_trigger_log autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_trigger_log ALTER COLUMN autoid SET DEFAULT nextval('public.t_trigger_log_autoid_seq'::regclass);


--
-- Name: t_user autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_user ALTER COLUMN autoid SET DEFAULT nextval('public.t_user_autoid_seq'::regclass);


--
-- Name: t_yanshishiti autoid; Type: DEFAULT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_yanshishiti ALTER COLUMN autoid SET DEFAULT nextval('public.t_yanshishiti_autoid_seq'::regclass);


INSERT INTO "t_form_layout" VALUES (10, '0000008-5e869540cd5542518bc5238d21936d9c', '2023-10-10 15:35:19+08', '0000021-00000000000000000000000000000001', '2023-10-10 15:37:03+08', '0000021-00000000000000000000000000000001', '默认表单布局', 24, '{"widgetList":[{"key":84597,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"teamName","keyNameEnabled":false,"keyName":"","label":"团队名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input92535"}],"options":{"name":"gridCol58149","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-58149"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"principalId","keyNameEnabled":false,"keyName":"","label":"负责人","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","newTest":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"id":"reference41242"}],"options":{"name":"gridCol99681","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-99681"}],"options":{"name":"grid77267","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid77267"},{"key":68666,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"radio","icon":"radio-field","formItemFlag":true,"options":{"name":"disabled","keyNameEnabled":false,"keyName":"","label":"是否禁用","labelAlign":"","defaultValue":null,"columnWidth":"200px","size":"","displayStyle":"inline","buttonStyle":false,"border":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"是","displayOrder":1},{"value":0,"label":"否","displayOrder":2},{"value":-1,"label":"未指定","displayOrder":3}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"radio61214"}],"options":{"name":"gridCol104285","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-104285"}],"options":{"name":"grid91392","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid91392"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');
INSERT INTO "t_form_layout" VALUES (11, '0000008-8c49a51e848f4421b24d86ed29f6db10', '2023-10-12 13:32:22+08', '0000021-00000000000000000000000000000001', '2023-10-17 11:35:36+08', '0000021-00000000000000000000000000000001', '默认表单布局', 21, '{"widgetList":[{"key":46819,"type":"card","category":"container","icon":"card","widgetList":[{"key":47123,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"userName","keyNameEnabled":false,"keyName":"","label":"用户名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input79235"}],"options":{"name":"gridCol106875","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-106875"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"departmentId","keyNameEnabled":false,"keyName":"","label":"部门","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","newTest":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"id":"reference45747"}],"options":{"name":"gridCol75819","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-75819"}],"options":{"name":"grid29062","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid29062"},{"type":"grid","alias":"column-4-grid","category":"container","icon":"column-4-grid","commonFlag":true,"cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"select","icon":"select-field","formItemFlag":true,"options":{"name":"jobTitle","keyNameEnabled":false,"keyName":"","label":"职务","labelAlign":"","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"clearable":true,"filterable":false,"allowCreate":false,"remote":false,"automaticDropdown":false,"multiple":false,"multipleLimit":0,"collapseTags":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":4,"label":"总监","displayOrder":1},{"value":2,"label":"主管","displayOrder":2},{"value":3,"label":"经理","displayOrder":3},{"value":5,"label":"部长","displayOrder":4},{"value":1,"label":"员工","displayOrder":5},{"value":6,"label":"劳动人民","displayOrder":6}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onRemoteQuery":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"select9932"}],"options":{"name":"gridCol83947","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-83947"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"radio","icon":"radio-field","formItemFlag":true,"options":{"name":"disabled","keyNameEnabled":false,"keyName":"","label":"是否禁用","labelAlign":"","defaultValue":null,"columnWidth":"200px","size":"","displayStyle":"inline","buttonStyle":false,"border":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":true,"label":"是"},{"value":false,"label":"否"},{"value":null,"label":"未指定"}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"radio62949"}],"options":{"name":"gridCol90266","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-90266"}],"options":{"name":"grid46372","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid46372"},{"type":"grid","alias":"column-4-grid","category":"container","icon":"column-4-grid","commonFlag":true,"cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"mobilePhone","keyNameEnabled":false,"keyName":"","label":"手机号","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input83069"}],"options":{"name":"gridCol52778","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-52778"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"email","keyNameEnabled":false,"keyName":"","label":"邮箱","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input59625"}],"options":{"name":"gridCol75629","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-75629"}],"options":{"name":"grid16200","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid16200"},{"type":"grid","alias":"column-4-grid","category":"container","icon":"column-4-grid","commonFlag":true,"cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"loginName","keyNameEnabled":false,"keyName":"","label":"登录账号名","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input16244"}],"options":{"name":"gridCol46331","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-46331"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"loginPwd","keyNameEnabled":false,"keyName":"","label":"登录密码","labelAlign":"","type":"password","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":true,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input59749"}],"options":{"name":"gridCol46446","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-46446"}],"options":{"name":"grid20245","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid20245"},{"key":64151,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"picture-upload","icon":"picture-upload-field","formItemFlag":true,"options":{"name":"avatar","keyNameEnabled":false,"keyName":"","label":"头像","labelAlign":"","labelWidth":null,"labelHidden":false,"columnWidth":"200px","disabled":false,"hidden":false,"required":false,"requiredHint":"","customRule":"","customRuleHint":"","uploadURL":"DSV[''uploadServer''] + ''/picture/upload''","uploadTip":"","withCredentials":true,"multipleSelect":false,"showFileList":true,"limit":1,"fileMaxSize":50,"fileTypes":["jpg","jpeg","png"],"customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onBeforeUpload":"","onUploadSuccess":"","onUploadError":"","onFileRemove":"","onValidate":""},"nameReadonly":true,"id":"pictureupload68035"}],"options":{"name":"gridCol109461","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-109461"}],"options":{"name":"grid57423","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid57423"}],"options":{"name":"card23310","label":"基本信息","hidden":false,"folded":false,"showFold":true,"cardWidth":"100%","shadow":"never","customClass":[]},"id":"card23310"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-right-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');
INSERT INTO "t_form_layout" VALUES (20, '0000008-a21947f0125f4edcb75291719a312ac0', '2023-11-02 10:41:10+08', '0000021-00000000000000000000000000000001', '2023-11-02 10:41:10+08', '0000021-00000000000000000000000000000001', '默认表单布局', 1001, '{"widgetList":[{"key":56398,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"mingcheng","keyNameEnabled":false,"keyName":"","label":"名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input55236"}],"options":{"name":"gridCol75221","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-75221"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"number","icon":"number-field","formItemFlag":true,"options":{"name":"shuliang","keyNameEnabled":false,"keyName":"","label":"数量","labelAlign":"","defaultValue":0,"placeholder":"","columnWidth":"200px","size":"","controls":true,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"min":-100000000000,"max":100000000000,"precision":0,"step":1,"controlsPosition":"right","onCreated":"","onMounted":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"number37708"}],"options":{"name":"gridCol14243","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-14243"}],"options":{"name":"grid50745","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid50745"},{"key":56398,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"number","icon":"number-field","formItemFlag":true,"options":{"name":"jine","keyNameEnabled":false,"keyName":"","label":"金额","labelAlign":"","defaultValue":0,"placeholder":"","columnWidth":"200px","size":"","controls":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"min":-100000000000,"max":100000000000,"precision":2,"step":1,"controlsPosition":"right","onCreated":"","onMounted":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"number61401"}],"options":{"name":"gridCol64255","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-64255"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"date","icon":"date-field","formItemFlag":true,"options":{"name":"shijian","keyNameEnabled":false,"keyName":"","label":"时间","labelAlign":"","type":"date","defaultValue":null,"placeholder":"","columnWidth":"200px","size":"","autoFullWidth":true,"labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"editable":false,"format":"YYYY-MM-DD","valueFormat":"YYYY-MM-DD","required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"date35938"}],"options":{"name":"gridCol73264","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-73264"}],"options":{"name":"grid61793","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid61793"},{"key":60127,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"beizhu","keyNameEnabled":false,"keyName":"","label":"备注","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea91142"}],"options":{"name":"gridCol34292","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-34292"}],"options":{"name":"grid42748","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid42748"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');
INSERT INTO "t_form_layout" VALUES (21, '0000008-209e66e953694bd498e977c2e0d9cdfc', '2023-11-01 11:22:38+08', '0000021-00000000000000000000000000000001', '2023-11-01 11:56:52+08', '0000021-00000000000000000000000000000001', '默认表单布局', 54, '{"widgetList":[{"key":70498,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"select","icon":"select-field","formItemFlag":true,"options":{"name":"wayType","keyNameEnabled":false,"keyName":"","label":"跟进方式","labelAlign":"","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"clearable":true,"filterable":false,"allowCreate":false,"remote":false,"automaticDropdown":false,"multiple":false,"multipleLimit":0,"collapseTags":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"微信","displayOrder":1},{"value":2,"label":"电话","displayOrder":2},{"value":3,"label":"面对面","displayOrder":3},{"value":4,"label":"邮件","displayOrder":4}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onRemoteQuery":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"select72488"}],"options":{"name":"gridCol50560","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":[]},"id":"grid-col-50560"}],"options":{"name":"grid87557","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid87557"},{"key":70498,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"content","keyNameEnabled":false,"keyName":"","label":"跟进内容","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea69929"}],"options":{"name":"gridCol75210","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-75210"}],"options":{"name":"grid102744","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid102744"},{"key":70498,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"picture-upload","icon":"picture-upload-field","formItemFlag":true,"options":{"name":"picture","keyNameEnabled":false,"keyName":"","label":"图片","labelAlign":"","labelWidth":null,"labelHidden":false,"columnWidth":"200px","disabled":false,"hidden":false,"required":false,"requiredHint":"","customRule":"","customRuleHint":"","uploadURL":"DSV[''uploadServer''] + ''/picture/upload''","uploadTip":"","withCredentials":true,"multipleSelect":false,"showFileList":true,"limit":3,"fileMaxSize":5,"fileTypes":["jpg","jpeg","png"],"customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onBeforeUpload":"","onUploadSuccess":"","onUploadError":"","onFileRemove":"","onValidate":""},"nameReadonly":true,"id":"pictureupload101125"}],"options":{"name":"gridCol96252","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-96252"}],"options":{"name":"grid62378","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid62378"},{"key":70498,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"file-upload","icon":"file-upload-field","formItemFlag":true,"options":{"name":"attachment","keyNameEnabled":false,"keyName":"","label":"附件上传","labelAlign":"","labelWidth":null,"labelHidden":false,"columnWidth":"200px","disabled":false,"hidden":false,"required":false,"requiredHint":"","customRule":"","customRuleHint":"","uploadURL":"DSV[''uploadServer''] + ''/file/upload''","uploadTip":"","withCredentials":true,"multipleSelect":false,"showFileList":true,"limit":3,"fileMaxSize":5,"fileTypes":["doc","docx","xls","xlsx"],"customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onBeforeUpload":"","onUploadSuccess":"","onUploadError":"","onFileRemove":"","onValidate":""},"nameReadonly":true,"id":"fileupload85634"}],"options":{"name":"gridCol83930","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-83930"}],"options":{"name":"grid86828","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid86828"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');
INSERT INTO "t_form_layout" VALUES (22, '0000008-74c86b125cd146c3b6cfef80d3d2b193', '2023-11-01 11:23:12+08', '0000021-00000000000000000000000000000001', '2023-11-01 11:59:17+08', '0000021-00000000000000000000000000000001', '默认表单布局', 55, '{"widgetList":[{"key":66893,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"date","icon":"date-field","formItemFlag":true,"options":{"name":"todoDate","keyNameEnabled":false,"keyName":"","label":"待办时间","labelAlign":"","type":"date","defaultValue":null,"placeholder":"","columnWidth":"200px","size":"","autoFullWidth":true,"labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"editable":false,"format":"YYYY-MM-DD","valueFormat":"YYYY-MM-DD","required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"date50461"}],"options":{"name":"gridCol65324","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-65324"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"check-tag","icon":"check-tag-field","formItemFlag":true,"options":{"name":"remindType","keyNameEnabled":false,"keyName":"","label":"提醒方式","labelAlign":"","defaultValue":null,"columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"通知","displayOrder":1},{"value":2,"label":"短信","displayOrder":2},{"value":3,"label":"邮件","displayOrder":3}],"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"checktag111215"}],"options":{"name":"gridCol42047","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-42047"}],"options":{"name":"grid46255","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid46255"},{"key":16741,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"todoItem","keyNameEnabled":false,"keyName":"","label":"待办事项","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea83445"}],"options":{"name":"gridCol49822","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-49822"}],"options":{"name":"grid71358","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid71358"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');
INSERT INTO "t_form_layout" VALUES (23, '0000008-e427812a303a44e081cf7150148fc791', '2023-10-12 14:16:05+08', '0000021-00000000000000000000000000000001', '2023-12-04 11:56:03+08', '0000021-00000000000000000000000000000001', '默认表单布局', 22, '{"widgetList":[{"key":40463,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"departmentName","keyNameEnabled":false,"keyName":"","label":"部门名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input99603"}],"options":{"name":"gridCol94789","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-94789"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"parentDepartmentId","keyNameEnabled":false,"keyName":"","label":"上级部门","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","newTest":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"id":"reference28286"}],"options":{"name":"gridCol20275","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-20275"}],"options":{"name":"grid91283","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid91283"},{"key":52901,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"departmentOwnerUser","keyNameEnabled":false,"keyName":"","label":"部门负责人","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":false,"requiredHint":"","validation":"","validationHint":"","newTest":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"id":"reference95876"}],"options":{"name":"gridCol79602","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-79602"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[],"options":{"name":"gridCol73374","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-73374"}],"options":{"name":"grid72233","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid72233"},{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"description","keyNameEnabled":false,"keyName":"","label":"部门说明","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea89661"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');



-- ----------------------------
-- Records of t_layout_config
-- ----------------------------
INSERT INTO "t_layout_config" VALUES (77, '0000015-81bd74e840ec461993b8365e66a8d42e', '默认导航', NULL, '[{"name":"演示实体","type":1,"entityCode":1001,"outLink":"","guid":"8e66d8d6937040d89dc30b18942d7dfe","parentGuid":"","isOpeneds":false,"useIcon":"","entityName":"Yanshishiti"}]', 'NAV', 'ALL', '2023-11-02 10:05:32+08', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-02 10:05:32+08', '0000021-00000000000000000000000000000001', 0, NULL);
INSERT INTO "t_layout_config" VALUES (80, '0000015-2492dd9cd34a48209d7c52e920991d79', NULL, 54, '[{"isUpdatable":true,"fieldName":"wayType","isNameField":false,"fieldLabel":"跟进方式","isNullable":true,"isCreatable":true,"fieldType":"Option","columnSort":""},{"columnWidth":480,"columnSort":"","columnAliasName":"","isUpdatable":true,"fieldName":"content","isNameField":true,"fieldLabel":"跟进内容","isNullable":false,"isCreatable":true,"fieldType":"TextArea","columnEditInx":1},{"columnWidth":240,"columnSort":"","columnAliasName":"","isUpdatable":true,"fieldName":"picture","isNameField":false,"fieldLabel":"图片","isNullable":true,"isCreatable":true,"fieldType":"Picture","columnEditInx":2},{"isUpdatable":false,"fieldName":"createdOn","isNameField":false,"fieldLabel":"创建时间","isNullable":false,"isCreatable":false,"fieldType":"DateTime","columnSort":""}]', 'LIST', 'ALL', '2023-11-16 17:22:19+08', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-16 17:25:30+08', '0000021-00000000000000000000000000000001', 0, NULL);
INSERT INTO "t_layout_config" VALUES (81, '0000015-c851159e202b421f8e0d676231f9ee4d', NULL, 55, '[{"isUpdatable":true,"fieldName":"remindType","isNameField":false,"fieldLabel":"提醒方式","isNullable":true,"isCreatable":true,"fieldType":"Tag","columnSort":""},{"columnWidth":500,"columnSort":"","columnAliasName":"","isUpdatable":true,"fieldName":"todoItem","isNameField":false,"fieldLabel":"待办事项","isNullable":false,"isCreatable":true,"fieldType":"TextArea","columnEditInx":1},{"columnWidth":220,"columnSort":"","columnAliasName":"","isUpdatable":true,"fieldName":"todoDate","isNameField":false,"fieldLabel":"待办时间","isNullable":false,"isCreatable":true,"fieldType":"Date","columnEditInx":2},{"isUpdatable":false,"fieldName":"createdOn","isNameField":false,"fieldLabel":"创建时间","isNullable":false,"isCreatable":false,"fieldType":"DateTime","columnSort":""}]', 'LIST', 'ALL', '2023-11-16 17:22:42+08', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-16 17:26:30+08', '0000021-00000000000000000000000000000001', 0, NULL);


-- ----------------------------
-- Records of t_meta_entity
-- ----------------------------
INSERT INTO "t_meta_entity" VALUES (5, '0000001-94b75b5055d84b3b875e7bdf17b3fc15', 'OptionItem', '单选项', 't_option_item', 3, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (41, '0000001-969db3a619374241a6a5204567c5d225', 'Department', '部门', 't_department', 22, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (42, '0000001-da4c40fd5bf2442e8876ca2bf9325bb5', 'User', '用户', 't_user', 21, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (63, '0000001-b55cefdc36be478fb8c55bfc74497b18', 'TagItem', '多选项', 't_tag_item', 4, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (64, '0000001-d7e075a6db5e49678e9d7e19586227be', 'ReferenceListMap', '多对多中间表', 't_reference_list_map', 5, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (66, '0000001-dcd3e497a01a4c6cb6963846fa18915f', 'FormLayout', '表单布局', 't_form_layout', 8, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (67, '0000001-dc36c2270f7d4ccf92977829d6bf8ccf', 'ReferenceCache', '名称字段缓存', 't_reference_cache', 6, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (70, '0000001-aa7da05abfc74b83927dabddebd2d372', 'DataListView', '数据列表视图', 't_data_list_view', 9, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (74, '0000001-14e80397cc484d688db8527e9818c8c7', 'Role', '权限角色', 't_role', 23, 0, NULL, 0, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (79, '0000001-c738db91bca94ed9b5bc9584aa08d9dc', 'SystemSetting', '系统参数', 't_system_setting', 7, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (82, '0000001-20038000d906442bab8aceed1de1e865', 'RouterMenu', '系统导航菜单', 't_router_menu', 10, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (85, '0000001-292e4fe491194142a51435adbff06efd', 'ApprovalConfig', '审批配置', 't_approval_config', 30, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (86, '0000001-abe9b411152949e9b8fe21cb7f133977', 'ApprovalFlow', '审批流程', 't_approval_flow', 31, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (87, '0000001-16f13af6de3343cba7d3c894ed70ab3b', 'ApprovalHistory', '审批历史', 't_approval_history', 32, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (88, '0000001-dcae3ebbc5fb467a89ce915f26462325', 'ApprovalTask', '审批任务', 't_approval_task', 33, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (91, '0000001-d653eaf82cff4b0eba2fb0d5d3a65a40', 'ReportConfig', '报表模板', 't_report_config', 45, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (94, '0000001-62813135f59540b09ae24c695ce0c0d4', 'Notification', '消息通知', 't_notification', 47, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (95, '0000001-6a28f709261211eebaa248f3170452ce', 'StatusItem', '状态项', 't_status_item', 12, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (98, '0000001-984d265c2a0411eebaa248f3170452ce', 'Team', '团队', 't_team', 24, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (99, '0000001-9c815f4069d44dedb4ecf079e758731e', 'RecycleBin', '回收站', 't_recycle_bin', 46, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (100, '0000001-f7e7325be7aa45a2865d80c30137d2fc', 'TriggerConfig', '触发器', 't_trigger_config', 48, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (101, '0000001-d8e6f1c297df4e15acf982ed2c5ed4d3', 'RevisionHistory', '修改历史', 't_revision_history', 49, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (104, '0000001-b76dd0a79844407481bc98b2a017bcf3', 'LayoutConfig', '布局设置', 't_layout_config', 15, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (105, '0000001-6be16e778d5e4e78864d161119c9fc60', 'ShareAccess', '共享访问', 't_share_access', 50, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (110, '0000001-6d389bf3be5944278275a15a46e2bdf4', 'MetaApi', 'API管理', 't_meta_api', 51, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (111, '0000001-62825829efe84d6b922a63202d3d6096', 'Chart', '仪表盘', 't_chart', 52, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (141, '0000001-ac3426a76c84413aa663e7a53e6b8799', 'TriggerLog', '触发器日志', 't_trigger_log', 53, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (142, '0000001-9f3ae82b23ec44d08d1a835361d3d59b', 'LoginLog', '登录日志', 't_login_log', 25, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (164, '0000001-0c58d4c7dc65473d81ed5e7622223f18', 'Yanshishiti', '演示实体', 't_yanshishiti', 1001, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (165, '0000001-876020be28a547ad8605c23a51e7e62e', 'TodoTask', '待办', 't_todo_task', 55, 0, NULL, 1, 1, 1, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (166, '0000001-aa2f0787e3e243d2a23179e85bb92110', 'FollowUp', '跟进', 't_follow_up', 54, 0, NULL, 1, 1, 0, 0, 0, NULL, NULL);
INSERT INTO "t_meta_entity" VALUES (167, '0000001-23b41a4c137a4ed3936082f9a1e6c9ae', 'BackupDatabase', '数据库备份', 't_backup_database', 56, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO "t_meta_entity" VALUES (168, '0000001-d39de792c3b6481db772fb4e73e6d77c', 'ExternalForm', '外置表单', 't_external_form', 57, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO "t_meta_entity" VALUES (169, '0000001-49adb18f4c564b5380ca80d7192793b0', 'Transform', '数据转化', 't_transform', 58, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO "t_meta_entity" VALUES (170, '0000001-da4df4b35c5d40b5a2f0a7f0d8b711b6', 'Attachment', '附件', 't_attachment', 59, 0, NULL, 1, 1, 0, 0, 0, '', NULL);


-- ----------------------------
-- Records of t_meta_field
-- ----------------------------
INSERT INTO "t_meta_field" VALUES (3, '0000002-10e0b126bbe241dba6706d6c35a2a733', 3, 'optionItemId', 'id主键', 'optionItemId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (4, '0000002-b8926e33ee6449bfb23c0c49fdced16e', 3, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (5, '0000002-e7daf427a4764c178948a658c6c2ce89', 3, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (6, '0000002-4c95f26acfff490e9ca8ac81029560c6', 3, 'value', '选项值', 'value', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (7, '0000002-87648cb551264d7eb13de38758563129', 3, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (8, '0000002-08a2dbe9605c4714bffea1eee92617b8', 3, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (99, '0000002-5dbd6f5fae8042e89fdee04e3d16ec74', 22, 'departmentId', '部门Id主键', 'departmentId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (100, '0000002-95b6449e2d6046f696ce820d57a4af15', 22, 'parentDepartmentId', '上级部门', 'parentDepartmentId', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'Department,', '[{"entityName":"Department","fieldList":["parentDepartmentId","departmentName"]}]', '{"searchDialogWidth":520}', NULL);
INSERT INTO "t_meta_field" VALUES (101, '0000002-81fad5455d484c5c98195efddd9873f0', 22, 'departmentName', '部门名称', 'departmentName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (102, '0000002-1d7b3217965740dd8c1dc02c42ac5c77', 21, 'userId', '用户Id主键', 'userId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (103, '0000002-13250634eeb747d3bbf38521ef81a02f', 21, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (104, '0000002-21dd1ebe60ba44a6a5979ad8389d44db', 21, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (105, '0000002-fdb3e8f617c24d8ab777ec62160cb15a', 21, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (106, '0000002-f6c5afa38f3a45bf929d0ad61ebdb8ba', 21, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (107, '0000002-e478114b892f4ec98c837999d0bd34d0', 21, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (108, '0000002-752fd630ebec4bc3ae78b55870af63da', 21, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (109, '0000002-7513d702731b4931942ad493cc5b2a65', 21, 'departmentId', '部门', 'departmentId', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'Department,', '[{"entityName":"Department","fieldList":["departmentName","parentDepartmentId"]}]', '{"searchDialogWidth":510}', NULL);
INSERT INTO "t_meta_field" VALUES (110, '0000002-f2cb605fe6d6436592b96a48ecff5cea', 21, 'userName', '用户名称', 'userName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{"minLength":2,"maxLength":15}', NULL);
INSERT INTO "t_meta_field" VALUES (140, '0000002-a2784238ef4b485f83fc127f4ce6f632', 21, 'loginPwd', '登录密码', 'loginPwd', 'Password', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":6,"maxLength":30}', NULL);
INSERT INTO "t_meta_field" VALUES (141, '0000002-b6d5956369bd4ff49665fde70193721e', 21, 'loginName', '登录账号名', 'loginName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":1,"maxLength":30,"validators":["letterStartNumberIncluded"]}', NULL);
INSERT INTO "t_meta_field" VALUES (247, '0000002-d1426705eec949f8834dd529d50ee9f4', 4, 'tagItemId', 'id主键', 'tagItemId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (248, '0000002-d272ba54c3024273a3895b8e5e3e431e', 4, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (250, '0000002-b858519aac5046f3aa920c7affd9a5e2', 4, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 0, 0, 1, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (251, '0000002-a7520280b2ff48c18248f9cacf956e0c', 4, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 0, 0, 1, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (252, '0000002-ffd3f0af6385412cbcc0e599ad86d08d', 4, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 0, 1, 0, 0, 1, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (276, '0000002-8506e8bd1f9f44de8cddfb66a937bfc7', 5, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (277, '0000002-f1de92f4a8bc4b3691ec57c3fd7b25b6', 5, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (278, '0000002-4ba0343384e14796bf1c36e1fb78d83d', 5, 'objectId', '记录Id', 'objectId', 'PrimaryKey', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (287, '0000002-8307d012d26540fbb32de971186d752a', 5, 'mapId', '主键Id', 'mapId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (288, '0000002-9c18b976a6cc49259abbeb8d82296ea2', 8, 'formLayoutId', '布局Id主键', 'formLayoutId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (289, '0000002-8ee2ae343e41467d8adff215a48fe759', 8, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (290, '0000002-f295392a78724cb491d86ae6f8163a3e', 8, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (291, '0000002-9bb29a7d00a844319d9461257d79144a', 8, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (292, '0000002-91bbe75b348d4da7a00094d5b2e30916', 8, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (295, '0000002-b330a354ff044014b2a17b99de8ce7da', 8, 'layoutName', '布局名称', 'layoutName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (296, '0000002-aed853a096fc4f1b877e0ba7560a7d8e', 8, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (297, '0000002-1c86ce63e89143a892928dfff763c95f', 8, 'layoutJson', '布局Json', 'layoutJson', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (298, '0000002-d75e8fb1c87f430b8cd313a749681e1e', 6, 'cacheId', '缓存Id主键', 'cacheId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (300, '0000002-0dba32430b964cc68b7a0c69ff6e1414', 6, 'referenceId', '实体记录Id', 'referenceId', 'PrimaryKey', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (301, '0000002-3cab622d31be43d68c5001cce0409f77', 6, 'recordLabel', '实体名称值', 'recordLabel', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (325, '0000002-e33e1fc889b64ab598a94258cce5740b', 21, 'jobTitle', '职务', 'jobTitle', 'Option', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (340, '0000002-0d5b8cbdf00e4142838f9c2afb012006', 9, 'dataListViewId', 'id主键', 'dataListViewId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (341, '0000002-410b4109ea5c4068bc5717a02a8189f5', 9, 'entityCode', '实体编码', 'entityCode', 'Integer', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (342, '0000002-3e9a74f67262436fbfe23c7f708388e5', 9, 'viewName', '列表视图名称', 'viewName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (343, '0000002-37b4912ab02544459beebca6be74d02d', 9, 'headerJson', '表头Json', 'headerJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (344, '0000002-fa583966feed4a6aade430bd695d66b4', 9, 'filterJson', '筛选条件Json', 'filterJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (345, '0000002-20c80f782cf743a5ae025cc41adce6ec', 9, 'paginationJson', '分页Json', 'paginationJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (346, '0000002-c2f9937f838e41eb967519d658f215f3', 9, 'sortJson', '排序Json', 'sortJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (384, '0000002-22eca3bc8fba43caa55af51f0bb5cfa9', 23, 'roleId', 'id主键', 'roleId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (385, '0000002-7b6c8dadf43e4bff985832449211e592', 23, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (386, '0000002-ab898840b9f24bc49b0b08b2a0ba8eb9', 23, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (387, '0000002-4dc6107bc6494c2785bccbba62538afe', 23, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (388, '0000002-9f6008ef913b499bbec8f72379168229', 23, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (389, '0000002-e5c745c2590745d18a3d157cf6ff1a19', 23, 'description', '角色说明', 'description', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{}', NULL);
INSERT INTO "t_meta_field" VALUES (390, '0000002-41684e98ac7b4e32bf4ea5ffc536cd34', 21, 'roles', '权限角色', 'roles', 'ReferenceList', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'Role,', '[{"entityName":"Role","fieldList":["roleName","disabled"]}]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (391, '0000002-514f01a18668485c87c1bb61d0f61c78', 23, 'roleName', '角色名称', 'roleName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{}', NULL);
INSERT INTO "t_meta_field" VALUES (392, '0000002-84801abecdee4232a5f98b14f20d467b', 21, 'disabled', '是否禁用', 'disabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (393, '0000002-7f1f2a1961fc4af19cbe492accd5a73b', 23, 'disabled', '是否禁用', 'disabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{}', NULL);
INSERT INTO "t_meta_field" VALUES (394, '0000002-87113e1cedfc42da89ae92652495dee6', 23, 'rightJson', '权限明细', 'rightJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (418, '0000002-612ac4ef5f7a4c67a37d3701dda09ada', 7, 'systemSettingId', 'id主键', 'systemSettingId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (419, '0000002-eae1e10bbcca4300ad1daa67e115163c', 7, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (420, '0000002-3ab22df2ae0f43eba9942cfaac51d60d', 7, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (421, '0000002-bb1ec0801e1f434295d13496f152a24f', 7, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (422, '0000002-e0b22ade875f4b989de9a4c010e7c652', 7, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (423, '0000002-027f9c3161484b4eb49dc0abe66563db', 7, 'settingName', '参数名', 'settingName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (424, '0000002-8ffcba44c63047a78216c7f07bbb724b', 7, 'settingValue', '参数值', 'settingValue', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (425, '0000002-5c87644ea3804ed5a036209b4338b120', 7, 'defaultValue', '参数默认值', 'defaultValue', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (438, '0000002-3a03545e162f4c38a1940df3025ba87d', 5, 'toId', '被引用记录Id', 'toId', 'PrimaryKey', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (439, '0000002-c30ed9da51914472875f58dd3c70ffa6', 9, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (440, '0000002-9d9e1772f2aa410881a76f28c4885224', 9, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (441, '0000002-e4caadcacbc9466b8b23cc9eac69e030', 9, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (442, '0000002-614dc77ccc8447a0a70db3b83a6d54f1', 9, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (443, '0000002-a8a08012a696474f9b0ef1f696659b1d', 22, 'description', '部门说明', 'description', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (450, '0000002-7869d40b9c834bfd8202a124bd6422c2', 9, 'presetFilter', '内置筛选条件', 'presetFilter', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (451, '0000002-a00ec4d314fe40dcb1855e0ed5d230f8', 10, 'routerMenuId', 'id主键', 'routerMenuId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (452, '0000002-9a54a698a20646948a5bb5dddc6d6434', 10, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (453, '0000002-3a302e9a10264be0b6aea8bfb225d8dd', 10, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (454, '0000002-82b08f7f52624724a8eb648d5ddc9311', 10, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (455, '0000002-bee6df672ab84000b5a4732ed30ea037', 10, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (456, '0000002-7b3d5bef72a04e1aa0843f0ea4dd00b5', 10, 'menuJson', '菜单Json', 'menuJson', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (465, '0000002-f88728b7bfa546efb03d54bbf17e11d5', 30, 'approvalConfigId', '流程配置id', 'approvalConfigId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (466, '0000002-b6d1cddd628b4eb695fa18cf61bb2387', 30, 'approvalFlowId', '最新的流程定义id', 'approvalFlowId', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'ApprovalFlow,', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (467, '0000002-1ada0d1790bc4764af60493064f93b9d', 30, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (468, '0000002-834cd858ab664beaa3e66e644e325e67', 30, 'flowName', '流程名称', 'flowName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (469, '0000002-bb254b9615ed4ad5ab07dff956af1c08', 30, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{}', NULL);
INSERT INTO "t_meta_field" VALUES (471, '0000002-1987a3b3f6ca4f1f92109dc2f6c24769', 30, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (472, '0000002-589ca44c4147436eb83918eef3c8e0fc', 30, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (487, '0000002-e05ebde79a8345e09147265b248da2d9', 45, 'reportConfigId', 'id主键', 'reportConfigId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (488, '0000002-98ec134468d948ada7e5e89f72a3bf1d', 45, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (489, '0000002-361839e052fb46ccb1e3ceb4343d85f1', 45, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (490, '0000002-acfb53e4aac74ddebc6da719d3cf20a7', 45, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (491, '0000002-c654895a0f1a42edb458b99375e9ad57', 45, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (492, '0000002-74eb35f3edad4777ac9d7a677231a928', 45, 'reportName', '模板名称', 'reportName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (493, '0000002-74968787c77043fa8def7e999d587160', 45, 'reportJson', '报表json', 'reportJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (494, '0000002-0bddb8116e34442c96c8c6864f917001', 45, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (495, '0000002-33c97316ca7748618353efaba7f9b3f2', 31, 'approvalFlowId', '流程定义id', 'approvalFlowId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (496, '0000002-e22622789ef4419081ed490cd2a18fcd', 31, 'approvalConfigId', '审批流程id', 'approvalConfigId', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 0, 'ApprovalConfig,', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (497, '0000002-b61127049d4243918c8080c8ebaa87ee', 31, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (498, '0000002-bdf5e13054fe40879aeb0ca1b5f82b77', 31, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (499, '0000002-edd7ce1e143049d19444d22d740be8d0', 31, 'flowDefinition', '流程定义json', 'flowDefinition', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (500, '0000002-5e22681be564497ab56518a03f9321c0', 32, 'approvalHistoryId', '流程任务id', 'approvalHistoryId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (501, '0000002-2f8440d56e7649638e88c388c45cba12', 32, 'approvalTaskId', '审批流程id', 'approvalTaskId', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 0, 'ApprovalTask,', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (502, '0000002-b67a35a30dc34c938be2bccb12e58301', 32, 'approver', '审批人', 'approver', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'User,', '[{"entityName":"User","fieldList":["userName","disabled"]}]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (503, '0000002-d990c4f0efd049df8c44d32ba8700f5c', 32, 'approvalOn', '审批时间', 'approvalOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (504, '0000002-a91989c996b643d28f328aeb384f927a', 32, 'remark', '批注', 'remark', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (505, '0000002-105a7b3925f448e9b97cd507fe5aaa7f', 32, 'isBacked', '是否驳回', 'isBacked', 'Boolean', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (506, '0000002-e4e10ef5aca249f99a1dd1f6408353f0', 32, 'attrMore', '扩展属性 (JSON Map)', 'attrMore', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (507, '0000002-04f7e43f36df42999c02ff5c1e35967a', 33, 'approvalTaskId', '流程任务id', 'approvalTaskId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (508, '0000002-26ccd26c837044209f59dcccd0ff85b3', 33, 'approvalFlowId', '审批流程id', 'approvalFlowId', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'ApprovalFlow,', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (509, '0000002-bef377af681c4618a257918873dc63a6', 33, 'approver', '当前审批人', 'approver', 'ReferenceList', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'User,', '[{"entityName":"User","fieldList":["userName","disabled"]}]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (510, '0000002-6c487c0164ed4a2eb84cc75914fefb83', 33, 'approvalOn', '审批时间', 'approvalOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (511, '0000002-63c7a920cc2d439eb37bac41f8f70020', 33, 'stepName', '步骤名称', 'stepName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (512, '0000002-c430e50a7f7c451082425f8895a09ba1', 33, 'remark', '批注', 'remark', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (515, '0000002-44359e6718ad451face1f64c3d89121f', 33, 'attrMore', '扩展属性 (JSON Map)', 'attrMore', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (516, '0000002-5a98bbc7476f4adabb7f66027259def6', 33, 'entityId', '关联实体ID', 'entityId', 'AnyReference', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (517, '0000002-63c7a920cc2d439eb37bac41f8f71879', 33, 'currentNode', '步骤节点', 'currentNode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (525, '0000002-1116ee70c29b4a4882266058422bafd8', 30, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (526, '0000002-c2711e4482fc40059ee9a44bc94dd3a7', 30, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (528, '0000002-e22622789ef4419081ed490cd2a18fce', 33, 'approvalConfigId', '审批流程id', 'approvalConfigId', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'ApprovalConfig,', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (529, '0000002-1ada0d1790bc4764af60493064f83b9d', 30, 'runningTotal', '运行中的流程统计', 'runningTotal', 'Integer', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (530, '0000002-1ada0d1790bc4adcaf60493064f83b9d', 30, 'completeTotal', '结束的流程统计', 'completeTotal', 'Integer', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (540, '0000002-63c7a920cc2d439eb37bac41f8f700er', 32, 'stepName', '步骤名称', 'stepName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (541, '0000002-63c7a920cc2d439eb37bac41f8f71456', 33, 'signType', '审核类型', 'signType', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (544, '0000002-63c7aabc456d439eb37bac41f8f71456', 32, 'nodeType', '节点类型', 'nodeType', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (550, '0000002-64e83f71e4484933aa0e68e97a931c98', 45, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (551, '0000002-16236335251211eea2c048f3170452ce', 3, 'systemFlag', '系统选项', 'systemFlag', 'Integer', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (554, '0000002-e2ea9922a18f4ae5a020b2013e77f4ed', 47, 'notificationId', 'id主键', 'notificationId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (555, '0000002-77ad542b6e41483782a7095d39799a92', 47, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (556, '0000002-06c1878ca4274e199702029f88a9828f', 47, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (557, '0000002-66fc1621e938492ba25b665ad2a852e9', 47, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (558, '0000002-911f6907dc16477c82f4f78fe7be9d84', 47, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (559, '0000002-703aa13ea6c8447e8fdb594b85974d04', 47, 'toUser', '接收人', 'toUser', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (560, '0000002-12873f367c2344dbb8ff202864eb4d6f', 47, 'fromUser', '发送人', 'fromUser', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 0, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (561, '0000002-5b430267430b4970be44486ae33a4b5f', 47, 'unread', '是否未读', 'unread', 'Boolean', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (562, '0000002-705e8e1125e649af9fe485d05b48c4bc', 47, 'type', '消息分类', 'type', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (563, '0000002-5284394274be4a7cb6c84c4eb1f4b640', 47, 'relatedRecord', '相关记录', 'relatedRecord', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (564, '0000002-03b58fe6261411eebaa248f3170452ce', 12, 'value', '选项值', 'value', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (565, '0000002-120fa79b261411eebaa248f3170452ce', 12, 'statusItemId', 'id主键', 'statusItemId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (566, '0000002-1ce901e3261411eebaa248f3170452ce', 12, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (567, '0000002-28a6bb99261411eebaa248f3170452ce', 12, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (569, '0000002-31ad9b3b261411eebaa248f3170452ce', 12, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO "t_meta_field" VALUES (570, '0000002-68085d983c0e4647afeda219851490ae', 47, 'message', '消息', 'message', 'TextArea', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (575, '0000002-26ccd26c837044209f59dcccdttt85b3', 33, 'approvalStatus', '审核状态', 'approvalStatus', 'Status', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (596, '0000002-2adb702cb6c64724b5e5fd02d450fb16', 32, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (597, '0000002-1d27e791f59148d0a95a6f62358ca0a3', 32, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (598, '0000002-8f5893bcb09e4e76be5ab348090e37ef', 32, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (599, '0000002-76df2889cb8546b6ba41a15755c44bea', 32, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (600, '0000002-a8018bba5cea401fa6edf71e6c1116cf', 33, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (601, '0000002-638ef780e9b446958c55e1a3f763a53f', 33, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (602, '0000002-299b3d187a9049d0836d3a78f8df5a15', 33, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (603, '0000002-e36b5a2bb789411cb41f4b6eec7f73b3', 33, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (604, '0000002-e631c5a8d1be43f1893876bbe2afc447', 33, 'ccTo', '抄送人', 'ccTo', 'ReferenceList', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'User,', '[{"entityName":"User","fieldList":["userName","disabled"]}]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (605, '0000002-299b3d187a9049d0836d3a45f8df5a15', 33, 'approvalUser', '最近审批人', 'approvalUser', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (606, '0000002-4609c0d32a0711eebaa248f3170452ce', 24, 'teamId', '团队Id主键', 'teamId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (608, '0000002-829844ed2a0711eebaa248f3170452ce', 24, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (609, '0000002-8298451b2a0711eebaa248f3170452ce', 24, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (610, '0000002-8298451f2a0711eebaa248f3170452ce', 24, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (611, '0000002-829845082a0711eebaa248f3170452ce', 24, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (612, '0000002-829845182a0711eebaa248f3170452ce', 24, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (613, '0000002-829845202a0711eebaa248f3170452ce', 24, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (614, '0000002-829845222a0711eebaa248f3170452ce', 24, 'disabled', '是否禁用', 'disabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (615, '0000002-e9c079572a0711eebaa248f3170452ce', 24, 'teamName', '团队名称', 'teamName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{"minLength":2,"maxLength":15}', NULL);
INSERT INTO "t_meta_field" VALUES (617, '0000002-e9c0795e2a0711eebaa248f3170452ce', 24, 'principalId', '负责人', 'principalId', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '', NULL, NULL);
INSERT INTO "t_meta_field" VALUES (629, '0000002-63c7a920cc2d439eb98bac41f8f71879', 32, 'currentNode', '步骤节点', 'currentNode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (630, '0000002-e631c5a8d1be43f1893876bbe2afc123', 32, 'currentCCTo', '当前步骤抄送人', 'currentCCTo', 'ReferenceList', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'User,', '[{"entityName":"User","fieldList":["userName","disabled"]}]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (631, '0000002-204b88256ddd461993a0bd88b0ee6e0c', 46, 'recycleBinId', 'id主键', 'recycleBinId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (636, '0000002-6168dea1048a46fdab080d3e99ad163b', 46, 'entityCode', '所属实体', 'entityCode', 'Integer', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":50,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (637, '0000002-f35d43d210bd43dfa8be0932311c9392', 46, 'entityId', '相关实体Id', 'entityId', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":50,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (638, '0000002-077f2fabea7842789524c44f8521b109', 46, 'entityName', '相关实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (639, '0000002-e06dbf3e519148e6a7ad1d71e3f72e2c', 46, 'deletedBy', '删除人', 'deletedBy', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (640, '0000002-31b47e956be049e7ba409db567cb4493', 46, 'deletedOn', '删除时间', 'deletedOn', 'DateTime', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (641, '0000002-a127654af4914824a1d7763a705546f1', 46, 'deletedWith', '删除渠道', 'deletedWith', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (642, '0000002-340405f5a2e84829bfa4dc869cfd3073', 46, 'restoreBy', '恢复人', 'restoreBy', 'Reference', NULL, 0, 1, 1, 0, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (643, '0000002-6dc79fc9b42642499ad551e73e04c164', 46, 'restoreOn', '恢复时间', 'restoreOn', 'DateTime', NULL, 0, 1, 1, 0, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (644, '0000002-64ca3b1cefc84b53bca84533a3117940', 46, 'detailEntityIds', '关联删除数据Id', 'detailEntityIds', 'TextArea', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (645, '0000002-1c7318220895417abe9d81dab3288f6b', 48, 'triggerConfigId', 'id主键', 'triggerConfigId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (646, '0000002-7a14c9b6e1fa444395e28511e157f28c', 48, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (647, '0000002-4b4fa75a307e490e8e17889f987a22bb', 48, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (648, '0000002-198c4df8cc4f447d9ab43704b848d63f', 48, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (649, '0000002-5f6ef182eb1147c4bd407e415c94d66c', 48, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (650, '0000002-9ec07ab805b44709aea4294ba51f2ee3', 48, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":40,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (652, '0000002-36e2fb3a0db0481286d6e034edc9b92d', 48, 'whenCron', '触发周期', 'whenCron', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":20,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (653, '0000002-9fd64d06b40345e89c2087e2d74de22d', 48, 'actionFilter', '过滤条件', 'actionFilter', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (655, '0000002-cf18c98586964e069bacfdcfa786f194', 48, 'priority', '优先级', 'priority', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (656, '0000002-18f7af194b804e338dcced1a4fe6f338', 48, 'name', '触发器名称', 'name', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (657, '0000002-29c513f0a1b944aa8792ba40b93bcf0e', 48, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (661, '0000002-53667b9f20324b50b52edb64bddb84d0', 49, 'revisionHistoryId', 'id主键', 'revisionHistoryId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (668, '0000002-9d655373b3e54d8cac090276b6ca45db', 49, 'entityCode', '所属实体', 'entityCode', 'Integer', NULL, 0, 0, 0, 0, 0, 0, 0, 1, '', '[]', '{"maxValue":40,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (669, '0000002-714bdd5bab1a4b76bdb3eb20f0b7b711', 49, 'entityId', '相关实体Id', 'entityId', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":40,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (671, '0000002-dd015a33ccba402488a1f0575a8e655b', 49, 'revisionContent', '变更数据', 'revisionContent', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (672, '0000002-57d32f172667419ebdf1baacba9cc0e4', 49, 'revisionBy', '操作人', 'revisionBy', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (673, '0000002-4d332e18022547098de6b087fabcf15b', 49, 'revisionOn', '操作时间', 'revisionOn', 'DateTime', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (675, '0000002-4d332e18022547098de6b087fabcf77b', 49, 'revisionType', '变更类型', 'revisionType', 'Status', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (677, '0000002-5100fdd965af4024a9cfd8c0bec80b88', 48, 'actionType', '触发器类型', 'actionType', 'Status', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (678, '0000002-cce1ba80d9df4269a936fe6a48d7d40f', 48, 'whenNum', '触发条件', 'whenNum', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (679, '0000002-39be7d534981431299cbf5c39f242268', 48, 'actionContent', '触发器执行内容', 'actionContent', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (697, '0000002-5669ebe6afa54821a8c36396650a0b87', 21, 'mobilePhone', '手机号', 'mobilePhone', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":11,"maxLength":11,"validators":["mobile"]}', NULL);
INSERT INTO "t_meta_field" VALUES (698, '0000002-f7ca7e44cdc14942ab9cb3999e3f4dc8', 21, 'email', '邮箱', 'email', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":["email"]}', NULL);
INSERT INTO "t_meta_field" VALUES (708, '0000002-9f4eb50012194d0581f962ce7c9b3c91', 15, 'layoutConfigId', 'id主键', 'layoutConfigId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (709, '0000002-ae9c496f2b754beaa3c9b376912b2c56', 15, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (710, '0000002-2cf82635d7fa4d6ab690ca165a092c00', 15, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (711, '0000002-0b2fad3e58514a66978e44ce1b709446', 15, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (712, '0000002-749db00563c24b47b4b26a59fc8645a4', 15, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (713, '0000002-e49614c3b66f462eb284fcca17702523', 15, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (714, '0000002-cc46af3936a240aebfdbdbad14011b5a', 15, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (715, '0000002-eb7ebaf3f3194d4ea8ed825454d55800', 15, 'configName', '配置名称', 'configName', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (716, '0000002-a20fe3f3555b4a3cbe51ac2e4cfbcbce', 15, 'config', '配置', 'config', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (717, '0000002-c2f0bbec0c7f42b4b254b693c0a55c5f', 15, 'shareTo', '分享给谁', 'shareTo', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (720, '0000002-fc25d5e05aef41159b30e5b769b49a2e', 15, 'applyType', '应用类型', 'applyType', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (721, '0000002-3db8c51c1e6b47da88c15b22628d1f51', 15, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (722, '0000002-fb0992e279f94d34b8132ca39791e64f', 50, 'shareAccessId', 'id主键', 'shareAccessId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (723, '0000002-1c604a73cacb41b3a1c184eb650c4bf8', 50, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (724, '0000002-d59d3827e0e841b78322ff14d171ccca', 50, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (725, '0000002-55e3a2f7b31f4eec966350276b277f62', 50, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (726, '0000002-128e82c66ec8408d96473cc5b1ca6e7b', 50, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (729, '0000002-8f2f6fd960e345ed8e1a3696879409de', 50, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (730, '0000002-e45c2d7746e1455abf4e7ccccc48fb74', 50, 'entityId', '实体ID', 'entityId', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":40,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (731, '0000002-8cff27733e044a07b6ed78b5dce9f6e1', 50, 'shareTo', '分享人', 'shareTo', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 0, 0, 'User,', NULL, '{"minLength":0,"maxLength":40,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (733, '0000002-528e7025716144458c63dc0df7283cd8', 50, 'withUpdate', '允许修改', 'withUpdate', 'Boolean', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (767, '0000002-ee46cbf415444423986d5a68eba92e57', 51, 'metaApiId', 'id主键', 'metaApiId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (768, '0000002-5d13b24a1fec47b0a4bbca741579b89b', 51, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (769, '0000002-c3c026fe7aac45d3a0a1675d3be3db9b', 51, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (770, '0000002-05c77d3eb009468ab3a9781e566d3643', 51, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (771, '0000002-fbbbe12d847c4e5cb18ed026e8261632', 51, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (772, '0000002-9a0515a4983d406ab57179a6edecdc93', 51, 'appId', 'APP_ID', 'appId', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (773, '0000002-3682ee66e57247fa97321821b679d2cc', 51, 'appSecret', 'APP_SECRET', 'appSecret', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":40,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (774, '0000002-d38ce48d0c784a00b082bbb1cc857679', 51, 'bindUser', '绑定用户', 'bindUser', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (775, '0000002-19eab99a66a045cfbeecc7dab3eb7f97', 51, 'bindIps', 'IP 白名单', 'bindIps', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":300,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (776, '0000002-e478114b892f4ec98c837999d0b777d0', 21, 'ownerTeam', '所属团队', 'ownerTeam', 'ReferenceList', NULL, 0, 1, 1, 1, 0, 0, 0, 0, 'Team,', '', 'null', NULL);
INSERT INTO "t_meta_field" VALUES (777, '0000002-6e2cbdeb9a1e445087eb0c9eb8cdf60e', 52, 'chartId', 'id主键', 'chartId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (778, '0000002-215aafd03a574ed1bc12a91f35ac2e6b', 52, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (779, '0000002-1103885a1ee74c89a75dc141d1a9eb2b', 52, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (780, '0000002-d6cd6c6e2fa549c883ea60557bc586a6', 52, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (781, '0000002-a16b1f3360b44c7a809d31bf0cb4d28f', 52, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (782, '0000002-d923e24623dc42a0b4ab77a8224b1ed2', 52, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (783, '0000002-75af0afffb264605a79800012a719d67', 52, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (784, '0000002-771028e2bffc4b4fb147bb3b4e60bf8f', 52, 'chartData', '仪表盘数据', 'chartData', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (785, '0000002-2be3ab4d5557494ca2e2af9692bf636c', 52, 'chartName', '仪表盘名称', 'chartName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (815, '0000002-9015f41a55eb436aa937c3f259f9c04b', 21, 'avatar', '头像', 'avatar', 'Picture', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"maxFileCount":1,"fileMaxSize":5,"uploadFileTypes":[],"uploadHint":"","validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (830, '0000002-dc6653f21f4949ba8905dadd81033c6c', 52, 'defaultChart', '默认视图', 'defaultChart', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1196, '0000002-97830c60a8f14b28a0699705146434d2', 53, 'triggerConfigId', '触发器', 'triggerConfigId', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 0, 1, 'TriggerConfig,', '[{"entityName":"TriggerConfig","fieldList":["name"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1197, '0000002-e9c9e763cc2e49a681a88c11976752a5', 53, 'executeFlag', '执行结果', 'executeFlag', 'Boolean', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1198, '0000002-d18419df22fe42ea87369d1c45761844', 53, 'recordId', '实体记录Id', 'recordId', 'AnyReference', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":40,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1199, '0000002-7a2aa675f3fe455fbdd9c22e479f8a04', 53, 'triggerReason', '触发原因', 'triggerReason', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":10,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1200, '0000002-e9607f5ecacc47a492efd68831778f06', 53, 'actionType', '触发器类型', 'actionType', 'Status', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1201, '0000002-819d5956c8214e528cec3ac4aff43f49', 53, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1202, '0000002-895508aa78464d9ca6cf577f79b743dd', 53, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1203, '0000002-17d080a3fb6c44d2b8e476d6f00ea52b', 53, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1204, '0000002-3b3d0a359a2f4301a9461fc01d792d09', 53, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1205, '0000002-73dd871a6787495c85f7266cc2326a6d', 53, 'triggerLogId', 'id主键', 'triggerLogId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1206, '0000002-598e9145aa024a85b2f1aeb3ddb8864f', 25, 'loginUser', '登录用户', 'loginUser', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1207, '0000002-435ebb559a2a46679f4d114738f088f1', 25, 'logoutTime', '登出时间', 'logoutTime', 'DateTime', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1208, '0000002-6dee5a2c697b49c29fc53e3544d32909', 25, 'logoutType', '登出类型', 'logoutType', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":50,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1209, '0000002-94537a09ccf441e9a827506ddb5e768a', 25, 'logout', '已登出', 'logout', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1210, '0000002-f6697944e6774ff1a5c0891f3429fa06', 25, 'sessionId', 'sessionId', 'sessionId', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":32,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1211, '0000002-3c0d96956a754ba792926ebd1a443e63', 25, 'browserName', '浏览器', 'browserName', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":20,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1212, '0000002-019e60f2cea84b37b576c4fa39a10dce', 25, 'ip', '登录ip', 'ip', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":20,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1213, '0000002-21efa4d3cc4c4a1999ad47a2ca64ba5e', 25, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1214, '0000002-dea43360903b4a2e9a7b77f195b78a10', 25, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1215, '0000002-f89571cb1f4a46e3888a0c711ca7160c', 25, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1216, '0000002-b5b3238c96a04d5a8022cc42d35738ab', 25, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1217, '0000002-d3e1f13a10e347a29551632c24efaa6e', 25, 'loginLogId', 'id主键', 'loginLogId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1530, '0000002-d5b75f0a1da646d3a5523a839b6e6329', 1001, 'yanshishitiId', 'id主键', 'yanshishitiId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1531, '0000002-c36c3a00985447b58400ac0783b71ad9', 1001, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1532, '0000002-6e003e3cb5d84c8dae5769dc281c3d4b', 1001, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1533, '0000002-0c91a3dbd9a64b5f8596ea44131b4105', 1001, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1534, '0000002-a9d7d738a1ab4befaf67b1d16f8d181d', 1001, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1535, '0000002-b1ffe557175e4e41b5edc601f86c9eeb', 1001, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1536, '0000002-db173a1fc95a454a9eba3e87db655d3f', 1001, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1539, '0000002-edb64bcebe2b42a4ac6b85064f8dd5d5', 1001, 'mingcheng', '名称', 'c_mingcheng', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1540, '0000002-79e06bc3a67f4f3cb07ffc2e13082c07', 1001, 'shuliang', '数量', 'c_shuliang', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1541, '0000002-5e4dabfe6e7b4c0887711f924c08f9dd', 1001, 'jine', '金额', 'c_jine', 'Money', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"precision":2,"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1542, '0000002-5f05ebfa2ce14c86a286770159c5c076', 1001, 'shijian', '时间', 'c_shijian', 'Date', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1543, '0000002-5a9fe6cda76647348841e8ff0477a47a', 1001, 'beizhu', '备注', 'c_beizhu', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1544, '0000002-0c3868eec7c743628a4a8c513e16d904', 54, 'attachment', '附件上传', 'attachment', 'File', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"maxFileCount":10,"fileMaxSize":50,"uploadFileTypes":[],"uploadHint":"","validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1545, '0000002-5a39a8f047b94f1bbe130022967288b4', 54, 'content', '跟进内容', 'content', 'TextArea', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1546, '0000002-24c7189c547248afbe203f1e354a0a21', 54, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1547, '0000002-1d9366d0af184509884e6461be26435a', 54, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1548, '0000002-ea47b954763a4524b78fb69bfaea85da', 54, 'followUpId', 'id主键', 'followUpId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1549, '0000002-008615c81eb747978ef30b1c031b7eab', 54, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1550, '0000002-5cd4a44b6e4e4d209820400a76347ba1', 54, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1551, '0000002-3a5cc9517cfb4ef39a70417484a80fad', 54, 'picture', '图片', 'picture', 'Picture', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"maxFileCount":9,"fileMaxSize":50,"uploadFileTypes":["jpeg","png","gif"],"uploadHint":"","validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1552, '0000002-a9f58eb61d444793a6daa10205bc7351', 54, 'recordId', '关联记录', 'recordId', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 0, 'DemoCompany,', '[{"entityName":"DemoCompany","fieldList":["companyName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1553, '0000002-37bf6dca7ac844aa86c9713935bf264c', 54, 'wayType', '跟进方式', 'wayType', 'Option', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1554, '0000002-8bb6358788be4db780de943da523c7db', 55, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1555, '0000002-0e12325b04bd4dc2af50af19f2e2b087', 55, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1556, '0000002-8f4a5be5b9394d61bc0be2f0ea7c067e', 55, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1557, '0000002-4318801d32664d03ad17ca2895094b8a', 55, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1558, '0000002-483346e66d0e40d693a6828379dfb66a', 55, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1559, '0000002-b800b2f9e0794bdba325fad79a3e0f56', 55, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1560, '0000002-2064d11137764537abb05f189a54b401', 55, 'recordId', '关联记录', 'recordId', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'DemoCompany,', '[{"entityName":"DemoCompany","fieldList":["companyName","shortName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1561, '0000002-5b4c43da18694069bbc805a2d908cc47', 55, 'remindType', '提醒方式', 'remindType', 'Tag', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1562, '0000002-74d0011997bf49bbbc891329cfe708b1', 55, 'todoDate', '待办时间', 'todoDate', 'Date', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1563, '0000002-ebb0f83c8d7849fabed5ccbccbd836fa', 55, 'todoItem', '待办事项', 'todoItem', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1564, '0000002-1f70b9b3686949c689cc70a0dcbd2afc', 55, 'todoTaskId', 'id主键', 'todoTaskId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1565, '0000002-4b6827eac6a24757ac6bdae48e297ff6', 22, 'departmentOwnerUser', '部门负责人', 'departmentOwnerUser', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1566, '0000002-672cd1821d5b4d74b1be8f236cf1a0d1', 53, 'errorLog', '异常日志', 'errorLog', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":9000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1567, '0000002-95a01257f4844734961a1700f5b5fb10', 21, 'dingTalkUserId', '钉钉用户ID', 'dingTalkUserId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1568, '0000002-95a01257f4844734961a1700f5b5fb11', 22, 'dingDepartmentId', '钉钉部门ID', 'dingDepartmentId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1569, '0000002-0efe173fd5f542aa96a28b0a394e1098', 56, 'overdue', '是否过期', 'overdue', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1570, '0000002-074ea19a4d5e4d4d95f850139bf3a07f', 56, 'state', '备份状态', 'state', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1571, '0000002-80e2359b8eaa45fe8f3725ff58408a64', 56, 'backupFile', '备份文件', 'backupFile', 'File', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"maxFileCount":1,"fileMaxSize":100,"uploadFileTypes":[],"uploadHint":"","validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1572, '0000002-0fcab017486e4e8c8998c3dc05af7ada', 56, 'errorLog', '失败日志', 'errorLog', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1573, '0000002-4211f9a5fbe34e639ea8b1bc295ff236', 56, 'database', '库名', 'database', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1574, '0000002-c3a1f435682540a49f2cf435d6b21ee1', 56, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1575, '0000002-37551a97e1524040b65725652881e358', 56, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1576, '0000002-8f4b95e51a0c45feb5d0384cf49bb7f8', 56, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1577, '0000002-ebb714997f9049dcae71c74d288bbc37', 56, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1578, '0000002-1698492b7e4846158f7cbff7dda7bb9f', 56, 'backupDatabaseId', 'id主键', 'backupDatabaseId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1579, '0000002-63c7a920cc2d439eb37bac41f8f711er', 32, 'signatureImage', '签名图片', 'signatureImage', 'Text', NULL, 0, 1, 1, 1, 0, 1, 0, 1, '', '[]', '{}', NULL);
INSERT INTO "t_meta_field" VALUES (1580, '0000002-0744a5e682714e88a1d0cfa352c311fb', 52, 'mobileChartData', '移动端数据', 'mobileChartData', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1581, '0000002-1ada0d1790bc4764af60493064f83b88', 30, 'wfProcDefId', 'wf定义Id', 'wfProcDefId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1582, '0000002-1ada0d1790bc4764af60493064f93b9a', 30, 'flowType', '工作流类型', 'flowType', 'Integer', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1583, '0000002-1ada0d1790bc4764af60493064f83b00', 31, 'wfLogicFlow', 'logicFlow的Json对象', 'wfLogicFlow', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1584, '0000002-1ada0d1790bc4764af60493064f83b99', 31, 'wfProcDefId', 'wf定义Id', 'wfProcDefId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1585, '0000002-1ada0d1790bc4764af60493064f83b90', 33, 'wfProcInsId', 'wf实例Id', 'wfProcInsId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1586, '0000002-1ada0d1790bc4764af60493064f83b91', 33, 'wfTaskId', 'wf任务Id', 'wfTaskId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1587, '0000002-21e4e845fc554100a703f7fbc849ee2e', 8, 'shareTo', '分享给谁', 'shareTo', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1588, '0000002-ca5d1716d92c4c35945aad7ed3d65ac8', 57, 'externalFormName', '外置表单名称', 'externalFormName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1589, '0000002-fbe9e884913e4bca9f3d29d9985eef90', 57, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1590, '0000002-685245519d77496cb8675299c4330b4d', 57, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1591, '0000002-7cb78c17b0a3474596e030f559e73292', 57, 'bindUsers', '绑定用户', 'bindUsers', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName","departmentId","jobTitle"]}]', '{"searchDialogWidth":520,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1592, '0000002-bef3a9debb644fc98d7f53c6338fe5a1', 57, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1593, '0000002-efeab3de0a5a480191e2d90e44676188', 57, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1594, '0000002-f92b65912a3c424486c0a039b3f86de6', 57, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1595, '0000002-79aabe03ac8f46acb1a75ccdcaf61c53', 57, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1596, '0000002-b82f14692d2742a2943ca7c4feacf03b', 57, 'externalFormId', 'id主键', 'externalFormId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1597, '0000002-95a01257f4844734961a1700f5b5fb13', 21, 'wxWorkUserId', '企业微信用户ID', 'wxWorkUserId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1598, '0000002-95a01257f4844734961a1700f5b5fb14', 22, 'wxWorkDepartmentId', '企业微信部门ID', 'wxWorkDepartmentId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1599, '0000002-726e972bfbbf4bfb9bf4470ca4dc56ab', 15, 'modelName', '模组名称', 'modelName', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1600, '0000002-0f761317931f49a290c91f137f45bb9d', 58, 'disabled', '是否禁用', 'disabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1601, '0000002-3f9183ffa7d54ba493f6d8d776ffa979', 58, 'isPreview', '预览模式', 'isPreview', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1602, '0000002-aa611a36cdc040f184efe82aef84f45f', 58, 'transformName', '转化名称', 'transformName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1603, '0000002-1fc74df3f4214a3da169d1c3882b091a', 58, 'backfill', '字段回填', 'backfill', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1604, '0000002-600471a581a34a8ca083f631290ea340', 58, 'fieldMapping', '字段映射', 'fieldMapping', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1605, '0000002-f81547d469214523926009f25ac4cd18', 58, 'targetEntity', '目标实体', 'targetEntity', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1606, '0000002-333423dbb82347108582b86e2787668d', 58, 'sourceEntity', '源实体', 'sourceEntity', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1607, '0000002-afc7739ef47a467a80daa188ad323116', 58, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1608, '0000002-e4eee2718a394218a4015c197d69cd7e', 58, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1609, '0000002-0c6d1689698946349df8b9c2dbce4262', 58, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1610, '0000002-0fddbc05b94348cd83662e76c44bf202', 58, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1611, '0000002-359582456fb849ee847630de67b24c99', 58, 'transformId', 'id主键', 'transformId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1612, '0000002-1ddff0e0518542029804497cdcecf64f', 21, 'wechatOpenId', 'openId', 'wechatOpenId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1613, '0000002-a774c2a8758e484a9e044170143e17ad', 45, 'pdfWatermark', 'pdf水印', 'pdfWatermark', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1614, '0000002-7ca60955649f4dc48336aa0eee13fb91', 59, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1615, '0000002-5560a32c1f8c4f2ea2673cd18e5e62a9', 59, 'fileType', '类型', 'fileType', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1616, '0000002-86e2b773ecb34ae2bed01d64b7abc23d', 59, 'parentDirectory', '上级目录', 'parentDirectory', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'Attachment,', '[{"entityName":"Attachment","fieldList":["fileName"],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1617, '0000002-b1092fa494eb4eff93218f355073ba35', 59, 'recordId', '所属记录', 'recordId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1618, '0000002-ca9918a710ec477f84973292d02e1c10', 59, 'fileSize', '文件大小', 'fileSize', 'Decimal', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"precision":2,"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1619, '0000002-affc9485a3e048349f839391d4661eb3', 59, 'fileUrl', 'url', 'fileUrl', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":100000,"rows":1,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1620, '0000002-7d214bf2ca164b64b34ad9b06a962151', 59, 'fileName', '文件名称', 'fileName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" VALUES (1621, '0000002-7d6bcf626adc4975bf45a529fef24541', 59, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1622, '0000002-d48bf3b2996a4a2ea6e591e083e3a036', 59, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1623, '0000002-f933668142854c9fa4bdb1b3b7ac5d13', 59, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1624, '0000002-10c2002009df4bdf9ae8ade9b327de70', 59, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1625, '0000002-246b106ca9564eec9515ffecf5144f79', 59, 'attachmentId', 'id主键', 'attachmentId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" VALUES (1626, '0000002-f8144d9029904ab3b4281a08b9989a47', 21, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1627, '0000002-3f49ced4eef24fab9f841a98acfa0c7a', 22, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" VALUES (1628, '0000002-3f13d5bdb42e4ce2a0cd0aa2a1f7eebe', 30, 'configTag', '配置标签', 'configTag', 'Tag', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);


-- ----------------------------
-- Records of t_option_item
-- ----------------------------
INSERT INTO "t_option_item" VALUES (447, '0000003-0251be4628b64917a65312626098b47c', 'User', 'jobTitle', 4, '总监', 1, 0, '2023-10-27 10:34:15+08');
INSERT INTO "t_option_item" VALUES (448, '0000003-124bd539a6ec4efd8c4dc3276754e1c3', 'User', 'jobTitle', 2, '主管', 2, 0, '2023-10-27 10:34:15+08');
INSERT INTO "t_option_item" VALUES (449, '0000003-743b1b77b48349458190a9c4c6958c32', 'User', 'jobTitle', 3, '经理', 3, 0, '2023-10-27 10:34:15+08');
INSERT INTO "t_option_item" VALUES (450, '0000003-a7f320239c1145d0b125b719ade0ac7d', 'User', 'jobTitle', 5, '部长', 4, 0, '2023-10-27 10:34:15+08');
INSERT INTO "t_option_item" VALUES (451, '0000003-647f5ef21be6496fa6fd863d12d84955', 'User', 'jobTitle', 1, '员工', 5, 0, '2023-10-27 10:34:15+08');
INSERT INTO "t_option_item" VALUES (455, '0000003-fbd8565a28e44a8d9b8f12eb1008e8e5', 'FollowUp', 'wayType', 1, '微信', 1, 0, '2023-11-01 11:33:58+08');
INSERT INTO "t_option_item" VALUES (456, '0000003-22d99b682a084ff9972ebfc4e032fd48', 'FollowUp', 'wayType', 2, '电话', 2, 0, '2023-11-01 11:33:58+08');
INSERT INTO "t_option_item" VALUES (457, '0000003-2c00b1850bd0435ca10bf0c4f7c67a95', 'FollowUp', 'wayType', 3, '面对面', 3, 0, '2023-11-01 11:33:58+08');
INSERT INTO "t_option_item" VALUES (458, '0000003-9906d9b78fe8444eae1a283988ac24ec', 'FollowUp', 'wayType', 4, '邮件', 4, 0, '2023-11-01 11:33:58+08');

-- ----------------------------
-- Records of t_reference_cache
-- ----------------------------
INSERT INTO "t_reference_cache" VALUES (8, '0000006-af46cd4ef98f49b0ad9e778e1e7224f1', '0000023-00000000000000000000000000000001', '管理员角色', '2023-07-27 14:52:23+08');
INSERT INTO "t_reference_cache" VALUES (13, '0000006-af46cd4ef98f49b0ad9e778e1e7224f2', '0000023-a2dc158262f4452c9a5da09c675ace42', 'testRole', '2023-07-31 14:48:54+08');



-- ----------------------------
-- Records of t_reference_list_map
-- ----------------------------
INSERT INTO "t_reference_list_map" VALUES (348, '0000005-bb6eda4fe1b446f9967a426faf096013', 'ApprovalTask', 'ccTo', '0000033-264052f790754ca78bd259542017d84d', '0000021-00000000000000000000000000000001', '2023-07-27 16:05:33+08');
INSERT INTO "t_reference_list_map" VALUES (352, '0000005-93f52fca528343c594ea270cbbe006f8', 'ApprovalTask', 'ccTo', '0000033-c62096e8505c4fe29ca8f37c02a9cd9c', '0000021-00000000000000000000000000000001', '2023-07-27 16:07:24+08');
INSERT INTO "t_reference_list_map" VALUES (356, '0000005-11995fb5607645e5aaa76f84335bc0dd', 'ApprovalHistory', 'currentCCTo', '0000032-4232bed5890e4feea9ffcd2674bee0bc', '0000021-00000000000000000000000000000001', '2023-07-27 16:12:51+08');
INSERT INTO "t_reference_list_map" VALUES (357, '0000005-4ba01f0a57ff4964b812beec68dff293', 'ApprovalTask', 'ccTo', '0000033-60fab5f43e094b0cbfbd04eb1269dc00', '0000021-00000000000000000000000000000001', '2023-07-27 16:12:52+08');
INSERT INTO "t_reference_list_map" VALUES (361, '0000005-e0160007322e4596b2a61c6cf6deb071', 'ApprovalHistory', 'currentCCTo', '0000032-8da36ce29e1c449491fbdaf584347dd8', '0000021-00000000000000000000000000000001', '2023-07-27 16:19:31+08');
INSERT INTO "t_reference_list_map" VALUES (365, '0000005-a0ee0416669642d3b00049c223fcae38', 'ApprovalTask', 'ccTo', '0000033-ab8ee7c575924a91abf48b1b4b5a3373', '0000021-00000000000000000000000000000001', '2023-07-27 16:20:15+08');
INSERT INTO "t_reference_list_map" VALUES (369, '0000005-99e5a0f413d449e7906aa7a083b40ce7', 'ApprovalHistory', 'currentCCTo', '0000032-cf21477cdce54be092e3094ac48c5370', '0000021-00000000000000000000000000000001', '2023-07-27 16:25:14+08');
INSERT INTO "t_reference_list_map" VALUES (375, '0000005-0d5ae69fe7d54435b73a72e468fa5222', 'ApprovalTask', 'ccTo', '0000033-37e7883bbf0a40bab8462082e9780747', '0000021-00000000000000000000000000000001', '2023-07-27 16:33:05+08');
INSERT INTO "t_reference_list_map" VALUES (376, '0000005-88e4ed69174249fdbd11bee2ac25ab21', 'ApprovalTask', 'ccTo', '0000033-37e7883bbf0a40bab8462082e9780747', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-27 16:33:05+08');
INSERT INTO "t_reference_list_map" VALUES (379, '0000005-c34ae2e05daa4571a7211a9f9d6cba4a', 'ApprovalTask', 'ccTo', '0000033-117610871911426f8c583156c79bb54e', '0000021-00000000000000000000000000000001', '2023-07-31 14:46:30+08');
INSERT INTO "t_reference_list_map" VALUES (380, '0000005-9f43522520cc4208a0178903cebd22a6', 'ApprovalTask', 'ccTo', '0000033-117610871911426f8c583156c79bb54e', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-27 16:37:44+08');
INSERT INTO "t_reference_list_map" VALUES (397, '0000005-d714644380814fc7a2f0f84378d53e43', 'ApprovalTask', 'ccTo', '0000033-c7cc867032134208acaab3195b4006cf', '0000021-00000000000000000000000000000001', '2023-07-31 16:15:42+08');
INSERT INTO "t_reference_list_map" VALUES (398, '0000005-872dfad839974c1c9afba82e6b2ee302', 'ApprovalTask', 'ccTo', '0000033-c7cc867032134208acaab3195b4006cf', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-31 16:15:42+08');
INSERT INTO "t_reference_list_map" VALUES (416, '0000005-1c700dc5736d49e9b7ba92acf37cea57', 'ApprovalHistory', 'currentCCTo', '0000032-dc0790e3bb2d4921947c99f381990132', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-31 17:11:07+08');
INSERT INTO "t_reference_list_map" VALUES (421, '0000005-59306acee14048688a47f18537cf10ad', 'ApprovalTask', 'ccTo', '0000033-4ad5fed799a1405982a4b289572f1916', '0000021-00000000000000000000000000000001', '2023-07-31 17:13:46+08');
INSERT INTO "t_reference_list_map" VALUES (422, '0000005-9ec7a5abe45243648d2274677c694b69', 'ApprovalTask', 'ccTo', '0000033-4ad5fed799a1405982a4b289572f1916', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-31 17:13:46+08');
INSERT INTO "t_reference_list_map" VALUES (428, '0000005-5449953b00624d54b10832c8e7462164', 'ApprovalTask', 'ccTo', '0000033-5bd3d9fc087942f897eab4c81e6c724f', '0000021-00000000000000000000000000000001', '2023-07-31 17:46:54+08');
INSERT INTO "t_reference_list_map" VALUES (429, '0000005-a56fe5c86790433abe2846f025a79140', 'ApprovalTask', 'ccTo', '0000033-5bd3d9fc087942f897eab4c81e6c724f', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-07-31 17:46:54+08');
INSERT INTO "t_reference_list_map" VALUES (441, '0000005-ee082043255b4f0e8c7612c53e2c4e00', 'ApprovalTask', 'ccTo', '0000033-bd17f254aad34c899e4b3b444ccd0ab2', '0000021-00000000000000000000000000000001', '2023-08-01 09:35:50+08');
INSERT INTO "t_reference_list_map" VALUES (442, '0000005-165150eaada34b91a7df6302a8a06015', 'ApprovalTask', 'ccTo', '0000033-bd17f254aad34c899e4b3b444ccd0ab2', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-08-01 09:35:50+08');
INSERT INTO "t_reference_list_map" VALUES (502, '0000005-bf071d3f7eab4015a5f5150c9319d357', 'ApprovalTask', 'ccTo', '0000033-060c7c66f9084adbb97c8ae6cbd19a18', '0000021-00000000000000000000000000000001', '2023-08-07 14:07:26+08');
INSERT INTO "t_reference_list_map" VALUES (503, '0000005-82db3d2614604024982107bb2e857a43', 'ApprovalTask', 'ccTo', '0000033-060c7c66f9084adbb97c8ae6cbd19a18', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-08-07 14:07:26+08');
INSERT INTO "t_reference_list_map" VALUES (604, '0000005-2dc8b8eb898142eebafece645eb82a4e', 'ApprovalTask', 'ccTo', '0000033-329a07dc6efa4bf5b5ce3603db0214ef', '0000021-00000000000000000000000000000001', '2023-10-09 15:01:02+08');
INSERT INTO "t_reference_list_map" VALUES (605, '0000005-782d614824124ebd8f1fee1ec6544eec', 'ApprovalTask', 'ccTo', '0000033-329a07dc6efa4bf5b5ce3603db0214ef', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-09 15:01:02+08');
INSERT INTO "t_reference_list_map" VALUES (705, '0000005-f064d8313a3145a6937928ee325a6ba8', 'ApprovalTask', 'ccTo', '0000033-cd3de161067f43c7b7022ebfc1da2ae7', '0000021-00000000000000000000000000000001', '2023-10-12 16:26:58+08');
INSERT INTO "t_reference_list_map" VALUES (706, '0000005-79972ad41143476d8004a795aaa4a7c7', 'ApprovalTask', 'ccTo', '0000033-cd3de161067f43c7b7022ebfc1da2ae7', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-12 16:26:58+08');
INSERT INTO "t_reference_list_map" VALUES (718, '0000005-a424e7b870eb4f119686ddc02243ecca', 'ApprovalTask', 'ccTo', '0000033-06d5de1a0758445e935366cedb5d1b08', '0000021-00000000000000000000000000000001', '2023-10-13 14:24:45+08');
INSERT INTO "t_reference_list_map" VALUES (719, '0000005-b9c15f991527423b9603f5fd7802507d', 'ApprovalTask', 'ccTo', '0000033-06d5de1a0758445e935366cedb5d1b08', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-13 14:24:45+08');
INSERT INTO "t_reference_list_map" VALUES (737, '0000005-064534fbd9ae49799c0be83b1ec327cf', 'User', 'ownerTeam', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '0000024-4282ab63811645c483d1bff3318a013a', '2023-10-13 16:55:08+08');
INSERT INTO "t_reference_list_map" VALUES (738, '0000005-3b5b2936b46f451cb94d75293c267b68', 'User', 'ownerTeam', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '0000024-9ba150800cfa4f7fa5d2c66b9177640e', '2023-10-13 16:55:08+08');
INSERT INTO "t_reference_list_map" VALUES (739, '0000005-5458f796daa24abf9f38ed9559ec8c78', 'User', 'ownerTeam', '0000021-1a7fc78f071e400fb780629fc137e223', '0000024-4282ab63811645c483d1bff3318a013a', '2023-10-13 16:55:08+08');
INSERT INTO "t_reference_list_map" VALUES (740, '0000005-91b0992c75c348d0908a4e0294b5750a', 'User', 'ownerTeam', '0000021-1a7fc78f071e400fb780629fc137e223', '0000024-9ba150800cfa4f7fa5d2c66b9177640e', '2023-10-13 16:55:08+08');
INSERT INTO "t_reference_list_map" VALUES (741, '0000005-32782a01c5274053b0fcbebf6eff35e2', 'User', 'ownerTeam', '0000021-1a7fc78f071e400fb780629fc137e223', '0000024-4f7cba893f494d699c519b19177b726a', '2023-10-13 16:55:08+08');
INSERT INTO "t_reference_list_map" VALUES (742, '0000005-15972d5c11d348f6ad381d55a130cebb', 'User', 'ownerTeam', '0000021-00000000000000000000000000000001', '0000024-4282ab63811645c483d1bff3318a013a', '2023-10-13 17:02:09+08');
INSERT INTO "t_reference_list_map" VALUES (743, '0000005-b47df645df65419e8fac52f0298079e8', 'User', 'ownerTeam', '0000021-00000000000000000000000000000001', '0000024-4f7cba893f494d699c519b19177b726a', '2023-10-13 17:02:09+08');
INSERT INTO "t_reference_list_map" VALUES (745, '0000005-6bbb59b65e7c4f2295d2f804af5bfdca', 'User', 'roles', '0000021-1a7fc78f071e400fb780629fc137e223', '0000023-00000000000000000000000000000001', '2023-10-13 18:03:19+08');
INSERT INTO "t_reference_list_map" VALUES (746, '0000005-38e8e1aa601845dcb4aa66efd338e768', 'User', 'roles', '0000021-1a7fc78f071e400fb780629fc137e223', '0000023-a2dc158262f4452c9a5da09c675ace41', '2023-10-13 18:03:19+08');
INSERT INTO "t_reference_list_map" VALUES (747, '0000005-b47df645df65419e8fac52f0298011e8', 'User', 'roles', '0000021-00000000000000000000000000000001', '0000023-00000000000000000000000000000001', '2023-10-13 18:30:30+08');
INSERT INTO "t_reference_list_map" VALUES (758, '0000005-0ebdff753a784ef6adccc6ba98ba2d01', 'User', 'roles', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '0000023-00000000000000000000000000000001', '2023-10-13 18:51:13+08');
INSERT INTO "t_reference_list_map" VALUES (763, '0000005-d08b05af63f840fab891e95eacbaf9f7', 'ApprovalTask', 'ccTo', '0000033-76c02c2721d841daa137f9e387625098', '0000021-00000000000000000000000000000001', '2023-10-16 09:28:33+08');
INSERT INTO "t_reference_list_map" VALUES (764, '0000005-00fdf9a865554bf69bacc8cd3f6afe3c', 'ApprovalTask', 'ccTo', '0000033-76c02c2721d841daa137f9e387625098', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-16 09:28:33+08');
INSERT INTO "t_reference_list_map" VALUES (774, '0000005-0b6628d0f4684ad3adf024f0be966a75', 'ApprovalTask', 'ccTo', '0000033-bd1355b1b1c54133a36041097fc53f30', '0000021-00000000000000000000000000000001', '2023-10-16 10:05:41+08');
INSERT INTO "t_reference_list_map" VALUES (775, '0000005-a7ed72f972754482b6458089eaa608a9', 'ApprovalTask', 'ccTo', '0000033-bd1355b1b1c54133a36041097fc53f30', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-16 10:05:41+08');
INSERT INTO "t_reference_list_map" VALUES (784, '0000005-f8b21a1edbbb4b4fa283bee7f0cd8d8b', 'User', 'roles', '0000021-9ea089d2bc974803a0d359d434b524c3', '0000023-a2dc158262f4452c9a5da09c675ace41', '2023-10-16 10:39:43+08');
INSERT INTO "t_reference_list_map" VALUES (785, '0000005-aac928a45f034356a5600fdffeb4d38e', 'User', 'ownerTeam', '0000021-086b39310631473289fb716cf2e7835e', '0000024-5c5667611a0649588a38343a9f4b3021', '2023-10-16 11:53:29+08');
INSERT INTO "t_reference_list_map" VALUES (801, '0000005-a1747b138ed042698c76c8255254aafa', 'ApprovalTask', 'approver', '0000033-52b2d27de1c54c49bfb71e2b92ec9b39', '0000021-086b39310631473289fb716cf2e7835e', '2023-10-19 14:32:04+08');
INSERT INTO "t_reference_list_map" VALUES (813, '0000005-b54ce4d2b2e043719aa2965b0885fbad', 'ApprovalTask', 'ccTo', '0000033-a1787e17fbf5498699515e0a7ff92afa', '0000021-086b39310631473289fb716cf2e7835e', '2023-10-19 16:23:59+08');
INSERT INTO "t_reference_list_map" VALUES (814, '0000005-4870d153320d42e2b2c3e2f67c8fb91f', 'ApprovalTask', 'ccTo', '0000033-a1787e17fbf5498699515e0a7ff92afa', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '2023-10-19 16:23:59+08');
INSERT INTO "t_reference_list_map" VALUES (815, '0000005-5dec12c52ee04c34a0426ace6d45170c', 'ApprovalTask', 'ccTo', '0000033-a1787e17fbf5498699515e0a7ff92afa', '0000021-fb866afd5bf94dd086401ba480e7ebc5', '2023-10-19 16:23:59+08');
INSERT INTO "t_reference_list_map" VALUES (824, '0000005-eeea8a919b75472ea66cd8fa52b490a3', 'ApprovalTask', 'ccTo', '0000033-0e8c7726ac0640aea2a4078070c051ac', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '2023-10-19 16:29:44+08');
INSERT INTO "t_reference_list_map" VALUES (825, '0000005-fdc226e8f17d4bb8a3970befa87a8984', 'ApprovalTask', 'ccTo', '0000033-0e8c7726ac0640aea2a4078070c051ac', '0000021-fb866afd5bf94dd086401ba480e7ebc5', '2023-10-19 16:29:44+08');
INSERT INTO "t_reference_list_map" VALUES (826, '0000005-f21d9eb9a3754a4fa2d378cdca216933', 'ApprovalTask', 'ccTo', '0000033-0e8c7726ac0640aea2a4078070c051ac', '0000021-086b39310631473289fb716cf2e7835e', '2023-10-19 16:29:44+08');
INSERT INTO "t_reference_list_map" VALUES (827, '0000005-0b6438ac948943f291b419d20a8bcfea', 'User', 'roles', '0000021-086b39310631473289fb716cf2e7835e', '0000023-00000000000000000000000000000001', '2023-10-23 15:13:10+08');
INSERT INTO "t_reference_list_map" VALUES (832, '0000005-ae546206aba04e98b74331c97afb3877', 'ApprovalTask', 'approver', '0000033-03778907ee814cf59c79c1625e180029', '0000021-00000000000000000000000000000001', '2023-10-23 15:15:24+08');
INSERT INTO "t_reference_list_map" VALUES (833, '0000005-cc516acd1aa7484482b1c1d8ea8e9b9e', 'ApprovalTask', 'approver', '0000033-03778907ee814cf59c79c1625e180029', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '2023-10-23 15:15:24+08');
INSERT INTO "t_reference_list_map" VALUES (834, '0000005-e533e664350e43a0a437477c3ede3474', 'ApprovalTask', 'approver', '0000033-03778907ee814cf59c79c1625e180029', '0000021-fb866afd5bf94dd086401ba480e7ebc5', '2023-10-23 15:15:24+08');
INSERT INTO "t_reference_list_map" VALUES (835, '0000005-509c2230dfeb46d38b6d5614e28342b0', 'ApprovalTask', 'approver', '0000033-03778907ee814cf59c79c1625e180029', '0000021-086b39310631473289fb716cf2e7835e', '2023-10-23 15:15:24+08');
INSERT INTO "t_reference_list_map" VALUES (836, '0000005-30cdffa88f854260b5a3031ee025b0dc', 'ApprovalTask', 'approver', '0000033-03778907ee814cf59c79c1625e180029', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-23 15:15:24+08');
INSERT INTO "t_reference_list_map" VALUES (837, '0000005-7abd54ab2609432d80ea0600bf4abc85', 'ApprovalTask', 'approver', '0000033-23e45d1209a740a9ada0b54f69efee69', '0000021-00000000000000000000000000000001', '2023-10-26 15:22:06+08');
INSERT INTO "t_reference_list_map" VALUES (838, '0000005-5f8da83a87c14aaf80282dcb8d015d09', 'ApprovalTask', 'approver', '0000033-23e45d1209a740a9ada0b54f69efee69', '0000021-39cc4e44a3f14b3e93bb7a0cd0cf796f', '2023-10-26 15:22:06+08');
INSERT INTO "t_reference_list_map" VALUES (839, '0000005-db4163e1155846448c0eacb0e31598f6', 'ApprovalTask', 'approver', '0000033-23e45d1209a740a9ada0b54f69efee69', '0000021-086b39310631473289fb716cf2e7835e', '2023-10-26 15:22:06+08');
INSERT INTO "t_reference_list_map" VALUES (840, '0000005-a33e50d70fcc4fd0bdf7aea7e4a70d91', 'ApprovalTask', 'approver', '0000033-23e45d1209a740a9ada0b54f69efee69', '0000021-1a7fc78f071e400fb780629fc137e223', '2023-10-26 15:22:06+08');



-- ----------------------------
-- Records of t_role
-- ----------------------------
INSERT INTO "t_role" VALUES (1, '0000023-00000000000000000000000000000001', '管理员角色', '2021-02-14 18:09:52+08', '0000021-00000000000000000000000000000001', '2021-02-14 18:10:05+08', '0000021-00000000000000000000000000000001', 0, '管理员权限角色，拥有全部权限', 0, NULL);




-- ----------------------------
-- Records of t_status_item
-- ----------------------------
INSERT INTO "t_status_item" VALUES (1, '0000012-df90b6acc8ec4bf7b4c6243c26656050', 'approvalStatus', 0, '未提交', 1, '2023-07-20 11:53:08+08');
INSERT INTO "t_status_item" VALUES (2, '0000012-97a7b727617c4d8597802759e9d761c8', 'approvalStatus', 1, '审核中', 2, '2023-07-20 11:53:09+08');
INSERT INTO "t_status_item" VALUES (3, '0000012-c639cfd349a74eea93e7ba9b8294b027', 'approvalStatus', 2, '已驳回', 3, '2023-07-20 11:53:10+08');
INSERT INTO "t_status_item" VALUES (4, '0000012-bc1bd35feacf417eba125de940c1486a', 'approvalStatus', 3, '已完成', 4, '2023-07-20 11:53:11+08');
INSERT INTO "t_status_item" VALUES (5, '0000012-bc1bd35feacf417qwe125de940c1486a', 'approvalStatus', 4, '已撤销', 5, '2023-07-20 11:53:11+08');
INSERT INTO "t_status_item" VALUES (7, '0000012-5b69f90a57dc434092e318daeddca3de', 'actionType', 1, '字段更新', 1, '2023-08-08 11:58:57+08');
INSERT INTO "t_status_item" VALUES (8, '0000012-25bffc02448b44d1a33c0e0a1998b910', 'actionType', 2, '字段聚合', 2, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (9, '0000012-1d7ef447d1eb4dcbb54b08e1e6778d2b', 'actionType', 3, '分组聚合', 3, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (10, '0000012-739f036191844ae09555f738510fe2ad', 'actionType', 4, '数据校验', 4, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (11, '0000012-420739cc876e4845bddb0f3d9adc9c05', 'actionType', 5, '发送通知', 5, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (12, '0000012-7738667ca28b46479fc9bfadc318ffe1', 'actionType', 6, '自动审批', 6, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (13, '0000012-e056231fcaf64947aaa480bcb05bc3b7', 'actionType', 7, '自动撤销审批', 7, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (14, '0000012-5780d0ee0be740f983066f3e277451f8', 'actionType', 8, '自动分配', 8, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (15, '0000012-c967a9fe1fb74cffa2da1eba2e406e23', 'actionType', 9, '自动共享', 9, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (16, '0000012-2d34f2659e7649d1b0cc39154bbc9f20', 'actionType', 10, '自动取消共享', 10, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (17, '0000012-605cdf1e22bd4645a68262e677592b63', 'actionType', 11, '自动记录转换', 11, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (18, '0000012-2e128348f37a43baa0c72086c259940a', 'actionType', 12, '自动删除', 12, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (19, '0000012-b304bb2d985049538f37f94b30562f16', 'actionType', 13, '新建动态', 13, '2023-08-08 11:58:58+08');
INSERT INTO "t_status_item" VALUES (20, '0000012-5c91a5c46e9142908c11529e995fffc8', 'actionType', 14, '回调', 14, '2023-09-25 13:52:30+08');
INSERT INTO "t_status_item" VALUES (21, '0000012-36f6fe969d3e41f1a8e9bdc471240cce', 'revisionType', 1, '数据更新', 1, '2023-09-22 10:53:12+08');
INSERT INTO "t_status_item" VALUES (22, '0000012-6f43f08dae5c40dfa5f0cff110b30281', 'revisionType', 2, '审批通过', 2, '2023-09-22 10:53:12+08');
INSERT INTO "t_status_item" VALUES (23, '0000012-b6b0095fb48b4ef8b7a1964bd2f35252', 'revisionType', 3, '审批驳回', 3, '2023-09-22 10:53:12+08');
INSERT INTO "t_status_item" VALUES (24, '0000012-e5130570e78541dd93e8d20a37e1fba4', 'revisionType', 4, '审批撤销', 4, '2023-09-22 10:53:12+08');
INSERT INTO "t_status_item" VALUES (25, '0000012-cd8c020492554087957bba9dd9d4112f', 'revisionType', 5, '分配', 5, '2023-09-22 10:53:12+08');
INSERT INTO "t_status_item" VALUES (26, '0000012-5c91a5c46e9142908c11529e995fffc9', 'actionType', 15, '自动创建', 15, '2023-09-25 13:52:30+08');
INSERT INTO "t_status_item" VALUES (27, '0000012-eb163d18729243d4b43b31d803d29b4c', 'approvalStatus', 5, '已中止', 6, '2023-07-20 11:53:11+08');
INSERT INTO "t_status_item" VALUES (28, '0000012-de939ddc860611ef828d48f3170452ce', 'approvalStatus', 6, '已挂起', 7, '2023-07-20 11:53:11+08');




-- ----------------------------
-- Records of t_system_setting
-- ----------------------------
INSERT INTO "t_system_setting" VALUES (3, '0000007-457431d4758811ebb21e1cbfc037aa76', '2021-02-20 14:04:23+08', '0000021-00000000000000000000000000000001', NULL, NULL, 'dateFormat', 'yyyy-MM-dd', 'yyyy-MM-dd');
INSERT INTO "t_system_setting" VALUES (6, '0000007-50ece946758811ebb21e1cbfc037aa76', '2021-02-20 14:04:23+08', '0000021-00000000000000000000000000000001', NULL, NULL, 'dateTimeFormat', 'yyyy-MM-dd HH:mm:ss', 'yyyy-MM-dd HH:mm:ss');
INSERT INTO "t_system_setting" VALUES (8, '0000007-50ece946758811ebb21e1cbfc037aa71', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-26 13:37:29+08', '0000021-00000000000000000000000000000001', 'sms', '{"openStatus":false,"appId":null,"appKey":null,"signature":null}', '{"openStatus":false}');
INSERT INTO "t_system_setting" VALUES (9, '0000007-50ece946758811ebb21e1cbfc037aa72', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-26 13:37:29+08', '0000021-00000000000000000000000000000001', 'email', '{"openStatus":false,"appId":null,"appKey":null,"from":null,"fromName":null,"cc":null}', '{"openStatus":false}');
INSERT INTO "t_system_setting" VALUES (10, '0000007-50ece946758811ebb21e1cbfc037aa73', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-16 14:34:49+08', '0000021-00000000000000000000000000000001', 'appName', '美乐低代码-极速开发', '美乐低代码');
INSERT INTO "t_system_setting" VALUES (11, '0000007-50ece946758811ebb21e1cbfc037aa74', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-16 14:36:25+08', '0000021-00000000000000000000000000000001', 'pageFooter', '上海极昇数科数字科技有限公司提供技术支持', '上海极昇数科数字科技有限公司提供技术支持');
INSERT INTO "t_system_setting" VALUES (13, '0000007-50ece946758811ebb21e1cbfc037aa75', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-17 09:14:27+08', '0000021-00000000000000000000000000000001', 'logo', '', '');
INSERT INTO "t_system_setting" VALUES (16, '0000007-50ece946758811ebb21e1cbfc037aa77', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', NULL, NULL, 'logoWhite', '', '');
INSERT INTO "t_system_setting" VALUES (17, '0000007-50ece946758811ebb21e1cbfc037aa78', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-26 13:37:37+08', '0000021-00000000000000000000000000000001', 'themeColor', '#5D33F6', '#5D33F6');
INSERT INTO "t_system_setting" VALUES (19, '0000007-50ece946758811ebb21e1cbfc037aa79', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-26 15:05:19+08', '0000021-00000000000000000000000000000001', 'watermark', 'false', 'false');
INSERT INTO "t_system_setting" VALUES (20, '0000007-50ece946758811ebb21e1cbfc037aa80', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-16 14:35:02+08', '0000021-00000000000000000000000000000001', 'appTitle', '极昇美乐低代码', '磐石美乐低代码');
INSERT INTO "t_system_setting" VALUES (22, '0000007-50ece946758811ebb21e1cbfc037aa81', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', NULL, NULL, 'appSubtitle', '快速搭建/功能丰富', '快速搭建/功能丰富');
INSERT INTO "t_system_setting" VALUES (23, '0000007-50ece946758811ebb21e1cbfc037aa82', '2023-08-17 09:33:53+08', '0000021-00000000000000000000000000000001', '2023-10-16 14:35:52+08', '0000021-00000000000000000000000000000001', 'appIntro', '美乐低代码系统是一种创新的开发平台，旨在帮助企业快速构建应用程序，完成信息化建设，降低开发成本。它提供了一套直观易用的可视化开发工具和拖拽式组件，使开发人员能够以简单的方式创建应用程序的用户界面和业务流程。', '美乐低代码简介-美乐低代码简介-美乐低代码简介-美乐低代码简介-美乐低代码简介');
INSERT INTO "t_system_setting" VALUES (27, '0000007-50ece946758811ebb21e1cbfc037aa83', '2023-11-01 15:16:52+08', '0000021-00000000000000000000000000000001', '2023-11-01 15:16:55+08', '0000021-00000000000000000000000000000001', 'sqlVersion', '1.1.37', '0.1.1');
INSERT INTO "t_system_setting" VALUES (28, '0000007-a008803fba7142fe862eb72bd36eae85', '2023-11-15 17:15:22+08', '0000021-00000000000000000000000000000001', '2023-11-15 17:15:22+08', '0000021-00000000000000000000000000000001', 'todoTaskCorn', '0 0 10 * * ?', '0 0 10 * * ?');
INSERT INTO "t_system_setting" VALUES (29, '0000007-dece6cdae97446dfbc4c4b705139792c', '2023-11-23 16:58:48+08', '0000021-00000000000000000000000000000001', '2023-11-23 16:58:44+08', '0000021-00000000000000000000000000000001', 'cloudStorage', '{"openStatus":false}', '{"openStatus":false}');
INSERT INTO "t_system_setting" VALUES (30, '0000007-dece6cdae97446dfbc4c4b705139795c', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', 'dingTalk', '{"openStatus":false,"dingTalkAppKey":null,"dingTalkAppSecret":null,"dingTalkAgentId":null}', '{"openStatus":false,"dingTalkAppKey":null,"dingTalkAppSecret":null,"dingTalkAgentId":null}');
INSERT INTO "t_system_setting" VALUES (31, '0000007-dece6cdae97446dfbc4c4b705139796c', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', 'homeURL', 'http://localhost', 'http://localhost');
INSERT INTO "t_system_setting" VALUES (32, '0000007-966ffa8cd74346938ca4b32aad06d42a', '2023-12-13 14:15:49+08', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33+08', '0000021-00000000000000000000000000000001', 'autoBackup', 'true', 'true');
INSERT INTO "t_system_setting" VALUES (33, '0000007-be5281baccf8487db7c872948892d2ec', '2023-12-13 14:15:49+08', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33+08', '0000021-00000000000000000000000000000001', 'backupOverdueDay', '30', '30');
INSERT INTO "t_system_setting" VALUES (34, '0000007-9788228c04c742efa922b88080867d24', '2023-12-13 14:15:49+08', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33+08', '0000021-00000000000000000000000000000001', 'backupCycle', '1', '1');
INSERT INTO "t_system_setting" VALUES (35, '0000007-dece6cdae97446dfbc4c4b705139797c', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', 'wxWork', NULL, '{"openStatus":false,"wxWorkCorpId":null,"wxWorkAgentId":null,"wxWorkCorpSecret":null}');
INSERT INTO "t_system_setting" VALUES (36, '0000007-dece6cdae97446dfbc4c4b70513979ag', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-05-22 10:55:54+08', '0000021-00000000000000000000000000000001', 'wechatMiniApp', '{"openStatus":false,"appId":null,"appSecret":null}', '{"openStatus":false,"appId":null,"appSecret":null}');
INSERT INTO "t_system_setting" VALUES (37, '0000007-dece6cdae97446dfbc4c4b7051397001', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'mobilePhoneLogin', 'false', 'false');
INSERT INTO "t_system_setting" VALUES (38, '0000007-77eae64758f84d0587fad93dd5d8365f', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'mobileTableStyleType', 'list', 'list');
INSERT INTO "t_system_setting" VALUES (39, '0000007-b2ee387d4e5a4e72b2a4577642eebeca', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'mobileTableButtonIsShow', '1', '1');
INSERT INTO "t_system_setting" VALUES (40, '0000007-6afd6dbe13ac4d2fbf9afc8bc55d5055', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'mobileStagingStyleType', 'pane', 'pane');
INSERT INTO "t_system_setting" VALUES (41, '0000007-69d4445c5cab4cc48c04d625cbde06f7', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'mobileStagingIconBgc', '', '');
INSERT INTO "t_system_setting" VALUES (42, '0000007-1a420743fb32407fbc76accefb1243cd', '2023-11-24 15:00:00+08', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43+08', '0000021-00000000000000000000000000000001', 'verificationCodeLogin', '0', '0');




-- ----------------------------
-- Records of t_tag_item
-- ----------------------------
INSERT INTO "t_tag_item" VALUES (1, '0000004-4bc3957014f2479784fbb53c064307c1', 'TodoTask', 'remindType', '通知', 1, '2023-11-01 11:59:21+08');
INSERT INTO "t_tag_item" VALUES (2, '0000004-d9d44c5ad77845fda140f2758ad73411', 'TodoTask', 'remindType', '短信', 2, '2023-11-01 11:59:21+08');
INSERT INTO "t_tag_item" VALUES (3, '0000004-ba5dbce6e2a94f9398dc8db5cb5b2f9e', 'TodoTask', 'remindType', '邮件', 3, '2023-11-01 11:59:21+08');



-- ----------------------------
-- Records of t_team
-- ----------------------------
INSERT INTO "t_team" VALUES (1, '0000024-4282ab63811645c483d1bff3318a013a', '总部团队', '0000021-00000000000000000000000000000001', 1, '2023-09-22 16:46:56+08', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-10-11 15:02:23+08', '0000021-00000000000000000000000000000001', 0);



-- ----------------------------
-- Records of t_user
-- ----------------------------
INSERT INTO "t_user" VALUES (1, '0000021-00000000000000000000000000000001', '2020-08-24 14:02:44+08', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-02 10:26:40+08', '0000021-00000000000000000000000000000001', 0, '0000022-00000000000000000000000000000001', '系统管理员', 'ddab1f734f6cad338ece9e07785d6a6b', 'admin', 1, 0, '', '', NULL, NULL, NULL, NULL, NULL);


-- ----------------------------
-- Records of t_user
-- ----------------------------
INSERT INTO "t_department" VALUES (1,'0000022-00000000000000000000000000000001', 0, NULL, '公司总部', NULL, NULL, NULL, NULL, NULL);

--
-- Name: t_approval_config_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_approval_config_autoid_seq', 1, true);


--
-- Name: t_approval_flow_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_approval_flow_autoid_seq', 1, true);


--
-- Name: t_approval_history_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_approval_history_autoid_seq', 1, true);


--
-- Name: t_approval_task_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_approval_task_autoid_seq', 1, true);


--
-- Name: t_attachment_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_attachment_autoid_seq', 1, true);


--
-- Name: t_backup_database_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_backup_database_autoid_seq', 1, true);


--
-- Name: t_chart_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_chart_autoid_seq', 1, true);


--
-- Name: t_data_list_view_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_data_list_view_autoid_seq', 1, true);


--
-- Name: t_department_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_department_autoid_seq', 1, true);


--
-- Name: t_external_form_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_external_form_autoid_seq', 1, true);


--
-- Name: t_follow_up_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_follow_up_autoid_seq', 1, true);


--
-- Name: t_form_layout_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_form_layout_autoid_seq', 23, true);


--
-- Name: t_layout_config_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_layout_config_autoid_seq', 81, true);


--
-- Name: t_login_log_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_login_log_autoid_seq', 2, true);


--
-- Name: t_meta_api_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_meta_api_autoid_seq', 1, true);


--
-- Name: t_meta_entity_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_meta_entity_autoid_seq', 170, true);


--
-- Name: t_meta_field_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_meta_field_autoid_seq', 1628, true);


--
-- Name: t_notification_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_notification_autoid_seq', 1, true);


--
-- Name: t_option_item_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_option_item_autoid_seq', 458, true);


--
-- Name: t_recycle_bin_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_recycle_bin_autoid_seq', 1, true);


--
-- Name: t_reference_cache_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_reference_cache_autoid_seq', 13, true);


--
-- Name: t_reference_list_map_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_reference_list_map_autoid_seq', 840, true);


--
-- Name: t_report_config_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_report_config_autoid_seq', 1, true);


--
-- Name: t_revision_history_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_revision_history_autoid_seq', 1, true);


--
-- Name: t_role_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_role_autoid_seq', 1, true);


--
-- Name: t_router_menu_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_router_menu_autoid_seq', 1, true);


--
-- Name: t_share_access_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_share_access_autoid_seq', 1, true);


--
-- Name: t_status_item_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_status_item_autoid_seq', 28, true);


--
-- Name: t_system_setting_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_system_setting_autoid_seq', 42, true);


--
-- Name: t_tag_item_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_tag_item_autoid_seq', 3, true);


--
-- Name: t_team_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_team_autoid_seq', 1, true);


--
-- Name: t_todo_task_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_todo_task_autoid_seq', 1, true);


--
-- Name: t_transform_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_transform_autoid_seq', 1, true);


--
-- Name: t_trigger_config_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_trigger_config_autoid_seq', 1, true);


--
-- Name: t_trigger_log_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_trigger_log_autoid_seq', 1, true);


--
-- Name: t_user_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_user_autoid_seq', 1, true);


--
-- Name: t_yanshishiti_autoid_seq; Type: SEQUENCE SET; Schema: public; Owner: postgres
--

SELECT pg_catalog.setval('public.t_yanshishiti_autoid_seq', 1, true);


--
-- Name: t_approval_config idx_18791_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_config
    ADD CONSTRAINT idx_18791_primary PRIMARY KEY (autoid);


--
-- Name: t_approval_flow idx_18806_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_flow
    ADD CONSTRAINT idx_18806_primary PRIMARY KEY (autoid);


--
-- Name: t_approval_history idx_18814_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_history
    ADD CONSTRAINT idx_18814_primary PRIMARY KEY (autoid);


--
-- Name: t_approval_task idx_18827_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_approval_task
    ADD CONSTRAINT idx_18827_primary PRIMARY KEY (autoid);


--
-- Name: t_attachment idx_18840_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_attachment
    ADD CONSTRAINT idx_18840_primary PRIMARY KEY (autoid);


--
-- Name: t_backup_database idx_18848_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_backup_database
    ADD CONSTRAINT idx_18848_primary PRIMARY KEY (autoid);


--
-- Name: t_chart idx_18856_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_chart
    ADD CONSTRAINT idx_18856_primary PRIMARY KEY (autoid);


--
-- Name: t_data_list_view idx_18864_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_data_list_view
    ADD CONSTRAINT idx_18864_primary PRIMARY KEY (autoid);


--
-- Name: t_department idx_18871_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_department
    ADD CONSTRAINT idx_18871_primary PRIMARY KEY (autoid);


--
-- Name: t_external_form idx_18879_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_external_form
    ADD CONSTRAINT idx_18879_primary PRIMARY KEY (autoid);


--
-- Name: t_follow_up idx_18885_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_follow_up
    ADD CONSTRAINT idx_18885_primary PRIMARY KEY (autoid);


--
-- Name: t_form_layout idx_18893_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_form_layout
    ADD CONSTRAINT idx_18893_primary PRIMARY KEY (autoid);


--
-- Name: t_layout_config idx_18900_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_layout_config
    ADD CONSTRAINT idx_18900_primary PRIMARY KEY (autoid);


--
-- Name: t_login_log idx_18908_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_login_log
    ADD CONSTRAINT idx_18908_primary PRIMARY KEY (autoid);


--
-- Name: t_meta_api idx_18916_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_api
    ADD CONSTRAINT idx_18916_primary PRIMARY KEY (autoid);


--
-- Name: t_meta_entity idx_18922_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_entity
    ADD CONSTRAINT idx_18922_primary PRIMARY KEY (autoid);


--
-- Name: t_meta_field idx_18929_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_meta_field
    ADD CONSTRAINT idx_18929_primary PRIMARY KEY (autoid);


--
-- Name: t_notification idx_18938_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_notification
    ADD CONSTRAINT idx_18938_primary PRIMARY KEY (autoid);


--
-- Name: t_option_item idx_18949_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_option_item
    ADD CONSTRAINT idx_18949_primary PRIMARY KEY (autoid);


--
-- Name: t_recycle_bin idx_18958_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_recycle_bin
    ADD CONSTRAINT idx_18958_primary PRIMARY KEY (autoid);


--
-- Name: t_reference_cache idx_18965_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_reference_cache
    ADD CONSTRAINT idx_18965_primary PRIMARY KEY (autoid);


--
-- Name: t_reference_list_map idx_18970_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_reference_list_map
    ADD CONSTRAINT idx_18970_primary PRIMARY KEY (autoid);


--
-- Name: t_report_config idx_18975_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_report_config
    ADD CONSTRAINT idx_18975_primary PRIMARY KEY (autoid);


--
-- Name: t_revision_history idx_18984_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_revision_history
    ADD CONSTRAINT idx_18984_primary PRIMARY KEY (autoid);


--
-- Name: t_role idx_18992_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_role
    ADD CONSTRAINT idx_18992_primary PRIMARY KEY (autoid);


--
-- Name: t_router_menu idx_19000_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_router_menu
    ADD CONSTRAINT idx_19000_primary PRIMARY KEY (autoid);


--
-- Name: t_share_access idx_19008_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_share_access
    ADD CONSTRAINT idx_19008_primary PRIMARY KEY (autoid);


--
-- Name: t_status_item idx_19014_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_status_item
    ADD CONSTRAINT idx_19014_primary PRIMARY KEY (autoid);


--
-- Name: t_system_setting idx_19020_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_system_setting
    ADD CONSTRAINT idx_19020_primary PRIMARY KEY (autoid);


--
-- Name: t_tag_item idx_19027_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_tag_item
    ADD CONSTRAINT idx_19027_primary PRIMARY KEY (autoid);


--
-- Name: t_team idx_19035_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_team
    ADD CONSTRAINT idx_19035_primary PRIMARY KEY (autoid);


--
-- Name: t_todo_task idx_19042_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_todo_task
    ADD CONSTRAINT idx_19042_primary PRIMARY KEY (autoid);


--
-- Name: t_transform idx_19050_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_transform
    ADD CONSTRAINT idx_19050_primary PRIMARY KEY (autoid);


--
-- Name: t_trigger_config idx_19058_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_trigger_config
    ADD CONSTRAINT idx_19058_primary PRIMARY KEY (autoid);


--
-- Name: t_trigger_log idx_19066_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_trigger_log
    ADD CONSTRAINT idx_19066_primary PRIMARY KEY (autoid);


--
-- Name: t_user idx_19074_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_user
    ADD CONSTRAINT idx_19074_primary PRIMARY KEY (autoid);


--
-- Name: t_yanshishiti idx_19082_primary; Type: CONSTRAINT; Schema: public; Owner: postgres
--

ALTER TABLE ONLY public.t_yanshishiti
    ADD CONSTRAINT idx_19082_primary PRIMARY KEY (autoid);


--
-- Name: idx_18791_approvalconfigid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18791_approvalconfigid ON public.t_approval_config USING btree (approvalconfigid);


--
-- Name: idx_18791_entitycode; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18791_entitycode ON public.t_approval_config USING btree (entitycode);


--
-- Name: idx_18791_flowid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18791_flowid ON public.t_approval_config USING btree (approvalflowid);


--
-- Name: idx_18806_approvalconfigid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18806_approvalconfigid ON public.t_approval_flow USING btree (approvalconfigid);


--
-- Name: idx_18806_approvalflowid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18806_approvalflowid ON public.t_approval_flow USING btree (approvalflowid);


--
-- Name: idx_18814_approvalflowid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18814_approvalflowid ON public.t_approval_history USING btree (approvalhistoryid);


--
-- Name: idx_18814_approvaltaskid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18814_approvaltaskid ON public.t_approval_history USING btree (approvaltaskid);


--
-- Name: idx_18827_approvalflowid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18827_approvalflowid ON public.t_approval_task USING btree (approvalflowid);


--
-- Name: idx_18827_approvaltaskid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18827_approvaltaskid ON public.t_approval_task USING btree (approvaltaskid);


--
-- Name: idx_18840_attachment_attachmentid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18840_attachment_attachmentid ON public.t_attachment USING btree (attachmentid);


--
-- Name: idx_18840_attachment_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18840_attachment_isdeleted ON public.t_attachment USING btree (isdeleted);


--
-- Name: idx_18848_backupdatabaseid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18848_backupdatabaseid ON public.t_backup_database USING btree (backupdatabaseid);


--
-- Name: idx_18848_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18848_isdeleted ON public.t_backup_database USING btree (isdeleted);


--
-- Name: idx_18856_chartid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18856_chartid ON public.t_chart USING btree (chartid);


--
-- Name: idx_18856_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18856_isdeleted ON public.t_chart USING btree (isdeleted);


--
-- Name: idx_18856_ownerdepartment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18856_ownerdepartment ON public.t_chart USING btree (ownerdepartment);


--
-- Name: idx_18856_owneruser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18856_owneruser ON public.t_chart USING btree (owneruser);


--
-- Name: idx_18864_datalistviewid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18864_datalistviewid ON public.t_data_list_view USING btree (datalistviewid);


--
-- Name: idx_18864_entitycode_viewname; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18864_entitycode_viewname ON public.t_data_list_view USING btree (entitycode, viewname);


--
-- Name: idx_18871_departmentid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18871_departmentid ON public.t_department USING btree (departmentid);


--
-- Name: idx_18871_parentdepartmentid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18871_parentdepartmentid ON public.t_department USING btree (parentdepartmentid);


--
-- Name: idx_18879_externalformid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18879_externalformid ON public.t_external_form USING btree (externalformid);


--
-- Name: idx_18879_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18879_isdeleted ON public.t_external_form USING btree (isdeleted);


--
-- Name: idx_18885_followupid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18885_followupid ON public.t_follow_up USING btree (followupid);


--
-- Name: idx_18885_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18885_isdeleted ON public.t_follow_up USING btree (isdeleted);


--
-- Name: idx_18885_recordid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18885_recordid ON public.t_follow_up USING btree (recordid);


--
-- Name: idx_18893_formlayoutid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18893_formlayoutid ON public.t_form_layout USING btree (formlayoutid);


--
-- Name: idx_18893_layoutname_entitycode; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18893_layoutname_entitycode ON public.t_form_layout USING btree (layoutname, entitycode);


--
-- Name: idx_18900_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18900_isdeleted ON public.t_layout_config USING btree (isdeleted);


--
-- Name: idx_18900_layoutconfigid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18900_layoutconfigid ON public.t_layout_config USING btree (layoutconfigid);


--
-- Name: idx_18900_ownerdepartment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18900_ownerdepartment ON public.t_layout_config USING btree (ownerdepartment);


--
-- Name: idx_18900_owneruser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18900_owneruser ON public.t_layout_config USING btree (owneruser);


--
-- Name: idx_18908_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18908_isdeleted ON public.t_login_log USING btree (isdeleted);


--
-- Name: idx_18908_loginlogid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18908_loginlogid ON public.t_login_log USING btree (loginlogid);


--
-- Name: idx_18916_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18916_isdeleted ON public.t_meta_api USING btree (isdeleted);


--
-- Name: idx_18916_metaapiid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18916_metaapiid ON public.t_meta_api USING btree (metaapiid);


--
-- Name: idx_18922_entitycode; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18922_entitycode ON public.t_meta_entity USING btree (entitycode);


--
-- Name: idx_18922_entitycodeunique; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18922_entitycodeunique ON public.t_meta_entity USING btree (entitycode);


--
-- Name: idx_18922_entityid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18922_entityid ON public.t_meta_entity USING btree (entityid);


--
-- Name: idx_18922_mainentity; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18922_mainentity ON public.t_meta_entity USING btree (mainentity);


--
-- Name: idx_18922_name; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18922_name ON public.t_meta_entity USING btree (name);


--
-- Name: idx_18922_tags; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18922_tags ON public.t_meta_entity USING btree (tags);


--
-- Name: idx_18929_defaultmemberoflistflag; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_defaultmemberoflistflag ON public.t_meta_field USING btree (defaultmemberoflistflag);


--
-- Name: idx_18929_displayorder; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_displayorder ON public.t_meta_field USING btree (displayorder);


--
-- Name: idx_18929_entitycode_name; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18929_entitycode_name ON public.t_meta_field USING btree (entitycode, name);


--
-- Name: idx_18929_entityid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_entityid ON public.t_meta_field USING btree (entitycode);


--
-- Name: idx_18929_fieldid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18929_fieldid ON public.t_meta_field USING btree (fieldid);


--
-- Name: idx_18929_idfieldflag; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_idfieldflag ON public.t_meta_field USING btree (idfieldflag);


--
-- Name: idx_18929_maindetailfieldflag; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_maindetailfieldflag ON public.t_meta_field USING btree (maindetailfieldflag);


--
-- Name: idx_18929_name; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_name ON public.t_meta_field USING btree (name);


--
-- Name: idx_18929_namefieldflag; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18929_namefieldflag ON public.t_meta_field USING btree (namefieldflag);


--
-- Name: idx_18938_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18938_isdeleted ON public.t_notification USING btree (isdeleted);


--
-- Name: idx_18938_notificationid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18938_notificationid ON public.t_notification USING btree (notificationid);


--
-- Name: idx_18938_touser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18938_touser ON public.t_notification USING btree (touser);


--
-- Name: idx_18949_entityname_fieldname; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18949_entityname_fieldname ON public.t_option_item USING btree (entityname, fieldname);


--
-- Name: idx_18949_entityname_fieldname_label; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18949_entityname_fieldname_label ON public.t_option_item USING btree (entityname, fieldname, label);


--
-- Name: idx_18949_entityname_fieldname_value; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18949_entityname_fieldname_value ON public.t_option_item USING btree (entityname, fieldname, value);


--
-- Name: idx_18949_optionitemid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18949_optionitemid ON public.t_option_item USING btree (optionitemid);


--
-- Name: idx_18958_recyclebinid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18958_recyclebinid ON public.t_recycle_bin USING btree (recyclebinid);


--
-- Name: idx_18965_cacheid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18965_cacheid ON public.t_reference_cache USING btree (cacheid);


--
-- Name: idx_18965_referenceid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18965_referenceid ON public.t_reference_cache USING btree (referenceid);


--
-- Name: idx_18970_entityname_fieldname_objectid_toid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18970_entityname_fieldname_objectid_toid ON public.t_reference_list_map USING btree (entityname, fieldname, objectid, toid);


--
-- Name: idx_18970_mapid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18970_mapid ON public.t_reference_list_map USING btree (mapid);


--
-- Name: idx_18970_objectid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18970_objectid ON public.t_reference_list_map USING btree (objectid);


--
-- Name: idx_18970_to; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18970_to ON public.t_reference_list_map USING btree (toid);


--
-- Name: idx_18975_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18975_isdeleted ON public.t_report_config USING btree (isdeleted);


--
-- Name: idx_18975_reportconfigid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18975_reportconfigid ON public.t_report_config USING btree (reportconfigid);


--
-- Name: idx_18984_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18984_isdeleted ON public.t_revision_history USING btree (isdeleted);


--
-- Name: idx_18984_revisionhistoryid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18984_revisionhistoryid ON public.t_revision_history USING btree (revisionhistoryid);


--
-- Name: idx_18992_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_18992_isdeleted ON public.t_role USING btree (isdeleted);


--
-- Name: idx_18992_roleid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_18992_roleid ON public.t_role USING btree (roleid);


--
-- Name: idx_19000_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19000_isdeleted ON public.t_router_menu USING btree (isdeleted);


--
-- Name: idx_19000_routermenuid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19000_routermenuid ON public.t_router_menu USING btree (routermenuid);


--
-- Name: idx_19008_shareaccessid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19008_shareaccessid ON public.t_share_access USING btree (shareaccessid);


--
-- Name: idx_19008_shareto; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19008_shareto ON public.t_share_access USING btree (shareto);


--
-- Name: idx_19014_fieldname; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19014_fieldname ON public.t_status_item USING btree (fieldname);


--
-- Name: idx_19014_fieldname_value; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19014_fieldname_value ON public.t_status_item USING btree (fieldname, value);


--
-- Name: idx_19014_statusitemid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19014_statusitemid ON public.t_status_item USING btree (statusitemid);


--
-- Name: idx_19020_settingname; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19020_settingname ON public.t_system_setting USING btree (settingname);


--
-- Name: idx_19020_systemsettingid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19020_systemsettingid ON public.t_system_setting USING btree (systemsettingid);


--
-- Name: idx_19027_entityname_fieldname; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19027_entityname_fieldname ON public.t_tag_item USING btree (entityname, fieldname);


--
-- Name: idx_19027_entityname_fieldname_value; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19027_entityname_fieldname_value ON public.t_tag_item USING btree (entityname, fieldname, value);


--
-- Name: idx_19027_tagitemid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19027_tagitemid ON public.t_tag_item USING btree (tagitemid);


--
-- Name: idx_19035_disabled; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19035_disabled ON public.t_team USING btree (disabled);


--
-- Name: idx_19035_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19035_isdeleted ON public.t_team USING btree (isdeleted);


--
-- Name: idx_19035_ownerdepartment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19035_ownerdepartment ON public.t_team USING btree (ownerdepartment);


--
-- Name: idx_19035_owneruser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19035_owneruser ON public.t_team USING btree (owneruser);


--
-- Name: idx_19035_teamid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19035_teamid ON public.t_team USING btree (teamid);


--
-- Name: idx_19042_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19042_isdeleted ON public.t_todo_task USING btree (isdeleted);


--
-- Name: idx_19042_recordid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19042_recordid ON public.t_todo_task USING btree (recordid);


--
-- Name: idx_19042_tododate; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19042_tododate ON public.t_todo_task USING btree (tododate);


--
-- Name: idx_19042_todotaskid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19042_todotaskid ON public.t_todo_task USING btree (todotaskid);


--
-- Name: idx_19050_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19050_isdeleted ON public.t_transform USING btree (isdeleted);


--
-- Name: idx_19050_transformid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19050_transformid ON public.t_transform USING btree (transformid);


--
-- Name: idx_19058_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19058_isdeleted ON public.t_trigger_config USING btree (isdeleted);


--
-- Name: idx_19058_triggerconfigid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19058_triggerconfigid ON public.t_trigger_config USING btree (triggerconfigid);


--
-- Name: idx_19066_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19066_isdeleted ON public.t_trigger_log USING btree (isdeleted);


--
-- Name: idx_19066_triggerexecutelogid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19066_triggerexecutelogid ON public.t_trigger_log USING btree (triggerlogid);


--
-- Name: idx_19074_disabled; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19074_disabled ON public.t_user USING btree (disabled);


--
-- Name: idx_19074_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19074_isdeleted ON public.t_user USING btree (isdeleted);


--
-- Name: idx_19074_ownerdepartment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19074_ownerdepartment ON public.t_user USING btree (ownerdepartment);


--
-- Name: idx_19074_owneruser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19074_owneruser ON public.t_user USING btree (owneruser);


--
-- Name: idx_19074_userid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19074_userid ON public.t_user USING btree (userid);


--
-- Name: idx_19082_isdeleted; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19082_isdeleted ON public.t_yanshishiti USING btree (isdeleted);


--
-- Name: idx_19082_ownerdepartment; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19082_ownerdepartment ON public.t_yanshishiti USING btree (ownerdepartment);


--
-- Name: idx_19082_owneruser; Type: INDEX; Schema: public; Owner: postgres
--

CREATE INDEX idx_19082_owneruser ON public.t_yanshishiti USING btree (owneruser);


--
-- Name: idx_19082_yanshishitiid; Type: INDEX; Schema: public; Owner: postgres
--

CREATE UNIQUE INDEX idx_19082_yanshishitiid ON public.t_yanshishiti USING btree (yanshishitiid);


--
-- Name: t_option_item on_update_current_timestamp; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER on_update_current_timestamp BEFORE UPDATE ON public.t_option_item FOR EACH ROW EXECUTE FUNCTION public.on_update_current_timestamp_t_option_item();


--
-- Name: t_reference_cache on_update_current_timestamp; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER on_update_current_timestamp BEFORE UPDATE ON public.t_reference_cache FOR EACH ROW EXECUTE FUNCTION public.on_update_current_timestamp_t_reference_cache();


--
-- Name: t_reference_list_map on_update_current_timestamp; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER on_update_current_timestamp BEFORE UPDATE ON public.t_reference_list_map FOR EACH ROW EXECUTE FUNCTION public.on_update_current_timestamp_t_reference_list_map();


--
-- Name: t_status_item on_update_current_timestamp; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER on_update_current_timestamp BEFORE UPDATE ON public.t_status_item FOR EACH ROW EXECUTE FUNCTION public.on_update_current_timestamp_t_status_item();


--
-- Name: t_tag_item on_update_current_timestamp; Type: TRIGGER; Schema: public; Owner: postgres
--

CREATE TRIGGER on_update_current_timestamp BEFORE UPDATE ON public.t_tag_item FOR EACH ROW EXECUTE FUNCTION public.on_update_current_timestamp_t_tag_item();


--
-- PostgreSQL database dump complete
--

