--version: 1.1.54
-- 增加编码单选项，级联选项相关表
CREATE TABLE "t_code_option_item" (
                                      "autoId" INT IDENTITY(1,1) NOT NULL,
                                      "codeOptionItemId" VARCHAR(40) NOT NULL,
                                      "entityName" VARCHAR(150) NOT NULL,
                                      "fieldName" VARCHAR(150) NOT NULL,
                                      "value" VARCHAR(190) NOT NULL,
                                      "label" VARCHAR(190) NOT NULL,
                                      "displayOrder" SMALLINT NOT NULL DEFAULT 0,
                                      "systemFlag" SMALLINT NOT NULL DEFAULT 0,
                                      "timestamp" TIMESTAMP NOT NULL DEFAULT SYSTIMESTAMP,
                                      PRIMARY KEY ("autoId"),
                                      CONSTRAINT "t_code_option_item_uk_entity_field_value" UNIQUE ("entityName", "fieldName", "value"),
                                      CONSTRAINT "t_code_option_item_uk_code_item_id" UNIQUE ("codeOptionItemId"),
                                      CONSTRAINT "t_code_option_item_uk_entity_field_label" UNIQUE ("entityName", "fieldName", "label")
);

CREATE INDEX "t_code_option_item_idx_entity_field" ON "t_code_option_item"("entityName", "fieldName");

COMMENT ON TABLE "t_code_option_item" IS '编码单选项表';

COMMENT ON COLUMN "t_code_option_item"."systemFlag" IS '1为系统选项，禁用修改';

INSERT INTO "t_meta_entity" ("entityId", "name", "label", "physicalName", "entityCode", "appAbbr", "detailEntityFlag", "mainEntity", "layoutable", "listable", "authorizable", "shareable", "assignable", "tags", "extraAttrs", "installed")
VALUES ('0000001-a94c0489e93046e6b4f38930540e7747', 'CodeOptionItem', '编码单选项', 't_code_option_item', 70, '', 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, 0);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-a617bc2a219c4207b393871edf5a11dd', 70, 'systemFlag', '系统选项', 'systemFlag', 'Integer', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '[]', '{}', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-21ebd53ec98243b19131db06e17a4936', 70, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-518d88157ad54584a58f82e845210c83', 70, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-2bd1a05f5ed845d8947ac4e819f56a9c', 70, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-5f5d9b74066f4ca18a2169bd47055958', 70, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-cf6f9eff91ba44a3a059582c5f7f2328', 70, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-44e4393d8d2245cd87d872f0ee0a8ae5', 70, 'codeOptionItemId', 'id主键', 'codeOptionItemId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);

CREATE TABLE "t_cascader_option_item" (
                                          "autoId" INT IDENTITY(1,1) NOT NULL,
                                          "cascaderOptionItem" VARCHAR(40) NOT NULL,
                                          "entityName" VARCHAR(150) NOT NULL,
                                          "fieldName" VARCHAR(150) NOT NULL,
                                          "value" VARCHAR(190) NOT NULL,
                                          "label" VARCHAR(190) NOT NULL,
                                          "parentValue" VARCHAR(190) NOT NULL,
                                          "displayOrder" SMALLINT NOT NULL DEFAULT 0,
                                          "systemFlag" SMALLINT NOT NULL DEFAULT 0,
                                          "timestamp" TIMESTAMP NOT NULL DEFAULT SYSTIMESTAMP,
                                          PRIMARY KEY ("autoId"),
                                          CONSTRAINT "t_cascader_option_item_uk_entity_field_value" UNIQUE ("entityName", "fieldName", "value"),
                                          CONSTRAINT "t_cascader_option_item_uk_cascader_item" UNIQUE ("cascaderOptionItem")
);

CREATE INDEX "t_cascader_option_item_" ON "t_cascader_option_item"("entityName", "fieldName");

COMMENT ON TABLE "t_cascader_option_item" IS '级联选项表';

COMMENT ON COLUMN "t_cascader_option_item"."systemFlag" IS '1为系统选项，禁用修改';

INSERT INTO "t_meta_entity" ("entityId", "name", "label", "physicalName", "entityCode", "appAbbr", "detailEntityFlag", "mainEntity", "layoutable", "listable", "authorizable", "shareable", "assignable", "tags", "extraAttrs", "installed")
VALUES ('0000001-7a12868a74e34167878e4127abc4a979', 'CascaderOptionItem', '级联选项', 't_code_option_item', 71, '', 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, 0);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-0cb0b19391ac409584bfb4741a16657f', 71, 'systemFlag', '系统选项', 'systemFlag', 'Integer', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '[]', '{}', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-0a8c9d8ff4e341f8a626608a6b96884e', 71, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-186b9a5358174bc1a386b774d1fcfd2c', 71, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-7764aa82572645c2b60b96a6529d604d', 71, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-6ee790a8ab98426e903a4011db27a027', 71, 'parentValue', '父级选项值', 'parentValue', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-51e2bc07aa6a4afe91569a13fda30fd1', 71, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-d583d9303cdc4c9e9d52dde7932a074e', 71, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-151b92f4090f436cb341417e58ab1b9b', 71, 'cascaderOptionItemId', 'id主键', 'cascaderOptionItem', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);


--version: 1.1.53
-- 详情页table位置
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue")
VALUES ('0000007-dcddbcacdbe14ebfaac026227f33ab62', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'detailTabsPosition', 'top', 'top');

--version: 1.1.52
-- 会话指纹验证
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue")
VALUES ('0000007-0ca41d3af13e450c8857701bea941f6a', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'sessionFingerprintCheck', 'false', 'false');

--version: 1.1.51
-- 单点登录
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue")
VALUES ('0000007-202af2c2db65423e8aeab2fe581a6720', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'singleLoginSwitch', 'false', 'false');

--version: 1.1.50
-- 岗位相关
CREATE TABLE "t_job_position" (
          "autoId" INT NOT NULL IDENTITY(1,1),
          "jobPositionId" CHAR(40) NOT NULL,
          "createdOn" DATETIME NOT NULL,
          "createdBy" CHAR(40) NOT NULL,
          "modifiedOn" DATETIME,
          "modifiedBy" CHAR(40),
          "isDeleted" TINYINT DEFAULT 0,
          "jobTitle" VARCHAR(200) COMMENT '岗位',
          "department" CHAR(40) COMMENT '所属部门',
          "jobDescription" TEXT COMMENT '岗位介绍',
          "displayOrder" INT COMMENT '排序',
          PRIMARY KEY ("autoId"),
          CONSTRAINT "Job_jobId" UNIQUE ("jobPositionId")
);

CREATE INDEX "Job_isDeleted" ON "t_job_position"("isDeleted");

INSERT INTO "t_meta_entity" ("entityId", "name", "label", "physicalName", "entityCode", "appAbbr", "detailEntityFlag", "mainEntity", "layoutable", "listable", "authorizable", "shareable", "assignable", "tags", "extraAttrs", "installed")
VALUES ('0000001-5dba39a6c4a14363bc13b1a749603f3d', 'JobPosition', '岗位', 't_job_position', 90, NULL, 0, NULL, 1, 1, 0, 0, 0, '', NULL, 0);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-633b6972c49846569ee1ddfaf9489c48', 90, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-058d1177dc454c818a13f943e3765a31', 90, 'jobDescription', '岗位介绍', 'jobDescription', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-b3b9cf324b7f4acdb892f1eba3ac6a20', 90, 'department', '所属部门', 'department', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'Department,', '[{"entityName":"Department","fieldList":["departmentName","departmentOwnerUser"],"virtualFields":[],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-4893eac19c5444e3a7fd0242ba34cd5b', 90, 'jobTitle', '岗位', 'jobTitle', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-40f9bc1a4fbf4a4382f5ebd7bf4a1bb4', 90, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-c50728fa36db412daf775a886b26bc9d', 90, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-1cc226db232e46b8b351d663aee698c0', 90, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-008b582e57a84c50bd2a6bfffdefe103', 90, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-e7c07aec37b54d46b837139c0106e0bd', 90, 'jobPositionId', 'id主键', 'jobPositionId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue")
VALUES ('0000007-b8188c97963d4600a4a16a50ab7ecaf6', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'openJobPosition', 'false', 'false');

INSERT INTO "t_form_layout" ("formLayoutId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "layoutName", "entityCode", "layoutJson", "shareTo")
VALUES ('0000008-f8d44581131e477bab7b2334acd7af8b', '2025-04-18 13:37:05', '0000021-00000000000000000000000000000001', '2025-04-18 13:37:36', '0000021-00000000000000000000000000000001', '默认表单布局', 90, '{"widgetList":[{"key":81267,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"jobTitle","keyNameEnabled":false,"keyName":"","label":"岗位","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":"","qrCodeOnMobileEnabled":false},"nameReadonly":true,"id":"input24318"}],"options":{"name":"gridCol20223","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-20223"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"department","keyNameEnabled":false,"keyName":"","label":"所属部门","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","searchDialogWidth":"520px","useCurrentUser":false,"useCurrentDepartment":false,"fillBackEnabled":false,"fillBackConfig":[],"subFormFillBackConfig":[],"filterConditions":{},"sortField":"","sortFieldLabel":"","sortOrder":"","useTreeDataSelect":true,"treeCascadeFieldName":"parentDepartmentId","treeDataEntityName":"Department","openSearchInPlace":false,"confirmSelect":false,"confirmSelectContent":"","searchFields":[],"disableMultipleSelectionInSubForm":false,"customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":"","onAppendButtonClick":"","onBeforeDialogOpen":"","onRecordSelected":""},"nameReadonly":true,"refUserFlag":false,"refDepartmentFlag":true,"id":"reference60184"}],"options":{"name":"gridCol104632","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-104632"}],"options":{"name":"grid95017","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid95017"},{"key":117920,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"jobDescription","keyNameEnabled":false,"keyName":"","label":"岗位介绍","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":1000,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea69567"}],"options":{"name":"gridCol104889","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":true,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-104889"}],"options":{"name":"grid111159","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid111159"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","h5LabelTop":true,"gridResponsive":true,"size":"","labelAlign":"label-left-align","dashboardGridRowHeight":48,"cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');

ALTER TABLE "t_user"
    ADD COLUMN "jobPosition" CHAR(40) DEFAULT NULL;

COMMENT ON COLUMN "t_user"."jobPosition" IS '岗位';

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs")
VALUES ('0000002-61af571dcc6d4838b7e5eef87af56229', 21, 'jobPosition', '岗位', 'jobPosition', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'JobPosition,', '[{"entityName":"JobPosition","fieldList":["jobTitle","department"],"virtualFields":[],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');


--version: 1.1.49
-- 应用管理相关
alter TABLE "t_recycle_bin"
    modify "entityCode" INT;

alter TABLE "t_meta_entity"
    modify "entityCode" INT;

alter TABLE "t_meta_field"
    modify "entityCode" INT;

ALTER TABLE "t_meta_entity"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_meta_entity"
    ADD COLUMN "installed" INT;

COMMENT ON COLUMN "t_meta_entity"."appAbbr" IS '应用缩写（简称）';

COMMENT ON COLUMN "t_meta_entity"."installed" IS '已安装标志位';

CREATE TABLE "t_app_management"
(
    "autoId" INT IDENTITY(4,1) NOT NULL,
    "appManagementId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "appName" VARCHAR(200) NULL,
    "appAbbr" VARCHAR(200) NULL,
    "startingCode" INT NULL,
    "entityNumber" INT NULL,
    "installPassword" VARCHAR(200) NULL,
    "remarks" TEXT NULL,
    "iconConfig" TEXT NULL,
    "isInstalled" TINYINT NULL
);

SET IDENTITY_INSERT "t_meta_entity" ON;
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","appAbbr","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs","installed") VALUES('0000001-cc7d7cb268c043bb931218334e17b995','AppManagement','应用管理','t_app_management',63,'',0,null,1,1,0,0,0,'',null,0);
SET IDENTITY_INSERT "t_meta_entity" OFF;

SET IDENTITY_INSERT "t_meta_field" ON;
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-aaf5047a0b2d42acb873bbbdb7e1c461',15,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-0b0f3a18785b4575b93315aef1348b7c',57,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-a19680291cb9445382ed7f7b2c038ab9',45,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4fd05c72dd22451ab4ffa034b2201d69',52,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-bb75c861be064dea98290e76c57f7f9a',48,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-0387aa361503482491f9889904565961',30,'appAbbr','所属应用','appAbbr','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-18b94f2fb5b94d24bcb587bf57b04f08',63,'isInstalled','是否安装','isInstalled','Boolean',null,0,0,1,1,0,0,0,1,'',null,'{"validators":[]}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-9547a9ec8f184a488aa0efcf7ea516ed',63,'remarks','备注','remarks','TextArea',null,0,1,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-8d3fca9a43464bad941ff1d899a8868b',63,'iconConfig','图标配置','iconConfig','TextArea',null,0,1,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-6108058876c640a5a2048668b2486a61',63,'installPassword','安装密码','installPassword','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-11fd1edaf73049ee8ea17be48ff36dcd',63,'entityNumber','实体数量','entityNumber','Integer',null,0,0,1,1,0,0,0,1,'',null,'{"maxValue":999999999,"minValue":0,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-9068307fa7774ec9971ef03c0eec594a',63,'startingCode','起始编码','startingCode','Integer',null,0,0,1,1,0,0,0,1,'',null,'{"maxValue":9999999,"minValue":1000,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-82ad407f8b194f5eaa67366f9b757d3a',63,'appAbbr','应用唯一缩写','appAbbr','Text',null,0,0,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":true}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-ec3fb284f8e0490db35725d8b111cf2b',63,'appName','应用名称','appName','Text',null,0,0,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-d6f6737a01424665af04729c93189ad2',63,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-bde2c34778f544a7a8d9e08b20964d37',63,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-3be739ad8c6f4635afd051c3f541c3e6',63,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-7658d3efa9e7475f8d15157c4caaf6f7',63,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-25aa43aa22834ae1af024de8201e6c54',63,'appManagementId','id主键','appManagementId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
SET IDENTITY_INSERT "t_meta_field" OFF;

ALTER TABLE "t_app_management" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_app_management" ADD CONSTRAINT "AppManage_appManageId" UNIQUE("appManagementId") ;

CREATE INDEX "AppManage_isDeleted"
    ON "t_app_management"("isDeleted");

COMMENT ON COLUMN "t_app_management"."appName" IS '应用名称';

COMMENT ON COLUMN "t_app_management"."appAbbr" IS '应用唯一缩写';

COMMENT ON COLUMN "t_app_management"."startingCode" IS '起始编码';

COMMENT ON COLUMN "t_app_management"."entityNumber" IS '实体数量';

COMMENT ON COLUMN "t_app_management"."installPassword" IS '安装密码';

COMMENT ON COLUMN "t_app_management"."remarks" IS '备注';

COMMENT ON COLUMN "t_app_management"."iconConfig" IS '图标配置';

COMMENT ON COLUMN "t_app_management"."isInstalled" IS '是否安装';

ALTER TABLE "t_approval_config"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_layout_config"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_report_config"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_trigger_config"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_chart"
    ADD COLUMN "appAbbr" VARCHAR(200);

ALTER TABLE "t_external_form"
    ADD COLUMN "appAbbr" VARCHAR(200);

COMMENT ON COLUMN "t_approval_config"."appAbbr" IS '所属应用';

COMMENT ON COLUMN "t_layout_config"."appAbbr" IS '所属应用';

COMMENT ON COLUMN "t_report_config"."appAbbr" IS '所属应用';

COMMENT ON COLUMN "t_trigger_config"."appAbbr" IS '所属应用';

COMMENT ON COLUMN "t_chart"."appAbbr" IS '所属应用';

COMMENT ON COLUMN "t_external_form"."appAbbr" IS '所属应用';

--version: 1.1.48
-- 外部数据源相关
CREATE TABLE "t_model_field"
(
    "autoId" INT IDENTITY(164,1) NOT NULL,
    "modelFieldId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "mdOuterDataModelId" CHAR(40) NULL,
    "fieldName" VARCHAR(200) NULL,
    "fieldLabel" VARCHAR(200) NULL
);


CREATE TABLE "t_model_param"
(
    "autoId" INT IDENTITY(14,1) NOT NULL,
    "modelParamId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "mdOuterDataModelId" CHAR(40) NULL,
    "paramLabel" VARCHAR(200) NULL,
    "paramName" VARCHAR(200) NULL,
    "paramType" SMALLINT NULL,
    "isRequired" TINYINT NULL,
    "defaultValue" VARCHAR(200) NULL
);


CREATE TABLE "t_outer_data_model"
(
    "autoId" INT IDENTITY(8,1) NOT NULL,
    "outerDataModelId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "ownerUser" CHAR(40) NOT NULL,
    "ownerDepartment" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "modelName" VARCHAR(200) NULL,
    "dataSource" CHAR(40) NULL,
    "sqlText" TEXT NULL,
    "isDisabled" TINYINT NULL
);


CREATE TABLE "t_outer_data_source"
(
    "autoId" INT IDENTITY(6,1) NOT NULL,
    "outerDataSourceId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "ownerUser" CHAR(40) NOT NULL,
    "ownerDepartment" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "dataSourceName" VARCHAR(200) NULL,
    "dataSourceType" SMALLINT NULL,
    "dataSourceAccount" VARCHAR(200) NULL,
    "dataSourcePassword" VARCHAR(200) NULL,
    "dataSourceUrl" TEXT NULL,
    "isDisabled" TINYINT NULL
);


SET IDENTITY_INSERT "t_form_layout" ON;
INSERT INTO "t_form_layout"("formLayoutId","createdOn","createdBy","modifiedOn","modifiedBy","layoutName","entityCode","layoutJson","shareTo") VALUES('0000008-d7c13cd37f6f4238959e7837b6d69df7',TO_DATE('2025-02-20 13:05:00','YYYY-MM-DD HH24:MI:SS.FF'),'0000021-00000000000000000000000000000001',TO_DATE('2025-02-26 13:45:00','YYYY-MM-DD HH24:MI:SS.FF'),'0000021-00000000000000000000000000000001','默认表单布局',65,'{"widgetList":[{"key":78239,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourceName","keyNameEnabled":false,"keyName":"","label":"数据源名称","labelAlign":"label-center-align","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input45305"}],"options":{"name":"gridCol71693","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-71693"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"select","icon":"select-field","formItemFlag":true,"options":{"name":"dataSourceType","keyNameEnabled":false,"keyName":"","label":"数据源类型","labelAlign":"label-center-align","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"clearable":true,"filterable":false,"allowCreate":false,"remote":false,"automaticDropdown":false,"multiple":false,"multipleLimit":0,"collapseTags":false,"dsEnabled":false,"dsName":"","dataSetName":"","firstOptionAsDefault":false,"labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"mysql","displayOrder":0},{"value":2,"label":"oracle","displayOrder":1},{"value":3,"label":"sqlserver","displayOrder":2},{"value":4,"label":"达梦","displayOrder":3},{"value":5,"label":"postgresql","displayOrder":4}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onRemoteQuery":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"select26384"}],"options":{"name":"gridCol8794","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-8794"}],"options":{"name":"grid89672","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid89672"},{"key":24438,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"radio","icon":"radio-field","formItemFlag":true,"options":{"name":"isDisabled","keyNameEnabled":false,"keyName":"","label":"是否禁用","labelAlign":"label-center-align","columnWidth":"200px","size":"","displayStyle":"inline","buttonStyle":false,"border":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","firstOptionAsDefault":false,"labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":true,"label":"是"},{"value":false,"label":"否"}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":"","defaultValue":false},"nameReadonly":true,"optionItemsReadonly":true,"id":"radio69543"}],"options":{"name":"gridCol107008","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-107008"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[],"options":{"name":"gridCol40410","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-40410"}],"options":{"name":"grid37918","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid37918"},{"key":65716,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"dataSourceUrl","keyNameEnabled":false,"keyName":"","label":"数据库链接","labelAlign":"label-center-align","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":1000,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea63789"}],"options":{"name":"gridCol76286","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":true,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-76286"}],"options":{"name":"grid48160","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid48160"},{"key":78239,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourceAccount","keyNameEnabled":false,"keyName":"","label":"数据库账号","labelAlign":"label-center-align","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input51695"}],"options":{"name":"gridCol58950","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-58950"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourcePassword","keyNameEnabled":false,"keyName":"","label":"数据库密码","labelAlign":"label-center-align","type":"password","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input21493"}],"options":{"name":"gridCol10280","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-10280"}],"options":{"name":"grid15779","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid15779"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","h5LabelTop":true,"gridResponsive":true,"size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}','ALL');

SET IDENTITY_INSERT "t_form_layout" OFF;
SET IDENTITY_INSERT "t_meta_entity" ON;
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-11f295f968ea41d090bd2d8adf7419d7','OuterDataSource','外部数据源','t_outer_data_source',65,0,null,1,1,1,0,0,'',null);
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-b650c55340824c168e3753587db2ee4c','OuterDataModel','数据模型','t_outer_data_model',66,0,null,1,1,1,0,0,'',null);
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-f40bf66fdcb141699f90b9e3117afa9a','ModelParam','数据模型参数','t_model_param',67,1,'OuterDataModel',1,0,0,0,0,'',null);
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-1b3a1f9ed34b470d8daf3d48da02f1e7','ModelField','数据模型查询字段','t_model_field',68,1,'OuterDataModel',1,0,0,0,0,'',null);

SET IDENTITY_INSERT "t_meta_entity" OFF;
SET IDENTITY_INSERT "t_meta_field" ON;
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-239361d2305f4e92b2a2a8e2f454542b',65,'isDisabled','是否禁用','isDisabled','Boolean',null,0,0,1,1,0,0,0,1,'',null,'{"validators":[]}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-cc168dc8f52147e4aab8a0c229f67b16',65,'dataSourceUrl','数据库链接','dataSourceUrl','TextArea',null,0,0,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-ab2427e80dca47a4af9fc58f561229b6',65,'dataSourcePassword','数据库密码','dataSourcePassword','Text',null,0,0,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-b0aee18e622d4ed0999df63fff38976b',65,'dataSourceAccount','数据库账号','dataSourceAccount','Text',null,0,0,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4533e03c8fd04342b02ce4b798b2282e',65,'dataSourceType','数据源类型','dataSourceType','Option',null,0,0,1,1,0,0,0,1,'',null,'{"uniqueness":false,"optionSyncModel":{"entityName":"","fieldName":"","null":true}}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-d730c1307ed649adbfb08c2e8314bd67',65,'dataSourceName','数据源名称','dataSourceName','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-011ed11f5fb54d27aa6507123be27c03',65,'ownerDepartment','所属部门','ownerDepartment','Reference',null,0,0,0,0,0,0,0,0,'Department,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f082cdf2a4a34c02a67c9c56e4ffc5d8',65,'ownerUser','所属用户','ownerUser','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f8697533cb5d4dd19b59c13b0a019e1c',65,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-86b62489db944ae484d34db379ebaf6b',65,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-8b28a21118ea422589e03a49024f8403',65,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-0cc9605beca840df8c962699011b87e5',65,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-9ecf2716f801486398dfe542059eea57',65,'outerDataSourceId','id主键','outerDataSourceId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-fe0d674a47614050b44a37db8877a700',66,'isDisabled','是否禁用','isDisabled','Boolean',null,0,0,1,1,0,0,0,1,'',null,'{"validators":[]}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-8dc389a74fe745d2b4bfc6bf9b917bd2',66,'sqlText','SQL文本','sqlText','TextArea',null,0,0,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-dedf757085264e9b86a9f905b819dc54',66,'dataSource','数据源','dataSource','Reference',null,0,0,1,1,0,0,0,1,'OuterDataSource,','[{"entityName":"OuterDataSource","fieldList":["dataSourceName","dataSourceType"],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]','{"searchDialogWidth":520,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-a93725d275d847cfa7225deb2f4a1069',66,'modelName','模型名称','modelName','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-9bf027630b7c481e8310258e3c7b7203',66,'ownerDepartment','所属部门','ownerDepartment','Reference',null,0,0,0,0,0,0,0,0,'Department,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-36f3634ca2cb4bec8accaacc56c44c12',66,'ownerUser','所属用户','ownerUser','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-604cadf9abfe4349b0fe2dd7263a28b6',66,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-02e2149021534d1c8a2bd3ffefc3bfdc',66,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-31a01ec2e1244065a02bb445f4a6361c',66,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-a9df4c5cc9a9458e9da6344a74afc4b3',66,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-7803703ad96546edaea78382558dd799',66,'outerDataModelId','id主键','outerDataModelId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-0c8a1acf074e4c5fadebb94c41622b2a',67,'defaultValue','默认值','defaultValue','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-77dca39c71744ff6a91ed9d9f837e02c',67,'isRequired','是否必填','isRequired','Boolean',null,0,0,1,1,0,0,0,1,'',null,'{"validators":[]}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-36ea7d4351a342ff861f827f4bf01166',67,'paramType','参数类型','paramType','Option',null,0,0,1,1,0,0,0,1,'',null,'{"uniqueness":false,"optionSyncModel":{"entityName":"","fieldName":"","null":true}}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-b5345800b97a45eca498fe41849ce211',67,'paramName','参数名称','paramName','Text',null,0,0,1,1,0,0,0,1,'','[]','{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-bb9a2c6e7e954bf8af75dba0b0fac87f',67,'paramLabel','参数显示名称','paramLabel','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4b1a4c8b197d4bde92baf1ce21ae2d40',67,'mdOuterDataModelId','主从关联Id','mdOuterDataModelId','Reference',null,0,0,1,0,0,0,1,1,'OuterDataModel,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-dd8911de88954484812f86a58ddb9293',67,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-2abd2dbce7de4de29de478577a06ae42',67,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-98f5e74d6d8641678153ab6cf6cee385',67,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-6c6ac63ab0ab4ea98aecf51855ecd6fe',67,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-c50d503cedd74645a1298a7ba5fad077',67,'modelParamId','id主键','modelParamId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-23e09ec1555d410c9f0052d9793bd2bf',68,'fieldLabel','显示名称','fieldLabel','Text',null,0,1,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-19832310a39846c2aca08be61da73544',68,'fieldName','字段名','fieldName','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}','{"onlyUpdateByTrigger":"false"}');
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-422a4793661d4993879f1a4c146e1b33',68,'mdOuterDataModelId','主从关联Id','mdOuterDataModelId','Reference',null,0,0,1,0,0,0,1,1,'OuterDataModel,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-19c5cab740584d7babf13a6e7aa909b5',68,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f96f886b0baf46be83bbfc60e0e8db5d',68,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-a71bf0987d3d4e8f91549655f15af147',68,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-e3479a37cae94f489a4e3941cc5bc676',68,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-c8bb53b77ab64b98b2cc2743e3a996a1',68,'modelFieldId','id主键','modelFieldId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);

SET IDENTITY_INSERT "t_meta_field" OFF;
SET IDENTITY_INSERT "t_model_field" ON;
SET IDENTITY_INSERT "t_model_field" OFF;
SET IDENTITY_INSERT "t_model_param" ON;
SET IDENTITY_INSERT "t_model_param" OFF;
SET IDENTITY_INSERT "t_option_item" ON;
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-7113956aa35f4b1dabdbbf004abcf27b','ModelParam','paramType',5,'文本(模糊)',4,0,TO_DATE('2025-03-21 16:29:40','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-a81f76076eb64272807887ec84775842','ModelParam','paramType',4,'数字',3,0,TO_DATE('2025-03-21 16:29:33','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-bb3b727aa2c94b7cb83408b3965b4175','ModelParam','paramType',3,'日期',2,0,TO_DATE('2025-03-21 16:29:28','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-452f1335db8e4ab0a017494bede9d00f','ModelParam','paramType',2,'日期时间',1,0,TO_DATE('2025-03-21 16:29:15','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-a56359988d1c4749ba118b4852cf154b','ModelParam','paramType',1,'文本',0,0,TO_DATE('2025-03-05 17:11:45','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-0ef4ad3080854d1b8ddff6d187c5b7df','OuterDataSource','dataSourceType',5,'postgresql',4,0,TO_DATE('2025-02-20 11:46:33','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-9ba807b1aa844d439f8d305cb83bc13a','OuterDataSource','dataSourceType',4,'达梦',3,0,TO_DATE('2025-02-20 11:46:33','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-1138bbab7345415488d7bf33e9fe8685','OuterDataSource','dataSourceType',3,'sqlserver',2,0,TO_DATE('2025-02-20 11:46:33','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-852b8834c5c240269a44afc7df8b9af2','OuterDataSource','dataSourceType',2,'oracle',1,0,TO_DATE('2025-02-20 11:46:33','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_option_item"("optionItemId","entityName","fieldName","value","label","displayOrder","systemFlag","timestamp") VALUES('0000003-a743449d028b47b38ffa1a29dc83fa63','OuterDataSource','dataSourceType',1,'mysql',0,0,TO_DATE('2025-02-20 11:46:33','YYYY-MM-DD HH24:MI:SS.FF'));

SET IDENTITY_INSERT "t_option_item" OFF;
SET IDENTITY_INSERT "t_outer_data_model" ON;
SET IDENTITY_INSERT "t_outer_data_model" OFF;
SET IDENTITY_INSERT "t_outer_data_source" ON;
SET IDENTITY_INSERT "t_outer_data_source" OFF;

ALTER TABLE "t_model_field" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_model_param" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_outer_data_model" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_outer_data_source" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_model_param" ADD CONSTRAINT "ModelParam_modelParamId" UNIQUE("modelParamId") ;

ALTER TABLE "t_outer_data_model" ADD CONSTRAINT "OuterDataModel_outerDataModelId" UNIQUE("outerDataModelId") ;

ALTER TABLE "t_outer_data_source" ADD CONSTRAINT "OuterDataSource_outerDataSourceId" UNIQUE("outerDataSourceId") ;

CREATE INDEX "ModelField_isDeleted"
    ON "t_model_field"("isDeleted");

CREATE INDEX "ModelParam_isDeleted"
    ON "t_model_param"("isDeleted");

CREATE INDEX "OuterDataModel_isDeleted"
    ON "t_outer_data_model"("ownerUser");

CREATE INDEX "OuterDataModel_ownerDepartment"
    ON "t_outer_data_model"("isDeleted");

CREATE INDEX "OuterDataModel_ownerUser"
    ON "t_outer_data_model"("ownerDepartment");

CREATE INDEX "OuterDataSource_isDeleted"
    ON "t_outer_data_source"("ownerUser");

CREATE INDEX "OuterDataSource_ownerDepartment"
    ON "t_outer_data_source"("isDeleted");

CREATE INDEX "OuterDataSource_ownerUser"
    ON "t_outer_data_source"("ownerDepartment");

COMMENT ON COLUMN "t_model_field"."mdOuterDataModelId" IS '主从关联Id';

COMMENT ON COLUMN "t_model_field"."fieldName" IS '字段名';

COMMENT ON COLUMN "t_model_field"."fieldLabel" IS '显示名称';

COMMENT ON COLUMN "t_model_param"."mdOuterDataModelId" IS '主从关联Id';

COMMENT ON COLUMN "t_model_param"."paramLabel" IS '参数显示名称';

COMMENT ON COLUMN "t_model_param"."paramName" IS '参数名称';

COMMENT ON COLUMN "t_model_param"."paramType" IS '参数类型';

COMMENT ON COLUMN "t_model_param"."isRequired" IS '是否必填';

COMMENT ON COLUMN "t_model_param"."defaultValue" IS '默认值';

COMMENT ON COLUMN "t_outer_data_model"."modelName" IS '模型名称';

COMMENT ON COLUMN "t_outer_data_model"."dataSource" IS '数据源';

COMMENT ON COLUMN "t_outer_data_model"."sqlText" IS 'SQL文本';

COMMENT ON COLUMN "t_outer_data_model"."isDisabled" IS '是否禁用';

COMMENT ON COLUMN "t_outer_data_source"."dataSourceName" IS '数据源名称';

COMMENT ON COLUMN "t_outer_data_source"."dataSourceType" IS '数据源类型';

COMMENT ON COLUMN "t_outer_data_source"."dataSourceAccount" IS '数据库账号';

COMMENT ON COLUMN "t_outer_data_source"."dataSourcePassword" IS '数据库密码';

COMMENT ON COLUMN "t_outer_data_source"."dataSourceUrl" IS '数据库链接';

COMMENT ON COLUMN "t_outer_data_source"."isDisabled" IS '是否禁用';


--version: 1.1.47
-- 修改报表禁用字段配置
UPDATE "t_meta_field" SET "updatable" = 1 WHERE "fieldId"= '0000002-64e83f71e4484933aa0e68e97a931c98';

--version: 1.1.46
-- 触发器增加异常抛出配置
ALTER TABLE "t_trigger_config"
    ADD "exceptionThrow" TINYINT DEFAULT 0;

COMMENT ON COLUMN "t_trigger_config"."exceptionThrow" IS '异常抛出';

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-2000066f3805414c98fdf1765a2723c8', 48, 'exceptionThrow', '异常抛出', 'exceptionThrow', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);

--version: 1.1.45
-- 用户增加角色页签配置
INSERT INTO "t_layout_config" ("layoutConfigId", "configName", "entityCode", "config", "applyType", "shareTo", "createdOn", "createdBy", "ownerUser", "ownerDepartment", "modifiedOn", "modifiedBy", "isDeleted") VALUES ('0000015-e32735769b7e43bf9a315ab0e45304e5', NULL, 21, '[{"entityLabel":"角色","entityName":"detail_custom_component_pc_userRoleList","componentName":"userRoleList","isCustomComponent":true,"pcShow":true,"mobileShow":false}]', 'TAB', 'ALL', TO_DATE('2025-02-25 10:29:05','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', TO_DATE('2025-02-25 10:29:05','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 0);

--version: 1.1.44
-- 增加配置项：增加登录页面展示图配置
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-0da28eaec7e34faa92d040e7d22360b7', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'pcLoginPicture', '', '');
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-66b4062372b44cb4a4ceafb3000c47ad', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'mobileLoginPicture', '', '');

--version: 1.1.43
-- 仪表盘设置名称字段
UPDATE "t_meta_field" SET "nameFieldFlag" = 1 WHERE "fieldId"= '0000002-2be3ab4d5557494ca2e2af9692bf636c';

--version: 1.1.42
-- 增加配置项：增加文件在线预览地址
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-8571cad1cd5c4f5c84166dc28d0afad8', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'fileOnlinePreviewPath', '', '');

--version: 1.1.41
-- 增加配置项：增加布局配置
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-7b22cb6d39c94627964cefed8555be32', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2025-01-22 09:13:51','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'layoutConfig', 'header', 'header');

--version: 1.1.40
-- 增加系统常量、版本管理功能
CREATE TABLE "t_dev_sql_history"
(
    "autoId" INT IDENTITY(24,1) NOT NULL,
    "devSqlHistoryId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "sqlText" TEXT NULL,
    "sqlName" VARCHAR(200) NULL,
    "sqlType" VARCHAR(200) NULL
);

CREATE TABLE "t_dev_version_history"
(
    "autoId" INT IDENTITY(8,1) NOT NULL,
    "devVersionHistoryId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0) NULL,
    "modifiedBy" CHAR(40) NULL,
    "isDeleted" TINYINT DEFAULT 0
        NULL,
    "versionName" VARCHAR(200) NULL,
    "version" INT NULL,
    "remarks" TEXT NULL
);

CREATE TABLE "t_system_constant"
(
    "autoId" INT IDENTITY(6,1) NOT NULL,
    "systemConstantId" CHAR(40) NOT NULL,
    "systemName" VARCHAR(150) NOT NULL,
    "label" VARCHAR(150) NOT NULL,
    "value" VARCHAR(190) NOT NULL,
    "timestamp" TIMESTAMP(0) DEFAULT CURRENT_TIMESTAMP()
                                NOT NULL,
    "displayOrder" SMALLINT NULL
);

SET IDENTITY_INSERT "t_dev_sql_history" ON;
SET IDENTITY_INSERT "t_dev_sql_history" OFF;
SET IDENTITY_INSERT "t_dev_version_history" ON;
SET IDENTITY_INSERT "t_dev_version_history" OFF;
SET IDENTITY_INSERT "t_system_constant" ON;
SET IDENTITY_INSERT "t_system_constant" OFF;

ALTER TABLE "t_dev_sql_history" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_dev_version_history" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_system_constant" ADD CONSTRAINT  PRIMARY KEY("autoId") ;

ALTER TABLE "t_dev_sql_history" ADD CONSTRAINT "DevelopSql_developSqlId" UNIQUE("devSqlHistoryId") ;

ALTER TABLE "t_dev_version_history" ADD CONSTRAINT "Versioning_versioningId" UNIQUE("devVersionHistoryId") ;

ALTER TABLE "t_system_constant" ADD CONSTRAINT "systemItemId" UNIQUE("systemConstantId") ;

ALTER TABLE "t_system_constant" ADD CONSTRAINT "systemName_label_value" UNIQUE("systemName","label","value") ;

CREATE INDEX "DevelopSql_isDeleted"
    ON "t_dev_sql_history"("isDeleted");

CREATE INDEX "Versioning_isDeleted"
    ON "t_dev_version_history"("isDeleted");

CREATE INDEX "systemName_label"
    ON "t_system_constant"("systemName","label");

COMMENT ON TABLE "t_dev_sql_history" IS '开发sql记录';

COMMENT ON COLUMN "t_dev_sql_history"."sqlText" IS 'sql文本';

COMMENT ON COLUMN "t_dev_sql_history"."sqlName" IS 'sql名称';

COMMENT ON COLUMN "t_dev_sql_history"."sqlType" IS 'sqlType';

COMMENT ON TABLE "t_dev_version_history" IS '开发版本管理';

COMMENT ON COLUMN "t_dev_version_history"."versionName" IS '版本名称';

COMMENT ON COLUMN "t_dev_version_history"."version" IS '版本号';

COMMENT ON COLUMN "t_dev_version_history"."remarks" IS '备注';

COMMENT ON TABLE "t_system_constant" IS '系统常量';

COMMENT ON COLUMN "t_system_constant"."displayOrder" IS '排序值';



INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-c4a295c9cdbf44a38c8b50fa07aa4079','DevSqlHistory','开发sql记录','t_dev_sql_history',60,0,null,1,1,0,0,0,'',null);
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-c870b72cd0b448df85f6c67831c06f6c','DevVersionHistory','版本管理','t_dev_version_history',61,0,null,1,1,0,0,0,'',null);
INSERT INTO "t_meta_entity"("entityId","name","label","physicalName","entityCode","detailEntityFlag","mainEntity","layoutable","listable","authorizable","shareable","assignable","tags","extraAttrs") VALUES('0000001-36ea65444f7d47098b02c1e43253c068','SystemConstant','系统常量','t_system_constant',62,0,null,0,0,0,0,0,null,null);

INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4b908e2e5ad0447cb5883ea822fbf631',60,'sqlType','sqlType','sqlType','Text',null,0,0,1,1,0,0,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-8ada38602b584b44aacfcfb0279566fc',60,'sqlName','sql名称','sqlName','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-5d97fe852eda4fef9cdd78e5e4b501fb',60,'sqlText','sql文本','sqlText','TextArea',null,0,0,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-6911a2228448483ebe30c2ebc1927439',60,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-9117764e993549c18d333a50566725de',60,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-546bab0f8e344d8f87e6734f6ec31506',60,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4d84b7a9b2bb42b3ab9dde6558c4bf2a',60,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-191aeba9312e4d6aa3c01d337c3d187b',60,'devSqlHistoryId','id主键','devSqlHistoryId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f1f79654fdc7475295274393799a26fb',61,'remarks','备注','remarks','TextArea',null,0,1,1,1,0,0,0,0,'',null,'{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-fe4810c45e5641a8823ff510297279a5',61,'version','版本号','version','Integer',null,0,0,1,1,0,0,0,1,'',null,'{"maxValue":999999999,"minValue":0,"validators":[],"uniqueness":true}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-65f49b852c3e44a69574632556a387ea',61,'versionName','版本名称','versionName','Text',null,0,0,1,1,0,1,0,1,'',null,'{"minLength":0,"maxLength":200,"validators":[],"uniqueness":true}',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-744b60901d1f477685daf992cc60c196',61,'modifiedBy','修改用户','modifiedBy','Reference',null,0,1,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-86fc3b931f79446fb0764f04d6879715',61,'modifiedOn','最近修改时间','modifiedOn','DateTime',null,0,1,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-6692cc8bee9a4d2fb8a6b4e809ccaf61',61,'createdBy','创建用户','createdBy','Reference',null,0,0,0,0,0,0,0,0,'User,',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-1aa50241ee014441b6ff2eb56b893456',61,'createdOn','创建时间','createdOn','DateTime',null,0,0,0,0,0,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f8786eb525d74028ab02b2f41303dcd9',61,'devVersionHistoryId','id主键','devVersionHistoryId','PrimaryKey',null,0,0,0,0,1,0,0,0,'',null,null,null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-ebdd29cb6a8647df9ad93fcd02c20089',62,'displayOrder','显示顺序','displayOrder','Integer',null,0,1,1,1,0,0,0,1,'',null,'',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-55e45a38cedb4753b5ece2a04c93887e',62,'value','选项值','value','Text',null,0,0,1,1,0,0,0,1,'','',' ',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-4c2e3eb28f9d43fd96f31b6d254dad86',62,'label','显示值','label','Text',null,0,0,1,1,0,0,0,1,'','',' ',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-f46ed02b91144fa391e0b344ba79517c',62,'systemName','系统项名称','systemName','Text',null,0,0,1,1,0,0,0,1,'','',' ',null);
INSERT INTO "t_meta_field"("fieldId","entityCode","name","label","physicalName","type","description","displayOrder","nullable","creatable","updatable","idFieldFlag","nameFieldFlag","mainDetailFieldFlag","defaultMemberOfListFlag","referTo","referenceSetting","fieldViewModel","extraAttrs") VALUES('0000002-3c4a9419368f4277a36111e0503107d6',62,'systemConstantId','id主键','systemConstantId','PrimaryKey',null,0,0,1,0,1,0,0,0,'','',' ',null);

INSERT INTO "t_system_setting"("systemSettingId","createdOn","createdBy","modifiedOn","modifiedBy","settingName","settingValue","defaultValue") VALUES('0000007-be9ba1c3624943ee92b1a65dd052b291',TO_DATE('2024-12-09 13:23:43','YYYY-MM-DD HH24:MI:SS.FF'),'0000021-00000000000000000000000000000001',TO_DATE('2024-12-31 15:16:06','YYYY-MM-DD HH24:MI:SS.FF'),'0000021-00000000000000000000000000000001','developSqlVersion','1','1');

--version: 1.1.39
-- 报表导出增加使用条件和权限判定
ALTER TABLE "t_report_config"
    ADD "filterJson" TEXT ;

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-e0f5ec4f3ad44424bb7d4744567c3b77', 45, 'filterJson', '过滤条件', 'filterJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);

ALTER TABLE "t_report_config"
    ADD "shareTo" TEXT ;

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-86b2880ddd3d4f729a001b4bac657c82', 45, 'shareTo', '权限字段', 'shareTo', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);

--version: 1.1.38
-- 增加配置项：数据库备份命令地址
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-1a3b8b24df964614b4ee7b04108c5be4', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'databaseDumpPath', '', '');

--version: 1.1.37
-- 增加配置项：账密登录是否需要输入验证码
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-1a420743fb32407fbc76accefb1243cd', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'verificationCodeLogin', 'false', 'false');

--version: 1.1.36
-- 审批配置增加标签
ALTER TABLE "t_approval_config"
    ADD "configTag" VARCHAR;

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-3f13d5bdb42e4ce2a0cd0aa2a1f7eebe', 30, 'configTag', '配置标签', 'configTag', 'Tag', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);

--version: 1.1.35
-- 审批状态增加选项
INSERT INTO "t_status_item" ("statusItemId", "fieldName", "value", "label", "displayOrder", "timestamp") VALUES ('0000012-eb163d18729243d4b43b31d803d29b4c', 'approvalStatus', 5, '已中止', 6, TO_DATE('2023-07-20 11:53:11','YYYY-MM-DD HH24:MI:SS.FF'));
INSERT INTO "t_status_item" ("statusItemId", "fieldName", "value", "label", "displayOrder", "timestamp") VALUES ('0000012-de939ddc860611ef828d48f3170452ce', 'approvalStatus', 6, '已挂起', 7, TO_DATE('2023-07-20 11:53:11','YYYY-MM-DD HH24:MI:SS.FF'));

--version: 1.1.34
-- 增加移动端样式配置
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-6afd6dbe13ac4d2fbf9afc8bc55d5055', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'mobileStagingStyleType', 'pane', 'pane');
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-69d4445c5cab4cc48c04d625cbde06f7', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'mobileStagingIconBgc', '', '');

--version: 1.1.33
-- 增加移动端样式配置
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-77eae64758f84d0587fad93dd5d8365f', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'mobileTableStyleType', 'list', 'list');
INSERT INTO "t_system_setting" ("systemSettingId", "createdOn", "createdBy", "modifiedOn", "modifiedBy", "settingName", "settingValue", "defaultValue") VALUES ('0000007-b2ee387d4e5a4e72b2a4577642eebeca', TO_DATE('2023-11-24 15:00:00','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', TO_DATE('2024-08-08 13:28:43','YYYY-MM-DD HH24:MI:SS.FF'), '0000021-00000000000000000000000000000001', 'mobileTableButtonIsShow', 'true', 'true');

--version: 1.1.32
-- 部门用户增加排序字段
ALTER TABLE "t_user"
    ADD "displayOrder" INT;

ALTER TABLE "t_department"
    ADD "displayOrder" INT;

INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-3f49ced4eef24fab9f841a98acfa0c7a', 22, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-f8144d9029904ab3b4281a08b9989a47', 21, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);

--version: 1.1.31
-- 实体附件相关
CREATE TABLE "t_attachment"
(
    "autoId" INT IDENTITY(24, 1) NOT NULL,
    "attachmentId" CHAR(40) NOT NULL,
    "createdOn" TIMESTAMP(0) NOT NULL,
    "createdBy" CHAR(40) NOT NULL,
    "modifiedOn" TIMESTAMP(0),
    "modifiedBy" CHAR(40),
    "isDeleted" TINYINT DEFAULT 0,
    "fileName" VARCHAR(200),
    "fileUrl" TEXT,
    "fileSize" DECIMAL(18,6),
    "recordId" VARCHAR(200),
    "parentDirectory" CHAR(40),
    "fileType" VARCHAR(200),
    "entityCode" INT,
    NOT CLUSTER PRIMARY KEY("autoId"),
    CONSTRAINT "Attachment_attachmentId" UNIQUE("attachmentId")) STORAGE(ON "MAIN", CLUSTERBTR) ;


COMMENT ON COLUMN "t_attachment"."entityCode" IS '实体Code';

COMMENT ON COLUMN "t_attachment"."fileName" IS '文件名称';

COMMENT ON COLUMN "t_attachment"."fileSize" IS '文件大小';

COMMENT ON COLUMN "t_attachment"."fileType" IS '类型';

COMMENT ON COLUMN "t_attachment"."fileUrl" IS 'url';

COMMENT ON COLUMN "t_attachment"."parentDirectory" IS '上级目录';

COMMENT ON COLUMN "t_attachment"."recordId" IS '所属记录';


CREATE OR REPLACE  INDEX "Attachment_isDeleted" ON "t_attachment"("isDeleted" ASC) STORAGE(ON "MAIN", CLUSTERBTR) ;


INSERT INTO "t_meta_entity" ("entityId", "name", "label", "physicalName", "entityCode", "detailEntityFlag", "mainEntity", "layoutable", "listable", "authorizable", "shareable", "assignable", "tags", "extraAttrs") VALUES ('0000001-da4df4b35c5d40b5a2f0a7f0d8b711b6', 'Attachment', '附件', 't_attachment', 59, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-7ca60955649f4dc48336aa0eee13fb91', 59, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-5560a32c1f8c4f2ea2673cd18e5e62a9', 59, 'fileType', '类型', 'fileType', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-86e2b773ecb34ae2bed01d64b7abc23d', 59, 'parentDirectory', '上级目录', 'parentDirectory', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'Attachment,', '[{"entityName":"Attachment","fieldList":["fileName"],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-b1092fa494eb4eff93218f355073ba35', 59, 'recordId', '所属记录', 'recordId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-ca9918a710ec477f84973292d02e1c10', 59, 'fileSize', '文件大小', 'fileSize', 'Decimal', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"precision":2,"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-affc9485a3e048349f839391d4661eb3', 59, 'fileUrl', 'url', 'fileUrl', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":100000,"rows":1,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-7d214bf2ca164b64b34ad9b06a962151', 59, 'fileName', '文件名称', 'fileName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-7d6bcf626adc4975bf45a529fef24541', 59, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-d48bf3b2996a4a2ea6e591e083e3a036', 59, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-f933668142854c9fa4bdb1b3b7ac5d13', 59, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-10c2002009df4bdf9ae8ade9b327de70', 59, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-246b106ca9564eec9515ffecf5144f79', 59, 'attachmentId', 'id主键', 'attachmentId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);



--version: 1.1.30
-- 导出pdf相关字段
ALTER TABLE "t_report_config"
    ADD "pdfWatermark" TEXT ;


INSERT INTO "t_meta_field" ("fieldId", "entityCode", "name", "label", "physicalName", "type", "description", "displayOrder", "nullable", "creatable", "updatable", "idFieldFlag", "nameFieldFlag", "mainDetailFieldFlag", "defaultMemberOfListFlag", "referTo", "referenceSetting", "fieldViewModel", "extraAttrs") VALUES ('0000002-a774c2a8758e484a9e044170143e17ad', 45, 'pdfWatermark', 'pdf水印', 'pdfWatermark', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
