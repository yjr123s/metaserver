--version: 1.1.54
-- 增加编码单选项，级联选项相关表
CREATE TABLE `t_code_option_item` (
      `autoId` INT(11) NOT NULL AUTO_INCREMENT,
      `codeOptionItemId` VARCHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
      `entityName` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
      `fieldName` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
      `value` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
      `label` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
      `displayOrder` SMALLINT(6) NOT NULL DEFAULT '0',
      `systemFlag` SMALLINT(6) NOT NULL DEFAULT '0' COMMENT '1为系统选项，禁用修改',
      `timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
      PRIMARY KEY (`autoId`) USING BTREE,
      UNIQUE INDEX `entityName_fieldName_value` (`entityName`, `fieldName`, `value`) USING BTREE,
      UNIQUE INDEX `codeOptionItemId` (`codeOptionItemId`) USING BTREE,
      UNIQUE INDEX `entityName_fieldName_label` (`entityName`, `fieldName`, `label`) USING BTREE,
      INDEX `entityName_fieldName` (`entityName`, `fieldName`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `appAbbr`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`, `installed`) VALUES ('0000001-a94c0489e93046e6b4f38930540e7747', 'CodeOptionItem', '编码单选项', 't_code_option_item', 70, '', 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, 0);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a617bc2a219c4207b393871edf5a11dd', 70, 'systemFlag', '系统选项', 'systemFlag', 'Integer', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-21ebd53ec98243b19131db06e17a4936', 70, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-518d88157ad54584a58f82e845210c83', 70, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-2bd1a05f5ed845d8947ac4e819f56a9c', 70, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-5f5d9b74066f4ca18a2169bd47055958', 70, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-cf6f9eff91ba44a3a059582c5f7f2328', 70, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-44e4393d8d2245cd87d872f0ee0a8ae5', 70, 'codeOptionItemId', 'id主键', 'codeOptionItemId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);

CREATE TABLE `t_cascader_option_item` (
                                          `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                          `cascaderOptionItem` VARCHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `entityName` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `fieldName` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `value` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `label` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `parentValue` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
                                          `displayOrder` SMALLINT(6) NOT NULL DEFAULT '0',
                                          `systemFlag` SMALLINT(6) NOT NULL DEFAULT '0' COMMENT '1为系统选项，禁用修改',
                                          `timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                          PRIMARY KEY (`autoId`) USING BTREE,
                                          UNIQUE INDEX `entityName_fieldName_value` (`entityName`, `fieldName`, `value`) USING BTREE,
                                          UNIQUE INDEX `cascaderOptionItem` (`cascaderOptionItem`) USING BTREE,
                                          INDEX `entityName_fieldName` (`entityName`, `fieldName`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `appAbbr`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`, `installed`) VALUES ('0000001-7a12868a74e34167878e4127abc4a979', 'CascaderOptionItem', '级联选项', 't_code_option_item', 71, '', 0, NULL, 0, 0, 0, 0, 0, NULL, NULL, 0);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0cb0b19391ac409584bfb4741a16657f', 71, 'systemFlag', '系统选项', 'systemFlag', 'Integer', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', '[]', '{}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0a8c9d8ff4e341f8a626608a6b96884e', 71, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-186b9a5358174bc1a386b774d1fcfd2c', 71, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7764aa82572645c2b60b96a6529d604d', 71, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-6ee790a8ab98426e903a4011db27a027', 71, 'parentValue', '父级选项值', 'parentValue', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-51e2bc07aa6a4afe91569a13fda30fd1', 71, 'fieldName', '字段名称', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-d583d9303cdc4c9e9d52dde7932a074e', 71, 'entityName', '实体名称', 'entityName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-151b92f4090f436cb341417e58ab1b9b', 71, 'cascaderOptionItemId', 'id主键', 'cascaderOptionItem', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);


--version: 1.1.53
-- 详情页table位置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dcddbcacdbe14ebfaac026227f33ab62', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'detailTabsPosition', 'top', 'top');

--version: 1.1.52
-- 会话指纹验证
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-0ca41d3af13e450c8857701bea941f6a', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'sessionFingerprintCheck', 'false', 'false');

--version: 1.1.51
-- 单点登录
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-202af2c2db65423e8aeab2fe581a6720', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'singleLoginSwitch', 'false', 'false');

--version: 1.1.50
-- 岗位相关
CREATE TABLE `t_job_position` (
          `autoId` INT(11) NOT NULL AUTO_INCREMENT,
          `jobPositionId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
          `createdOn` DATETIME NOT NULL,
          `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
          `modifiedOn` DATETIME NULL DEFAULT NULL,
          `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
          `isDeleted` TINYINT(4) NULL DEFAULT '0',
          `jobTitle` VARCHAR(200) NULL DEFAULT NULL COMMENT '岗位' COLLATE 'utf8mb4_general_ci',
          `department` CHAR(40) NULL DEFAULT NULL COMMENT '所属部门' COLLATE 'utf8mb4_general_ci',
          `jobDescription` LONGTEXT NULL DEFAULT NULL COMMENT '岗位介绍' COLLATE 'utf8mb4_general_ci',
          `displayOrder` INT(11) NULL DEFAULT NULL COMMENT '排序',
          PRIMARY KEY (`autoId`) USING BTREE,
          UNIQUE INDEX `Job_jobId` (`jobPositionId`) USING BTREE,
          INDEX `Job_isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `appAbbr`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`, `installed`) VALUES ('0000001-5dba39a6c4a14363bc13b1a749603f3d', 'JobPosition', '岗位', 't_job_position', 90, NULL, 0, NULL, 1, 1, 0, 0, 0, '', NULL, 0);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-633b6972c49846569ee1ddfaf9489c48', 90, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-058d1177dc454c818a13f943e3765a31', 90, 'jobDescription', '岗位介绍', 'jobDescription', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-b3b9cf324b7f4acdb892f1eba3ac6a20', 90, 'department', '所属部门', 'department', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'Department,', '[{"entityName":"Department","fieldList":["departmentName","departmentOwnerUser"],"virtualFields":[],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4893eac19c5444e3a7fd0242ba34cd5b', 90, 'jobTitle', '岗位', 'jobTitle', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-40f9bc1a4fbf4a4382f5ebd7bf4a1bb4', 90, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-c50728fa36db412daf775a886b26bc9d', 90, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-1cc226db232e46b8b351d663aee698c0', 90, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-008b582e57a84c50bd2a6bfffdefe103', 90, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-e7c07aec37b54d46b837139c0106e0bd', 90, 'jobPositionId', 'id主键', 'jobPositionId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-b8188c97963d4600a4a16a50ab7ecaf6', '2025-04-21 10:50:57', '0000021-00000000000000000000000000000001', '2025-04-21 16:57:00', '0000021-00000000000000000000000000000001', 'openJobPosition', 'false', 'false');

INSERT INTO `t_form_layout` (`formLayoutId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `layoutName`, `entityCode`, `layoutJson`, `shareTo`) VALUES ('0000008-f8d44581131e477bab7b2334acd7af8b', '2025-04-18 13:37:05', '0000021-00000000000000000000000000000001', '2025-04-18 13:37:36', '0000021-00000000000000000000000000000001', '默认表单布局', 90, '{"widgetList":[{"key":81267,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"jobTitle","keyNameEnabled":false,"keyName":"","label":"岗位","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":"","qrCodeOnMobileEnabled":false},"nameReadonly":true,"id":"input24318"}],"options":{"name":"gridCol20223","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-20223"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"department","keyNameEnabled":false,"keyName":"","label":"所属部门","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","searchDialogWidth":"520px","useCurrentUser":false,"useCurrentDepartment":false,"fillBackEnabled":false,"fillBackConfig":[],"subFormFillBackConfig":[],"filterConditions":{},"sortField":"","sortFieldLabel":"","sortOrder":"","useTreeDataSelect":true,"treeCascadeFieldName":"parentDepartmentId","treeDataEntityName":"Department","openSearchInPlace":false,"confirmSelect":false,"confirmSelectContent":"","searchFields":[],"disableMultipleSelectionInSubForm":false,"customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":"","onAppendButtonClick":"","onBeforeDialogOpen":"","onRecordSelected":""},"nameReadonly":true,"refUserFlag":false,"refDepartmentFlag":true,"id":"reference60184"}],"options":{"name":"gridCol104632","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-104632"}],"options":{"name":"grid95017","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid95017"},{"key":117920,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"jobDescription","keyNameEnabled":false,"keyName":"","label":"岗位介绍","labelAlign":"","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":false,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":1000,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea69567"}],"options":{"name":"gridCol104889","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":true,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-104889"}],"options":{"name":"grid111159","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid111159"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","h5LabelTop":true,"gridResponsive":true,"size":"","labelAlign":"label-left-align","dashboardGridRowHeight":48,"cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');

ALTER TABLE `t_user`
    ADD COLUMN `jobPosition` CHAR(40) NULL DEFAULT NULL COMMENT '岗位' COLLATE 'utf8mb4_general_ci';

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-61af571dcc6d4838b7e5eef87af56229', 21, 'jobPosition', '岗位', 'jobPosition', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'JobPosition,', '[{"entityName":"JobPosition","fieldList":["jobTitle","department"],"virtualFields":[],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');


--version: 1.1.49
-- 应用管理相关
ALTER TABLE `t_recycle_bin`
    CHANGE COLUMN `entityCode` `entityCode` INT(11) NULL DEFAULT NULL;

ALTER TABLE `t_meta_entity`
    CHANGE COLUMN `entityCode` `entityCode` INT(11) NOT NULL DEFAULT 0 ;

ALTER TABLE `t_meta_field`
    CHANGE COLUMN `entityCode` `entityCode` INT(11) NOT NULL DEFAULT 0;

CREATE TABLE `t_app_management` (
                                    `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                    `appManagementId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                    `createdOn` DATETIME NOT NULL,
                                    `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                    `modifiedOn` DATETIME NULL DEFAULT NULL,
                                    `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                    `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                    `appName` VARCHAR(200) NULL DEFAULT NULL COMMENT '应用名称' COLLATE 'utf8mb4_general_ci',
                                    `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '应用唯一缩写' COLLATE 'utf8mb4_general_ci',
                                    `startingCode` INT(11) NULL DEFAULT NULL COMMENT '起始编码',
                                    `entityNumber` INT(11) NULL DEFAULT NULL COMMENT '实体数量',
                                    `installPassword` VARCHAR(200) NULL DEFAULT NULL COMMENT '安装密码' COLLATE 'utf8mb4_general_ci',
                                    `remarks` TEXT NULL DEFAULT NULL COMMENT '备注' COLLATE 'utf8mb4_general_ci',
                                    `iconConfig` TEXT NULL DEFAULT NULL COMMENT '图标配置' COLLATE 'utf8mb4_general_ci',
                                    `isInstalled` TINYINT(4) NULL DEFAULT NULL COMMENT '是否安装',
                                    PRIMARY KEY (`autoId`) USING BTREE,
                                    UNIQUE INDEX `AppManage_appManageId` (`appManagementId`) USING BTREE,
                                    INDEX `AppManage_isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

ALTER TABLE `t_meta_entity`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT '' COMMENT '应用缩写（简称）';

ALTER TABLE `t_meta_entity`
    ADD COLUMN `installed` TINYINT(4) NULL DEFAULT '0' COMMENT '已安装标志位';

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `appAbbr`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`, `installed`) VALUES ('0000001-cc7d7cb268c043bb931218334e17b995', 'AppManagement', '应用管理', 't_app_management', 63, '', 0, NULL, 1, 1, 0, 0, 0, '', NULL, 0);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-aaf5047a0b2d42acb873bbbdb7e1c461', 15, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0b0f3a18785b4575b93315aef1348b7c', 57, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a19680291cb9445382ed7f7b2c038ab9', 45, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4fd05c72dd22451ab4ffa034b2201d69', 52, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-bb75c861be064dea98290e76c57f7f9a', 48, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0387aa361503482491f9889904565961', 30, 'appAbbr', '所属应用', 'appAbbr', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-18b94f2fb5b94d24bcb587bf57b04f08', 63, 'isInstalled', '是否安装', 'isInstalled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-9547a9ec8f184a488aa0efcf7ea516ed', 63, 'remarks', '备注', 'remarks', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-8d3fca9a43464bad941ff1d899a8868b', 63, 'iconConfig', '图标配置', 'iconConfig', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-6108058876c640a5a2048668b2486a61', 63, 'installPassword', '安装密码', 'installPassword', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-11fd1edaf73049ee8ea17be48ff36dcd', 63, 'entityNumber', '实体数量', 'entityNumber', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-9068307fa7774ec9971ef03c0eec594a', 63, 'startingCode', '起始编码', 'startingCode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":9999999,"minValue":1000,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-82ad407f8b194f5eaa67366f9b757d3a', 63, 'appAbbr', '应用唯一缩写', 'appAbbr', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":true}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-ec3fb284f8e0490db35725d8b111cf2b', 63, 'appName', '应用名称', 'appName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-d6f6737a01424665af04729c93189ad2', 63, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-bde2c34778f544a7a8d9e08b20964d37', 63, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-3be739ad8c6f4635afd051c3f541c3e6', 63, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7658d3efa9e7475f8d15157c4caaf6f7', 63, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-25aa43aa22834ae1af024de8201e6c54', 63, 'appManagementId', 'id主键', 'appManagementId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

ALTER TABLE `t_approval_config`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `configTag`;

ALTER TABLE `t_layout_config`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `modelName`;

ALTER TABLE `t_report_config`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `shareTo`;

ALTER TABLE `t_trigger_config`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `createdOn`;

ALTER TABLE `t_chart`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `mobileChartData`;

ALTER TABLE `t_external_form`
    ADD COLUMN `appAbbr` VARCHAR(200) NULL DEFAULT NULL COMMENT '所属应用' COLLATE 'utf8mb4_general_ci' AFTER `externalFormName`;


--version: 1.1.48
-- 外部数据源相关
CREATE TABLE `t_outer_data_model` (
                                      `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                      `outerDataModelId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                      `createdOn` DATETIME NOT NULL,
                                      `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                      `ownerUser` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                      `ownerDepartment` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                      `modifiedOn` DATETIME NULL DEFAULT NULL,
                                      `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                      `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                      `modelName` VARCHAR(200) NULL DEFAULT NULL COMMENT '模型名称' COLLATE 'utf8mb4_general_ci',
                                      `dataSource` CHAR(40) NULL DEFAULT NULL COMMENT '数据源' COLLATE 'utf8mb4_general_ci',
                                      `sqlText` TEXT NULL DEFAULT NULL COMMENT 'SQL文本' COLLATE 'utf8mb4_general_ci',
                                      `isDisabled` TINYINT(4) NULL DEFAULT NULL COMMENT '是否禁用',
                                      PRIMARY KEY (`autoId`) USING BTREE,
                                      UNIQUE INDEX `OuterDataModel_outerDataModelId` (`outerDataModelId`) USING BTREE,
                                      INDEX `OuterDataModel_isDeleted` (`ownerUser`) USING BTREE,
                                      INDEX `OuterDataModel_ownerUser` (`ownerDepartment`) USING BTREE,
                                      INDEX `OuterDataModel_ownerDepartment` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

CREATE TABLE `t_outer_data_source` (
                                       `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                       `outerDataSourceId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                       `createdOn` DATETIME NOT NULL,
                                       `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                       `ownerUser` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                       `ownerDepartment` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                       `modifiedOn` DATETIME NULL DEFAULT NULL,
                                       `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                       `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                       `dataSourceName` VARCHAR(200) NULL DEFAULT NULL COMMENT '数据源名称' COLLATE 'utf8mb4_general_ci',
                                       `dataSourceType` SMALLINT(6) NULL DEFAULT NULL COMMENT '数据源类型',
                                       `dataSourceAccount` VARCHAR(200) NULL DEFAULT NULL COMMENT '数据库账号' COLLATE 'utf8mb4_general_ci',
                                       `dataSourcePassword` VARCHAR(200) NULL DEFAULT NULL COMMENT '数据库密码' COLLATE 'utf8mb4_general_ci',
                                       `dataSourceUrl` TEXT NULL DEFAULT NULL COMMENT '数据库链接' COLLATE 'utf8mb4_general_ci',
                                       `isDisabled` TINYINT(4) NULL DEFAULT NULL COMMENT '是否禁用',
                                       PRIMARY KEY (`autoId`) USING BTREE,
                                       UNIQUE INDEX `OuterDataSource_outerDataSourceId` (`outerDataSourceId`) USING BTREE,
                                       INDEX `OuterDataSource_isDeleted` (`ownerUser`) USING BTREE,
                                       INDEX `OuterDataSource_ownerUser` (`ownerDepartment`) USING BTREE,
                                       INDEX `OuterDataSource_ownerDepartment` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

CREATE TABLE `t_model_param` (
                                 `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                 `modelParamId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                 `createdOn` DATETIME NOT NULL,
                                 `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                 `modifiedOn` DATETIME NULL DEFAULT NULL,
                                 `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                 `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                 `mdOuterDataModelId` CHAR(40) NULL DEFAULT NULL COMMENT '主从关联Id' COLLATE 'utf8mb4_general_ci',
                                 `paramLabel` VARCHAR(200) NULL DEFAULT NULL COMMENT '参数显示名称' COLLATE 'utf8mb4_general_ci',
                                 `paramName` VARCHAR(200) NULL DEFAULT NULL COMMENT '参数名称' COLLATE 'utf8mb4_general_ci',
                                 `paramType` SMALLINT(6) NULL DEFAULT NULL COMMENT '参数类型',
                                 `isRequired` TINYINT(4) NULL DEFAULT NULL COMMENT '是否必填',
                                 `defaultValue` VARCHAR(200) NULL DEFAULT NULL COMMENT '默认值' COLLATE 'utf8mb4_general_ci',
                                 PRIMARY KEY (`autoId`) USING BTREE,
                                 UNIQUE INDEX `ModelParam_modelParamId` (`modelParamId`) USING BTREE,
                                 INDEX `ModelParam_isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

CREATE TABLE `t_model_field` (
                                 `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                 `modelFieldId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                 `createdOn` DATETIME NOT NULL,
                                 `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                 `modifiedOn` DATETIME NULL DEFAULT NULL,
                                 `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                 `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                 `mdOuterDataModelId` CHAR(40) NULL DEFAULT NULL COMMENT '主从关联Id' COLLATE 'utf8mb4_general_ci',
                                 `fieldName` VARCHAR(200) NULL DEFAULT NULL COMMENT '字段名' COLLATE 'utf8mb4_general_ci',
                                 `fieldLabel` VARCHAR(200) NULL DEFAULT NULL COMMENT '显示名称' COLLATE 'utf8mb4_general_ci',
                                 PRIMARY KEY (`autoId`) USING BTREE,
                                 UNIQUE INDEX `ModelField_modelFieldId` (`modelFieldId`) USING BTREE,
                                 INDEX `ModelField_isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-11f295f968ea41d090bd2d8adf7419d7', 'OuterDataSource', '外部数据源', 't_outer_data_source', 65, 0, NULL, 1, 1, 1, 0, 0, '', NULL);
INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-b650c55340824c168e3753587db2ee4c', 'OuterDataModel', '数据模型', 't_outer_data_model', 66,  0, NULL, 1, 1, 1, 0, 0, '', NULL);
INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-f40bf66fdcb141699f90b9e3117afa9a', 'ModelParam', '数据模型参数', 't_model_param', 67, 1, 'OuterDataModel', 1, 0, 0, 0, 0, '', NULL);
INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-1b3a1f9ed34b470d8daf3d48da02f1e7', 'ModelField', '数据模型查询字段', 't_model_field', 68, 1, 'OuterDataModel', 1, 0, 0, 0, 0, '', NULL);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-239361d2305f4e92b2a2a8e2f454542b', 65, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-cc168dc8f52147e4aab8a0c229f67b16', 65, 'dataSourceUrl', '数据库链接', 'dataSourceUrl', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-ab2427e80dca47a4af9fc58f561229b6', 65, 'dataSourcePassword', '数据库密码', 'dataSourcePassword', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-b0aee18e622d4ed0999df63fff38976b', 65, 'dataSourceAccount', '数据库账号', 'dataSourceAccount', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4533e03c8fd04342b02ce4b798b2282e', 65, 'dataSourceType', '数据源类型', 'dataSourceType', 'Option', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"uniqueness":false,"optionSyncModel":{"entityName":"","fieldName":"","null":true}}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-d730c1307ed649adbfb08c2e8314bd67', 65, 'dataSourceName', '数据源名称', 'dataSourceName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-011ed11f5fb54d27aa6507123be27c03', 65, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f082cdf2a4a34c02a67c9c56e4ffc5d8', 65, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f8697533cb5d4dd19b59c13b0a019e1c', 65, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-86b62489db944ae484d34db379ebaf6b', 65, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-8b28a21118ea422589e03a49024f8403', 65, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0cc9605beca840df8c962699011b87e5', 65, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-9ecf2716f801486398dfe542059eea57', 65, 'outerDataSourceId', 'id主键', 'outerDataSourceId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-fe0d674a47614050b44a37db8877a700', 66, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-8dc389a74fe745d2b4bfc6bf9b917bd2', 66, 'sqlText', 'SQL文本', 'sqlText', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-dedf757085264e9b86a9f905b819dc54', 66, 'dataSource', '数据源', 'dataSource', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'OuterDataSource,', '[{"entityName":"OuterDataSource","fieldList":["dataSourceName","dataSourceType"],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a93725d275d847cfa7225deb2f4a1069', 66, 'modelName', '模型名称', 'modelName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-9bf027630b7c481e8310258e3c7b7203', 66, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-36f3634ca2cb4bec8accaacc56c44c12', 66, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-604cadf9abfe4349b0fe2dd7263a28b6', 66, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-02e2149021534d1c8a2bd3ffefc3bfdc', 66, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-31a01ec2e1244065a02bb445f4a6361c', 66, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a9df4c5cc9a9458e9da6344a74afc4b3', 66, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7803703ad96546edaea78382558dd799', 66, 'outerDataModelId', 'id主键', 'outerDataModelId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0c8a1acf074e4c5fadebb94c41622b2a', 67, 'defaultValue', '默认值', 'defaultValue', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-77dca39c71744ff6a91ed9d9f837e02c', 67, 'isRequired', '是否必填', 'isRequired', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-36ea7d4351a342ff861f827f4bf01166', 67, 'paramType', '参数类型', 'paramType', 'Option', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"uniqueness":false,"optionSyncModel":{"entityName":"","fieldName":"","null":true}}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-b5345800b97a45eca498fe41849ce211', 67, 'paramName', '参数名称', 'paramName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-bb9a2c6e7e954bf8af75dba0b0fac87f', 67, 'paramLabel', '参数显示名称', 'paramLabel', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4b1a4c8b197d4bde92baf1ce21ae2d40', 67, 'mdOuterDataModelId', '主从关联Id', 'mdOuterDataModelId', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 1, 1, 'OuterDataModel,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-dd8911de88954484812f86a58ddb9293', 67, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-2abd2dbce7de4de29de478577a06ae42', 67, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-98f5e74d6d8641678153ab6cf6cee385', 67, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-6c6ac63ab0ab4ea98aecf51855ecd6fe', 67, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-c50d503cedd74645a1298a7ba5fad077', 67, 'modelParamId', 'id主键', 'modelParamId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-23e09ec1555d410c9f0052d9793bd2bf', 68, 'fieldLabel', '显示名称', 'fieldLabel', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-19832310a39846c2aca08be61da73544', 68, 'fieldName', '字段名', 'fieldName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', '{"onlyUpdateByTrigger":"false"}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-422a4793661d4993879f1a4c146e1b33', 68, 'mdOuterDataModelId', '主从关联Id', 'mdOuterDataModelId', 'Reference', NULL, 0, 0, 1, 0, 0, 0, 1, 1, 'OuterDataModel,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-19c5cab740584d7babf13a6e7aa909b5', 68, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f96f886b0baf46be83bbfc60e0e8db5d', 68, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a71bf0987d3d4e8f91549655f15af147', 68, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-e3479a37cae94f489a4e3941cc5bc676', 68, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-c8bb53b77ab64b98b2cc2743e3a996a1', 68, 'modelFieldId', 'id主键', 'modelFieldId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-7113956aa35f4b1dabdbbf004abcf27b', 'ModelParam', 'paramType', 5, '文本(模糊)', 4, 0, '2025-03-21 16:29:40');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-a81f76076eb64272807887ec84775842', 'ModelParam', 'paramType', 4, '数字', 3, 0, '2025-03-21 16:29:33');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-bb3b727aa2c94b7cb83408b3965b4175', 'ModelParam', 'paramType', 3, '日期', 2, 0, '2025-03-21 16:29:28');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-452f1335db8e4ab0a017494bede9d00f', 'ModelParam', 'paramType', 2, '日期时间', 1, 0, '2025-03-21 16:29:15');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-a56359988d1c4749ba118b4852cf154b', 'ModelParam', 'paramType', 1, '文本', 0, 0, '2025-03-05 17:11:45');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-0ef4ad3080854d1b8ddff6d187c5b7df', 'OuterDataSource', 'dataSourceType', 5, 'postgresql', 4, 0, '2025-02-20 11:46:33');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-9ba807b1aa844d439f8d305cb83bc13a', 'OuterDataSource', 'dataSourceType', 4, '达梦', 3, 0, '2025-02-20 11:46:33');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-1138bbab7345415488d7bf33e9fe8685', 'OuterDataSource', 'dataSourceType', 3, 'sqlserver', 2, 0, '2025-02-20 11:46:33');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-852b8834c5c240269a44afc7df8b9af2', 'OuterDataSource', 'dataSourceType', 2, 'oracle', 1, 0, '2025-02-20 11:46:33');
INSERT INTO `t_option_item` (`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-a743449d028b47b38ffa1a29dc83fa63', 'OuterDataSource', 'dataSourceType', 1, 'mysql', 0, 0, '2025-02-20 11:46:33');

INSERT INTO `t_form_layout` (`formLayoutId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `layoutName`, `entityCode`, `layoutJson`, `shareTo`) VALUES ('0000008-d7c13cd37f6f4238959e7837b6d69df7', '2025-02-20 13:05:00', '0000021-00000000000000000000000000000001', '2025-02-26 13:45:00', '0000021-00000000000000000000000000000001', '默认表单布局', 65, '{"widgetList":[{"key":78239,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourceName","keyNameEnabled":false,"keyName":"","label":"数据源名称","labelAlign":"label-center-align","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input45305"}],"options":{"name":"gridCol71693","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-71693"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"select","icon":"select-field","formItemFlag":true,"options":{"name":"dataSourceType","keyNameEnabled":false,"keyName":"","label":"数据源类型","labelAlign":"label-center-align","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"clearable":true,"filterable":false,"allowCreate":false,"remote":false,"automaticDropdown":false,"multiple":false,"multipleLimit":0,"collapseTags":false,"dsEnabled":false,"dsName":"","dataSetName":"","firstOptionAsDefault":false,"labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"mysql","displayOrder":0},{"value":2,"label":"oracle","displayOrder":1},{"value":3,"label":"sqlserver","displayOrder":2},{"value":4,"label":"达梦","displayOrder":3},{"value":5,"label":"postgresql","displayOrder":4}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onRemoteQuery":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"select26384"}],"options":{"name":"gridCol8794","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-8794"}],"options":{"name":"grid89672","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid89672"},{"key":24438,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"radio","icon":"radio-field","formItemFlag":true,"options":{"name":"isDisabled","keyNameEnabled":false,"keyName":"","label":"是否禁用","labelAlign":"label-center-align","columnWidth":"200px","size":"","displayStyle":"inline","buttonStyle":false,"border":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","firstOptionAsDefault":false,"labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":true,"label":"是"},{"value":false,"label":"否"}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":"","defaultValue":false},"nameReadonly":true,"optionItemsReadonly":true,"id":"radio69543"}],"options":{"name":"gridCol107008","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-107008"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[],"options":{"name":"gridCol40410","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-40410"}],"options":{"name":"grid37918","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid37918"},{"key":65716,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"textarea","icon":"textarea-field","formItemFlag":true,"options":{"name":"dataSourceUrl","keyNameEnabled":false,"keyName":"","label":"数据库链接","labelAlign":"label-center-align","rows":3,"autosize":false,"defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":1000,"showWordLimit":false,"onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":""},"nameReadonly":true,"id":"textarea63789"}],"options":{"name":"gridCol76286","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":true,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-76286"}],"options":{"name":"grid48160","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid48160"},{"key":78239,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourceAccount","keyNameEnabled":false,"keyName":"","label":"数据库账号","labelAlign":"label-center-align","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input51695"}],"options":{"name":"gridCol58950","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-58950"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"dataSourcePassword","keyNameEnabled":false,"keyName":"","label":"数据库密码","labelAlign":"label-center-align","type":"password","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":"","labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":0,"maxLength":200,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","appendText":false,"textForAppend":"","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input21493"}],"options":{"name":"gridCol10280","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":true,"md":12,"sm":12,"xs":24,"customClass":""},"id":"grid-col-10280"}],"options":{"name":"grid15779","hidden":false,"gutter":12,"colHeight":null,"customClass":""},"id":"grid15779"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","h5LabelTop":true,"gridResponsive":true,"size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}', 'ALL');


--version: 1.1.47
-- 修改报表禁用字段配置
UPDATE `t_meta_field` SET `updatable`= 1 WHERE `fieldId`= '0000002-64e83f71e4484933aa0e68e97a931c98';

--version: 1.1.46
-- 触发器增加异常抛出配置
ALTER TABLE `t_trigger_config`
    ADD COLUMN `exceptionThrow` TINYINT(4) NULL DEFAULT '0' COMMENT '异常抛出' COLLATE 'utf8mb4_general_ci';

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-2000066f3805414c98fdf1765a2723c8', 48, 'exceptionThrow', '异常抛出', 'exceptionThrow', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, NULL, NULL);

UPDATE `t_trigger_config` SET `exceptionthrow`= 0;

--version: 1.1.45
-- 用户增加角色页签配置
INSERT INTO `t_layout_config`(`layoutConfigId`, `configName`, `entityCode`, `config`, `applyType`, `shareTo`, `createdOn`, `createdBy`, `ownerUser`, `ownerDepartment`, `modifiedOn`, `modifiedBy`, `isDeleted`) VALUES ('0000015-e32735769b7e43bf9a315ab0e45304e5', NULL, 21, '[{"entityLabel":"角色","entityName":"detail_custom_component_pc_userRoleList","componentName":"userRoleList","isCustomComponent":true,"pcShow":true,"mobileShow":false}]', 'TAB', 'ALL', '2025-02-25 10:29:05', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2025-02-25 10:29:05', '0000021-00000000000000000000000000000001', 0);

--version: 1.1.44
-- 增加配置项：增加登录页面展示图配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-0da28eaec7e34faa92d040e7d22360b7', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', 'pcLoginPicture', "", "");
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-66b4062372b44cb4a4ceafb3000c47ad', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', 'mobileLoginPicture', "", "");

--version: 1.1.43
-- 仪表盘设置名称字段
UPDATE `t_meta_field` SET `nameFieldFlag`= 1 WHERE `fieldId`= '0000002-2be3ab4d5557494ca2e2af9692bf636c';

--version: 1.1.42
-- 增加配置项：增加文件在线预览地址
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-8571cad1cd5c4f5c84166dc28d0afad8', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', 'fileOnlinePreviewPath', "", "");

--version: 1.1.41
-- 增加配置项：增加布局配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-7b22cb6d39c94627964cefed8555be32', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', '2025-01-22 09:13:51', '0000021-00000000000000000000000000000001', 'layoutConfig', "header", "header");

--version: 1.1.40
-- 增加系统常量、版本管理功能
CREATE TABLE `t_dev_sql_history` (
                                     `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                     `devSqlHistoryId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `createdOn` DATETIME NOT NULL,
                                     `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `modifiedOn` DATETIME NULL DEFAULT NULL,
                                     `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                     `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                     `sqlText` TEXT NULL DEFAULT NULL COMMENT 'sql文本' COLLATE 'utf8mb4_general_ci',
                                     `sqlName` VARCHAR(200) NULL DEFAULT NULL COMMENT 'sql名称' COLLATE 'utf8mb4_general_ci',
                                     `sqlType` VARCHAR(200) NULL DEFAULT NULL COMMENT 'sqlType' COLLATE 'utf8mb4_general_ci',
                                     PRIMARY KEY (`autoId`) USING BTREE,
                                     UNIQUE INDEX `DevelopSql_developSqlId` (`devSqlHistoryId`) USING BTREE,
                                     INDEX `DevelopSql_isDeleted` (`isDeleted`) USING BTREE
)
    COMMENT='开发sql记录'
COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-c4a295c9cdbf44a38c8b50fa07aa4079', 'DevSqlHistory', '开发sql记录', 't_dev_sql_history', 60, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4b908e2e5ad0447cb5883ea822fbf631', 60, 'sqlType', 'sqlType', 'sqlType', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-8ada38602b584b44aacfcfb0279566fc', 60, 'sqlName', 'sql名称', 'sqlName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-5d97fe852eda4fef9cdd78e5e4b501fb', 60, 'sqlText', 'sql文本', 'sqlText', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-6911a2228448483ebe30c2ebc1927439', 60, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-9117764e993549c18d333a50566725de', 60, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-546bab0f8e344d8f87e6734f6ec31506', 60, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4d84b7a9b2bb42b3ab9dde6558c4bf2a', 60, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-191aeba9312e4d6aa3c01d337c3d187b', 60, 'devSqlHistoryId', 'id主键', 'devSqlHistoryId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

CREATE TABLE `t_dev_version_history` (
                                         `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                         `devVersionHistoryId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                         `createdOn` DATETIME NOT NULL,
                                         `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                         `modifiedOn` DATETIME NULL DEFAULT NULL,
                                         `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                         `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                         `versionName` VARCHAR(200) NULL DEFAULT NULL COMMENT '版本名称' COLLATE 'utf8mb4_general_ci',
                                         `version` INT(11) NULL DEFAULT NULL COMMENT '版本号',
                                         `remarks` TEXT NULL DEFAULT NULL COMMENT '备注' COLLATE 'utf8mb4_general_ci',
                                         PRIMARY KEY (`autoId`) USING BTREE,
                                         UNIQUE INDEX `Versioning_versioningId` (`devVersionHistoryId`) USING BTREE,
                                         INDEX `Versioning_isDeleted` (`isDeleted`) USING BTREE
)
    COMMENT='开发版本管理'
COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-c870b72cd0b448df85f6c67831c06f6c', 'DevVersionHistory', '版本管理', 't_dev_version_history', 61, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f1f79654fdc7475295274393799a26fb', 61, 'remarks', '备注', 'remarks', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-fe4810c45e5641a8823ff510297279a5', 61, 'version', '版本号', 'version', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[],"uniqueness":true}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-65f49b852c3e44a69574632556a387ea', 61, 'versionName', '版本名称', 'versionName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":true}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-744b60901d1f477685daf992cc60c196', 61, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-86fc3b931f79446fb0764f04d6879715', 61, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-6692cc8bee9a4d2fb8a6b4e809ccaf61', 61, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-1aa50241ee014441b6ff2eb56b893456', 61, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f8786eb525d74028ab02b2f41303dcd9', 61, 'devVersionHistoryId', 'id主键', 'devVersionHistoryId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);

CREATE TABLE `t_system_constant` (
                                     `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                     `systemConstantId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `systemName` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `label` VARCHAR(150) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `value` VARCHAR(190) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `timestamp` TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                                     `displayOrder` SMALLINT(6) NULL DEFAULT NULL COMMENT '排序值',
                                     PRIMARY KEY (`autoId`) USING BTREE,
                                     UNIQUE INDEX `systemName_label_value` (`systemName`, `label`, `value`) USING BTREE,
                                     UNIQUE INDEX `systemItemId` (`systemConstantId`) USING BTREE,
                                     INDEX `systemName_label` (`systemName`, `label`) USING BTREE
)
    COMMENT='系统常量'
COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;


INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-36ea65444f7d47098b02c1e43253c068', 'SystemConstant', '系统常量', 't_system_constant', 62, 0, NULL, 0, 0, 0, 0, 0, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-ebdd29cb6a8647df9ad93fcd02c20089', 62, 'displayOrder', '显示顺序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-55e45a38cedb4753b5ece2a04c93887e', 62, 'value', '选项值', 'value', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-4c2e3eb28f9d43fd96f31b6d254dad86', 62, 'label', '显示值', 'label', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f46ed02b91144fa391e0b344ba79517c', 62, 'systemName', '系统项名称', 'systemName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', '', ' ', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-3c4a9419368f4277a36111e0503107d6', 62, 'systemConstantId', 'id主键', 'systemConstantId', 'PrimaryKey', NULL, 0, 0, 1, 0, 1, 0, 0, 0, '', '', ' ', NULL);

INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-be9ba1c3624943ee92b1a65dd052b291', '2024-12-09 13:23:43', '0000021-00000000000000000000000000000001', '2024-12-09 13:23:39', '0000021-00000000000000000000000000000001', 'developSqlVersion', '1', '1');


--version: 1.1.39
-- 报表导出增加使用条件和权限判定
ALTER TABLE `t_report_config`
    ADD COLUMN `filterJson` LONGTEXT NULL DEFAULT NULL COMMENT '过滤条件' COLLATE 'utf8mb4_general_ci' AFTER `pdfWatermark`;

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-e0f5ec4f3ad44424bb7d4744567c3b77', 45, 'filterJson', '过滤条件', 'filterJson', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);

ALTER TABLE `t_report_config`
    ADD COLUMN `shareTo` LONGTEXT NULL DEFAULT NULL COMMENT '权限字段' COLLATE 'utf8mb4_general_ci' AFTER `filterJson`;

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-86b2880ddd3d4f729a001b4bac657c82', 45, 'shareTo', '权限字段', 'shareTo', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);


--version: 1.1.38
-- 增加配置项：数据库备份命令地址
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-1a3b8b24df964614b4ee7b04108c5be4', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'databaseDumpPath', "", "");

--version: 1.1.37
-- 增加配置项：账密登录是否需要输入验证码
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-1a420743fb32407fbc76accefb1243cd', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'verificationCodeLogin', false, false);

--version: 1.1.36
-- 审批配置增加标签
ALTER TABLE `t_approval_config`
    ADD COLUMN `configTag` VARCHAR(300) NULL DEFAULT NULL COMMENT '配置标签' COLLATE 'utf8mb4_general_ci' AFTER `flowType`;
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-3f13d5bdb42e4ce2a0cd0aa2a1f7eebe', 30, 'configTag', '配置标签', 'configTag', 'Tag', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"validators":[]}', NULL);

--version: 1.1.35
-- 审批状态增加选项
INSERT INTO `t_status_item` (`statusItemId`, `fieldName`, `value`, `label`, `displayOrder`, `timestamp`) VALUES ('0000012-eb163d18729243d4b43b31d803d29b4c', 'approvalStatus', 5, '已中止', 6, '2023-07-20 11:53:11');
INSERT INTO `t_status_item` (`statusItemId`, `fieldName`, `value`, `label`, `displayOrder`, `timestamp`) VALUES ('0000012-de939ddc860611ef828d48f3170452ce', 'approvalStatus', 6, '已挂起', 7, '2023-07-20 11:53:11');

--version: 1.1.34
-- 增加移动端样式配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-6afd6dbe13ac4d2fbf9afc8bc55d5055', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'mobileStagingStyleType', 'pane', 'pane');
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-69d4445c5cab4cc48c04d625cbde06f7', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'mobileStagingIconBgc', '', '');

--version: 1.1.33
-- 增加移动端样式配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-77eae64758f84d0587fad93dd5d8365f', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'mobileTableStyleType', 'list', 'list');
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-b2ee387d4e5a4e72b2a4577642eebeca', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'mobileTableButtonIsShow', true, true);

--version: 1.1.32
-- 部门用户增加排序字段
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f8144d9029904ab3b4281a08b9989a47', 21, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-3f49ced4eef24fab9f841a98acfa0c7a', 22, 'displayOrder', '排序', 'displayOrder', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":-999999999,"validators":[]}', NULL);

ALTER TABLE `t_user`
    ADD COLUMN `displayOrder` INT(11) NULL DEFAULT NULL COMMENT '排序';
ALTER TABLE `t_department`
    ADD COLUMN `displayOrder` INT(11) NULL DEFAULT NULL COMMENT '排序';


--version: 1.1.31
-- 实体附件相关
CREATE TABLE `t_attachment`
(
    `autoId`          INT(11) NOT NULL AUTO_INCREMENT,
    `attachmentId`    CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
    `createdOn`       DATETIME NOT NULL,
    `createdBy`       CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
    `modifiedOn`      DATETIME NULL DEFAULT NULL,
    `modifiedBy`      CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
    `isDeleted`       TINYINT(4) NULL DEFAULT '0',
    `fileName`        VARCHAR(200) NULL DEFAULT NULL COMMENT '文件名称' COLLATE 'utf8mb4_general_ci',
    `fileUrl`         TEXT NULL DEFAULT NULL COMMENT 'url' COLLATE 'utf8mb4_general_ci',
    `fileSize`        DECIMAL(18, 6) NULL DEFAULT NULL COMMENT '文件大小',
    `recordId`        VARCHAR(200) NULL DEFAULT NULL COMMENT '所属记录' COLLATE 'utf8mb4_general_ci',
    `parentDirectory` CHAR(40) NULL DEFAULT NULL COMMENT '上级目录' COLLATE 'utf8mb4_general_ci',
    `fileType`        VARCHAR(200) NULL DEFAULT NULL COMMENT '类型' COLLATE 'utf8mb4_general_ci',
    `entityCode`      INT(11) NULL DEFAULT NULL COMMENT '实体Code',
    PRIMARY KEY (`autoId`) USING BTREE,
    UNIQUE INDEX `Attachment_attachmentId` (`attachmentId`) USING BTREE,
    INDEX             `Attachment_isDeleted` (`isDeleted`) USING BTREE
) COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-da4df4b35c5d40b5a2f0a7f0d8b711b6', 'Attachment', '附件', 't_attachment', 59, 0, NULL, 1, 1, 0, 0, 0, '', NULL);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7ca60955649f4dc48336aa0eee13fb91', 59, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-5560a32c1f8c4f2ea2673cd18e5e62a9', 59, 'fileType', '类型', 'fileType', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-86e2b773ecb34ae2bed01d64b7abc23d', 59, 'parentDirectory', '上级目录', 'parentDirectory', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'Attachment,', '[{"entityName":"Attachment","fieldList":["fileName"],"filterJson":null,"refDetailEntityFlag":null,"mainEntityRefFieldOfSelf":null,"mainEntityRefFieldOfParent":null}]', '{"searchDialogWidth":520,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-b1092fa494eb4eff93218f355073ba35', 59, 'recordId', '所属记录', 'recordId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-ca9918a710ec477f84973292d02e1c10', 59, 'fileSize', '文件大小', 'fileSize', 'Decimal', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"precision":2,"maxValue":999999999,"minValue":0,"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-affc9485a3e048349f839391d4661eb3', 59, 'fileUrl', 'url', 'fileUrl', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', '[]', '{"minLength":0,"maxLength":100000,"rows":1,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7d214bf2ca164b64b34ad9b06a962151', 59, 'fileName', '文件名称', 'fileName', 'Text', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-7d6bcf626adc4975bf45a529fef24541', 59, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-d48bf3b2996a4a2ea6e591e083e3a036', 59, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f933668142854c9fa4bdb1b3b7ac5d13', 59, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-10c2002009df4bdf9ae8ade9b327de70', 59, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-246b106ca9564eec9515ffecf5144f79', 59, 'attachmentId', 'id主键', 'attachmentId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);


--version: 1.1.30
-- 导出pdf相关字段
ALTER TABLE `t_report_config`
    ADD COLUMN `pdfWatermark` TEXT NULL DEFAULT NULL COMMENT 'pdf水印' COLLATE 'utf8mb4_general_ci' AFTER `isDisabled`;

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-a774c2a8758e484a9e044170143e17ad', 45, 'pdfWatermark', 'pdf水印', 'pdfWatermark', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);


--version: 1.1.29
-- 增加手机号登录配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b7051397001', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-08-08 13:28:43', '0000021-00000000000000000000000000000001', 'mobilePhoneLogin', 'false', 'false');


--version: 1.1.28
-- 单选表增加唯一索引
ALTER TABLE `t_option_item`
    ADD UNIQUE INDEX `entityName_fieldName_label` (`entityName`, `fieldName`, `label`);

--version: 1.1.27
-- 新增小程序自动登录
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b70513979ag', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2024-05-22 10:55:54', '0000021-00000000000000000000000000000001', 'wechatMiniApp', '{"openStatus":false,"appId":null,"appSecret":null}', '{"openStatus":false,"appId":null,"appSecret":null}');

ALTER TABLE `t_user`
    ADD COLUMN `wechatOpenId` VARCHAR(200) NULL DEFAULT NULL COMMENT 'openId' COLLATE 'utf8mb4_general_ci' AFTER `dingTalkUserId`;

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-1ddff0e0518542029804497cdcecf64f', 21, 'wechatOpenId', 'openId', 'wechatOpenId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);



--version: 1.1.26
-- 新增数据转化表
CREATE TABLE `t_transform`
(
    `autoId`        INT(11) NOT NULL AUTO_INCREMENT,
    `transformId`   CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
    `createdOn`     DATETIME NOT NULL,
    `createdBy`     CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
    `modifiedOn`    DATETIME NULL DEFAULT NULL,
    `modifiedBy`    CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
    `isDeleted`     TINYINT(4) NULL DEFAULT '0',
    `sourceEntity`  VARCHAR(200) NULL DEFAULT NULL COMMENT '源实体' COLLATE 'utf8mb4_general_ci',
    `targetEntity`  VARCHAR(200) NULL DEFAULT NULL COMMENT '目标实体' COLLATE 'utf8mb4_general_ci',
    `fieldMapping`  TEXT NULL DEFAULT NULL COMMENT '字段映射' COLLATE 'utf8mb4_general_ci',
    `backfill`      TEXT NULL DEFAULT NULL COMMENT '字段回填' COLLATE 'utf8mb4_general_ci',
    `transformName` VARCHAR(200) NULL DEFAULT NULL COMMENT '转化名称' COLLATE 'utf8mb4_general_ci',
    `isPreview`     TINYINT(4) NULL DEFAULT NULL COMMENT '预览模式',
    `disabled`      TINYINT(4) NULL DEFAULT NULL COMMENT '是否禁用',
    PRIMARY KEY (`autoId`) USING BTREE,
    UNIQUE INDEX `transformId` (`transformId`) USING BTREE,
    INDEX           `isDeleted` (`isDeleted`) USING BTREE
) COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB;

INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-49adb18f4c564b5380ca80d7192793b0', 'Transform', '数据转化', 't_transform', 58, 0, NULL, 1, 1, 0, 0, 0, '', NULL);

INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0f761317931f49a290c91f137f45bb9d', 58, 'disabled', '是否禁用', 'disabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-3f9183ffa7d54ba493f6d8d776ffa979', 58, 'isPreview', '预览模式', 'isPreview', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-aa611a36cdc040f184efe82aef84f45f', 58, 'transformName', '转化名称', 'transformName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-1fc74df3f4214a3da169d1c3882b091a', 58, 'backfill', '字段回填', 'backfill', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-600471a581a34a8ca083f631290ea340', 58, 'fieldMapping', '字段映射', 'fieldMapping', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-f81547d469214523926009f25ac4cd18', 58, 'targetEntity', '目标实体', 'targetEntity', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-333423dbb82347108582b86e2787668d', 58, 'sourceEntity', '源实体', 'sourceEntity', 'Text', NULL, 0, 0, 1, 0, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-afc7739ef47a467a80daa188ad323116', 58, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-e4eee2718a394218a4015c197d69cd7e', 58, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0c6d1689698946349df8b9c2dbce4262', 58, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-0fddbc05b94348cd83662e76c44bf202', 58, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-359582456fb849ee847630de67b24c99', 58, 'transformId', 'id主键', 'transformId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL, NULL);


--version: 1.1.25
-- 布局配置新增模组名称字段
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`, `extraAttrs`) VALUES ('0000002-726e972bfbbf4bfb9bf4470ca4dc56ab', 15, 'modelName', '模组名称', 'modelName', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":200,"validators":[],"uniqueness":false}', NULL);
ALTER TABLE `t_layout_config`
    ADD COLUMN `modelName` VARCHAR(200) NULL DEFAULT NULL COMMENT '模组名称' COLLATE 'utf8mb4_general_ci' AFTER `isDeleted`;


--version: 1.1.24
-- 新增企业微信字段
ALTER TABLE `t_form_layout`
    CHANGE COLUMN `shareTo` `shareTo` LONGTEXT NULL COLLATE 'utf8mb4_general_ci' AFTER `layoutJson`;

--version: 1.1.23
-- 新增企业微信字段
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-95a01257f4844734961a1700f5b5fb13', 21, 'wxWorkUserId', '企业微信用户ID', 'wxWorkUserId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"minLength\":0,\"maxLength\":200,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-95a01257f4844734961a1700f5b5fb14', 22, 'wxWorkDepartmentId', '企业微信部门ID', 'wxWorkDepartmentId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"minLength\":0,\"maxLength\":200,\"validators\":[]}');
ALTER TABLE `t_user` ADD COLUMN `wxWorkUserId` VARCHAR(200) NULL DEFAULT NULL COMMENT '企业微信用户ID' AFTER `avatar`;
ALTER TABLE `t_department` ADD COLUMN `wxWorkDepartmentId` VARCHAR(200) NULL DEFAULT NULL COMMENT '企业微信部门ID' AFTER `description`;
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b705139797c','2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', 'wxWork', null, '{"openStatus":false,"wxWorkCorpId":null,"wxWorkAgentId":null,"wxWorkCorpSecret":null}');
UPDATE `t_meta_field` SET  `nullable` = 1   WHERE `fieldId` = '0000002-e33e1fc889b64ab598a94258cce5740b';


--version: 1.1.22
-- t_meta_field增加extraAttrs字段：
ALTER TABLE `t_meta_field`
    ADD COLUMN `extraAttrs` TEXT NULL DEFAULT NULL COMMENT '扩展属性json' AFTER `fieldViewModel`;

--version: 1.1.21
-- 新增外置表单
CREATE TABLE `t_external_form` (
                                   `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                   `externalFormId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                   `createdOn` DATETIME NOT NULL,
                                   `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                   `modifiedOn` DATETIME NULL DEFAULT NULL,
                                   `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                   `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                   `bindUsers` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                   `isDisabled` TINYINT(4) NULL DEFAULT NULL,
                                   `entityCode` INT(11) NULL DEFAULT NULL COMMENT '实体Code',
                                   `externalFormName` VARCHAR(200) NULL DEFAULT NULL COMMENT '外置表单名称' COLLATE 'utf8mb4_general_ci',
                                   PRIMARY KEY (`autoId`) USING BTREE,
                                   UNIQUE INDEX `externalFormId` (`externalFormId`) USING BTREE,
                                   INDEX `isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB
;
INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`, `extraAttrs`) VALUES ('0000001-d39de792c3b6481db772fb4e73e6d77c', 'ExternalForm', '外置表单', 't_external_form', 57, 0, NULL, 1, 1, 0, 0, 0, '', NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-ca5d1716d92c4c35945aad7ed3d65ac8', 57, 'externalFormName', '外置表单名称', 'externalFormName', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-fbe9e884913e4bca9f3d29d9985eef90', 57, 'entityCode', '实体Code', 'entityCode', 'Integer', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"maxValue":999999999,"minValue":0,"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-685245519d77496cb8675299c4330b4d', 57, 'isDisabled', '是否禁用', 'isDisabled', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-7cb78c17b0a3474596e030f559e73292', 57, 'bindUsers', '绑定用户', 'bindUsers', 'Reference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'User,', '[{"entityName":"User","fieldList":["userName","departmentId","jobTitle"]}]', '{"searchDialogWidth":520,"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-bef3a9debb644fc98d7f53c6338fe5a1', 57, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-efeab3de0a5a480191e2d90e44676188', 57, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-f92b65912a3c424486c0a039b3f86de6', 57, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-79aabe03ac8f46acb1a75ccdcaf61c53', 57, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-b82f14692d2742a2943ca7c4feacf03b', 57, 'externalFormId', 'id主键', 'externalFormId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL);

ALTER TABLE `t_meta_api` CHANGE COLUMN `appId` `appId` CHAR(24) NOT NULL COLLATE 'utf8mb4_general_ci';
ALTER TABLE `t_meta_api` CHANGE COLUMN `appSecret` `appSecret` CHAR(64) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci';

--version: 1.1.20
-- 实体表增加扩展字段
ALTER TABLE `t_meta_entity`
    ADD COLUMN `extraAttrs` TEXT NULL DEFAULT NULL COMMENT '扩展属性json' AFTER `tags`;

--version: 1.1.19
-- 删除无用表单
DELETE FROM  `t_form_layout` WHERE  `formLayoutId` = '0000008-d50a2eab9d2abcd34cc8931a2c6a3d49' ;
DELETE FROM  `t_form_layout` WHERE  `formLayoutId` = '0000008-8c871f6ea2d5abcd4d0ea351cc87b5ca' ;
DELETE FROM  `t_form_layout` WHERE  `formLayoutId` = '0000008-f42c4cecc9abcd1b4e338ae9e06286a7' ;

--version: 1.1.18
-- 实体多表单需求相关
ALTER TABLE `t_form_layout` ADD COLUMN `shareTo` VARCHAR(200) NULL DEFAULT 'ALL' COLLATE 'utf8mb4_general_ci' AFTER `layoutJson`;
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-21e4e845fc554100a703f7fbc849ee2e', 8, 'shareTo', '分享给谁', 'shareTo', 'Text', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"minLength":0,"maxLength":200,"validators":[]}');

--version: 1.1.17
-- 部分字段属性修改
ALTER TABLE `t_form_layout` MODIFY COLUMN layoutJson LONGTEXT;
ALTER TABLE `t_layout_config` MODIFY COLUMN config LONGTEXT;
ALTER TABLE `t_chart` MODIFY COLUMN chartData LONGTEXT;
ALTER TABLE `t_chart` MODIFY COLUMN mobileChartData LONGTEXT;
ALTER TABLE `t_report_config` MODIFY COLUMN reportJson LONGTEXT;
ALTER TABLE `t_approval_task` MODIFY COLUMN stepName varchar(200);


--version: 1.1.16
-- 复杂工作流相关字段
ALTER TABLE `t_approval_config` ADD COLUMN `wfProcDefId` VARCHAR(60) DEFAULT NULL COMMENT 'wf定义ID';
ALTER TABLE `t_approval_config` ADD COLUMN `flowType` TINYINT(4) DEFAULT '1' COMMENT '工作流类型';
ALTER TABLE `t_approval_flow` ADD COLUMN `wfProcDefId` VARCHAR(60) DEFAULT NULL COMMENT 'wf定义Id';
ALTER TABLE `t_approval_flow` ADD COLUMN `wfLogicFlow` json DEFAULT NULL COMMENT 'logicFlow的Json对象';
ALTER TABLE `t_approval_task` ADD COLUMN `wfProcInsId` VARCHAR(60) DEFAULT NULL COMMENT 'wf流程实例Id';
ALTER TABLE `t_approval_task` ADD COLUMN `wfTaskId` VARCHAR(60) DEFAULT NULL COMMENT 'wf流程任务Id';
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ( '0000002-1ada0d1790bc4764af60493064f83b88', 30, 'wfProcDefId', 'wf定义Id', 'wfProcDefId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1ada0d1790bc4764af60493064f93b9a', 30, 'flowType', '工作流类型', 'flowType', 'Integer', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1ada0d1790bc4764af60493064f83b00', 31, 'wfLogicFlow', 'logicFlow的Json对象', 'wfLogicFlow', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1ada0d1790bc4764af60493064f83b99', 31, 'wfProcDefId', 'wf定义Id', 'wfProcDefId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1ada0d1790bc4764af60493064f83b90', 33, 'wfProcInsId', 'wf实例Id', 'wfProcInsId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1ada0d1790bc4764af60493064f83b91', 33, 'wfTaskId', 'wf任务Id', 'wfTaskId', 'Text', NULL, 0, 1, 1, 0, 0, 0, 0, 0, '', NULL, NULL);


--version: 1.1.15
-- 仪表盘新增移动端配置
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-0744a5e682714e88a1d0cfa352c311fb', 52, 'mobileChartData', '移动端数据', 'mobileChartData', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":100000,"rows":3,"validators":[]}');
ALTER TABLE `t_chart` ADD COLUMN `mobileChartData` TEXT NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci';


--version: 1.1.14
-- 新增流程签名
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-63c7a920cc2d439eb37bac41f8f711er', 32, 'signatureImage', '签名图片', 'signatureImage', 'Text', NULL, 0, 1, 1, 1, 0, 1, 0, 1, '', '[]', '{}');
ALTER TABLE `t_approval_history` ADD COLUMN `signatureImage` text COMMENT '签名图片' AFTER `modifiedOn`;

--version: 1.1.13
-- 修改团队表单json
UPDATE t_form_layout SET layoutJson = '{"widgetList":[{"key":84597,"type":"grid","alias":"column-2-grid","category":"container","icon":"column-2-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"input","alias":"","icon":"text-field","formItemFlag":true,"options":{"name":"teamName","keyNameEnabled":false,"keyName":"","label":"团队名称","labelAlign":"","type":"text","defaultValue":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"readonly":false,"disabled":false,"hidden":false,"clearable":true,"showPassword":false,"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"minLength":null,"maxLength":null,"showWordLimit":false,"prefixIcon":"","suffixIcon":"","appendButton":false,"appendButtonDisabled":false,"buttonIcon":"custom-search","onCreated":"","onMounted":"","onInput":"","onChange":"","onFocus":"","onBlur":"","onValidate":"","onAppendButtonClick":""},"nameReadonly":true,"id":"input92535"}],"options":{"name":"gridCol58149","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":[]},"id":"grid-col-58149"},{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"reference","alias":"","icon":"reference-field","formItemFlag":true,"options":{"name":"principalId","keyNameEnabled":false,"keyName":"","label":"负责人","labelAlign":"","placeholder":"","columnWidth":"200px","size":"","labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"required":true,"requiredHint":"","validation":"","validationHint":"","newTest":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"prefixIcon":"","suffixIcon":"","buttonIcon":"Search","onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"id":"reference41242"}],"options":{"name":"gridCol99681","hidden":false,"span":12,"offset":0,"push":0,"pull":0,"responsive":false,"md":12,"sm":12,"xs":12,"customClass":""},"id":"grid-col-99681"}],"options":{"name":"grid77267","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid77267"},{"key":68666,"type":"grid","alias":"column-1-grid","category":"container","icon":"column-1-grid","cols":[{"type":"grid-col","category":"container","icon":"grid-col","internal":true,"widgetList":[{"type":"radio","icon":"radio-field","formItemFlag":true,"options":{"name":"disabled","keyNameEnabled":false,"keyName":"","label":"是否禁用","labelAlign":"","defaultValue":null,"columnWidth":"200px","size":"","displayStyle":"inline","buttonStyle":false,"border":false,"labelWidth":null,"labelHidden":false,"labelWrap":false,"disabled":false,"hidden":false,"dsEnabled":false,"dsName":"","dataSetName":"","labelKey":"label","valueKey":"value","optionValueType":"","optionItems":[{"value":1,"label":"是","displayOrder":1},{"value":0,"label":"否","displayOrder":2},{"value":-1,"label":"未指定","displayOrder":3}],"required":true,"requiredHint":"","validation":"","validationHint":"","customClass":[],"labelIconClass":null,"labelIconPosition":"rear","labelTooltip":null,"onCreated":"","onMounted":"","onChange":"","onValidate":""},"nameReadonly":true,"optionItemsReadonly":true,"id":"radio61214"}],"options":{"name":"gridCol104285","hidden":false,"span":24,"offset":0,"push":0,"pull":0,"responsive":false,"md":24,"sm":24,"xs":24,"customClass":""},"id":"grid-col-104285"}],"options":{"name":"grid91392","hidden":false,"gutter":12,"colHeight":null,"customClass":[]},"id":"grid91392"}],"formConfig":{"modelName":"formData","refName":"vForm","rulesName":"rules","labelWidth":80,"labelPosition":"left","size":"","labelAlign":"label-left-align","cssCode":"","customClass":[],"functions":"","layoutType":"PC","jsonVersion":3,"dataSources":[],"onFormCreated":"","onFormMounted":"","onFormDataChange":"","onFormValidate":""}}' WHERE entityCode = 24;

--version: 1.1.12
-- 报表设计实体字段更改为 新建时可修改
UPDATE `t_meta_field` SET `creatable`=1 WHERE `fieldId`="0000002-0bddb8116e34442c96c8c6864f917001" OR `fieldId`="0000002-64e83f71e4484933aa0e68e97a931c98";

--version: 1.1.11
-- 删除部门节点结构表数据
DELETE FROM  `t_meta_field` WHERE  `entityCode` = '11' ;
DELETE FROM  `t_meta_entity` WHERE `entityCode` = '11' ;


--version: 1.1.10
-- 新增数据库备份周期设置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-9788228c04c742efa922b88080867d24', '2023-12-13 14:15:49', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33', '0000021-00000000000000000000000000000001', 'backupCycle', '1', '1');


--version: 1.1.9
-- 修改钉钉默认配置参数
UPDATE `t_system_setting` SET `settingValue`= '{"openStatus":false,"dingTalkAppKey":null,"dingTalkAppSecret":null,"dingTalkAgentId":null}' WHERE  `systemSettingId` ='0000007-dece6cdae97446dfbc4c4b705139795c' AND   `settingValue` IS NULL;
UPDATE `t_system_setting` SET `settingValue`='http://localhost' WHERE  `systemSettingId` ='0000007-dece6cdae97446dfbc4c4b705139796c' AND   `settingValue` IS NULL;


--version: 1.1.8
-- 新增数据自动备份相关sql
CREATE TABLE `t_backup_database` (
                                     `autoId` INT(11) NOT NULL AUTO_INCREMENT,
                                     `backupDatabaseId` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `createdOn` DATETIME NOT NULL,
                                     `createdBy` CHAR(40) NOT NULL COLLATE 'utf8mb4_general_ci',
                                     `modifiedOn` DATETIME NULL DEFAULT NULL,
                                     `modifiedBy` CHAR(40) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                     `isDeleted` TINYINT(4) NULL DEFAULT '0',
                                     `database` VARCHAR(200) NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                     `errorLog` TEXT NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                     `backupFile` TEXT NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci',
                                     `state` TINYINT(4) NULL DEFAULT NULL,
                                     `overdue` TINYINT(4) NULL DEFAULT NULL,
                                     PRIMARY KEY (`autoId`) USING BTREE,
                                     UNIQUE INDEX `backupDatabaseId` (`backupDatabaseId`) USING BTREE,
                                     INDEX `isDeleted` (`isDeleted`) USING BTREE
)
    COLLATE='utf8mb4_general_ci'
ENGINE=InnoDB;
INSERT INTO `t_meta_entity` (`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`, `tags`) VALUES ('0000001-23b41a4c137a4ed3936082f9a1e6c9ae', 'BackupDatabase', '数据库备份', 't_backup_database', 56, 0, 1, 1, 0, 0, 0, '');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-0efe173fd5f542aa96a28b0a394e1098', 56, 'overdue', '是否过期', 'overdue', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-074ea19a4d5e4d4d95f850139bf3a07f', 56, 'state', '备份状态', 'state', 'Boolean', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-80e2359b8eaa45fe8f3725ff58408a64', 56, 'backupFile', '备份文件', 'backupFile', 'File', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"maxFileCount":1,"fileMaxSize":100,"uploadFileTypes":[],"uploadHint":"","validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-0fcab017486e4e8c8998c3dc05af7ada', 56, 'errorLog', '失败日志', 'errorLog', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":1000,"rows":3,"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-4211f9a5fbe34e639ea8b1bc295ff236', 56, 'database', '库名', 'database', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', '[]', '{"minLength":0,"maxLength":200,"validators":[]}');
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-c3a1f435682540a49f2cf435d6b21ee1', 56, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-37551a97e1524040b65725652881e358', 56, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-8f4b95e51a0c45feb5d0384cf49bb7f8', 56, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-ebb714997f9049dcae71c74d288bbc37', 56, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1698492b7e4846158f7cbff7dda7bb9f', 56, 'backupDatabaseId', 'id主键', 'backupDatabaseId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-966ffa8cd74346938ca4b32aad06d42a', '2023-12-13 14:15:49', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33', '0000021-00000000000000000000000000000001', 'autoBackup', 'true', 'true');
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-be5281baccf8487db7c872948892d2ec', '2023-12-13 14:15:49', '0000021-00000000000000000000000000000001', '2023-12-13 14:18:33', '0000021-00000000000000000000000000000001', 'backupOverdueDay', '30', '30');


--version: 1.1.7
-- 新增钉钉配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b705139795c','2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', 'dingTalk', null, '{"openStatus":false,"dingTalkAppKey":null,"dingTalkAppSecret":null,"dingTalkAgentId":null}');
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b705139796c','2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', '2023-11-24 15:00:00', '0000021-00000000000000000000000000000001', 'homeURL', null, 'http://localhost');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-95a01257f4844734961a1700f5b5fb10', 21, 'dingTalkUserId', '钉钉用户ID', 'dingTalkUserId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"minLength\":0,\"maxLength\":200,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-95a01257f4844734961a1700f5b5fb11', 22, 'dingDepartmentId', '钉钉部门ID', 'dingDepartmentId', 'Text', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"minLength\":0,\"maxLength\":200,\"validators\":[]}');
ALTER TABLE `t_user` ADD COLUMN `dingTalkUserId` VARCHAR(200) NULL DEFAULT NULL COMMENT '钉钉用户ID' AFTER `avatar`;
ALTER TABLE `t_department` ADD COLUMN `dingDepartmentId` VARCHAR(200) NULL DEFAULT NULL COMMENT '钉钉部门ID' AFTER `description`;
DROP TABLE t_department_node;
UPDATE `t_meta_field` SET  `nullable` = 1, `creatable` = 1, `updatable` = 1   WHERE `fieldId` = '0000002-95a01257f4844734961a1700f5b5fb11';
UPDATE `t_meta_entity` SET `authorizable` = 0 WHERE `entityId` = '0000001-abe9b411152949e9b8fe21cb7f133977';


--version: 1.1.6
-- 新增审核部门负责人功能
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-4b6827eac6a24757ac6bdae48e297ff6', 22, 'departmentOwnerUser', '部门负责人', 'departmentOwnerUser', 'Reference', NULL, 0, 1, 1, 1, 0, 0, 0, 1, 'User,', '[{\"entityName\":\"User\",\"fieldList\":[\"userName\"]}]', '{\"searchDialogWidth\":520,\"validators\":[]}');
ALTER TABLE `t_department` ADD COLUMN `departmentOwnerUser` VARCHAR(40) DEFAULT NULL COMMENT '部门负责人';
REPLACE INTO `t_form_layout`(`formLayoutId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `layoutName`, `entityCode`, `layoutJson`) VALUES ('0000008-e427812a303a44e081cf7150148fc791', '2023-10-12 14:16:05', '0000021-00000000000000000000000000000001', '2023-12-04 11:56:03', '0000021-00000000000000000000000000000001', '默认表单布局', 22, '{\"widgetList\":[{\"key\":40463,\"type\":\"grid\",\"alias\":\"column-2-grid\",\"category\":\"container\",\"icon\":\"column-2-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"input\",\"alias\":\"\",\"icon\":\"text-field\",\"formItemFlag\":true,\"options\":{\"name\":\"departmentName\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"部门名称\",\"labelAlign\":\"\",\"type\":\"text\",\"defaultValue\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"readonly\":false,\"disabled\":false,\"hidden\":false,\"clearable\":true,\"showPassword\":false,\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"minLength\":null,\"maxLength\":null,\"showWordLimit\":false,\"prefixIcon\":\"\",\"suffixIcon\":\"\",\"appendButton\":false,\"appendButtonDisabled\":false,\"buttonIcon\":\"custom-search\",\"onCreated\":\"\",\"onMounted\":\"\",\"onInput\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\",\"onAppendButtonClick\":\"\"},\"nameReadonly\":true,\"id\":\"input99603\"}],\"options\":{\"name\":\"gridCol94789\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":\"\"},\"id\":\"grid-col-94789\"},{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"reference\",\"alias\":\"\",\"icon\":\"reference-field\",\"formItemFlag\":true,\"options\":{\"name\":\"parentDepartmentId\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"上级部门\",\"labelAlign\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"disabled\":false,\"hidden\":false,\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"newTest\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"prefixIcon\":\"\",\"suffixIcon\":\"\",\"buttonIcon\":\"Search\",\"onCreated\":\"\",\"onMounted\":\"\",\"onChange\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"reference28286\"}],\"options\":{\"name\":\"gridCol20275\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":[]},\"id\":\"grid-col-20275\"}],\"options\":{\"name\":\"grid91283\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid91283\"},{\"key\":52901,\"type\":\"grid\",\"alias\":\"column-2-grid\",\"category\":\"container\",\"icon\":\"column-2-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"reference\",\"alias\":\"\",\"icon\":\"reference-field\",\"formItemFlag\":true,\"options\":{\"name\":\"departmentOwnerUser\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"部门负责人\",\"labelAlign\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"disabled\":false,\"hidden\":false,\"required\":false,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"newTest\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"prefixIcon\":\"\",\"suffixIcon\":\"\",\"buttonIcon\":\"Search\",\"onCreated\":\"\",\"onMounted\":\"\",\"onChange\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"reference95876\"}],\"options\":{\"name\":\"gridCol79602\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":\"\"},\"id\":\"grid-col-79602\"},{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[],\"options\":{\"name\":\"gridCol73374\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":\"\"},\"id\":\"grid-col-73374\"}],\"options\":{\"name\":\"grid72233\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid72233\"},{\"type\":\"textarea\",\"icon\":\"textarea-field\",\"formItemFlag\":true,\"options\":{\"name\":\"description\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"部门说明\",\"labelAlign\":\"\",\"rows\":3,\"autosize\":false,\"defaultValue\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"readonly\":false,\"disabled\":false,\"hidden\":false,\"required\":false,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":\"\",\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"minLength\":null,\"maxLength\":null,\"showWordLimit\":false,\"onCreated\":\"\",\"onMounted\":\"\",\"onInput\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"textarea89661\"}],\"formConfig\":{\"modelName\":\"formData\",\"refName\":\"vForm\",\"rulesName\":\"rules\",\"labelWidth\":80,\"labelPosition\":\"left\",\"size\":\"\",\"labelAlign\":\"label-left-align\",\"cssCode\":\"\",\"customClass\":[],\"functions\":\"\",\"layoutType\":\"PC\",\"jsonVersion\":3,\"dataSources\":[],\"onFormCreated\":\"\",\"onFormMounted\":\"\",\"onFormDataChange\":\"\",\"onFormValidate\":\"\"}}');
ALTER TABLE `t_approval_history` MODIFY COLUMN `approver` char(40) DEFAULT NULL COMMENT '审批人';
-- 触发器日志
INSERT INTO `t_meta_field` (`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-672cd1821d5b4d74b1be8f236cf1a0d1', 53, 'errorLog', '异常日志', 'errorLog', 'TextArea', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{"minLength":0,"maxLength":9000,"rows":3,"validators":[]}');
ALTER TABLE `t_trigger_log` ADD COLUMN `errorLog` TEXT NULL DEFAULT NULL COLLATE 'utf8mb4_general_ci' ;

--version: 1.1.5
-- 新增云存储配置
INSERT INTO `t_system_setting` (`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-dece6cdae97446dfbc4c4b705139792c', '2023-11-23 16:58:48', '0000021-00000000000000000000000000000001', '2023-11-23 16:58:44', '0000021-00000000000000000000000000000001', 'cloudStorage', '{"openStatus":false}', '{"openStatus":false}');

--version: 1.1.4
-- 实体增加标签分类字段
ALTER TABLE `t_meta_entity`
    ADD COLUMN `tags` VARCHAR(500) NULL DEFAULT NULL COMMENT '分类标签' AFTER `assignable`,
	ADD INDEX `tags` (`tags`);
-- 删除已废弃的系统参数dbVersion
DELETE FROM `t_system_setting` WHERE  `settingName`='dbVersion';


--version: 0.1.3
-- 跟进、待办表单设计数据
-- t_form_layout
REPLACE INTO `t_form_layout`(`formLayoutId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `layoutName`, `entityCode`, `layoutJson`) VALUES ('0000008-209e66e953694bd498e977c2e0d9cdfc', '2023-11-01 11:22:38', '0000021-00000000000000000000000000000001', '2023-11-01 11:56:52', '0000021-00000000000000000000000000000001', '默认表单布局', 54, '{\"widgetList\":[{\"key\":70498,\"type\":\"grid\",\"alias\":\"column-1-grid\",\"category\":\"container\",\"icon\":\"column-1-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"select\",\"icon\":\"select-field\",\"formItemFlag\":true,\"options\":{\"name\":\"wayType\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"跟进方式\",\"labelAlign\":\"\",\"defaultValue\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"disabled\":false,\"hidden\":false,\"clearable\":true,\"filterable\":false,\"allowCreate\":false,\"remote\":false,\"automaticDropdown\":false,\"multiple\":false,\"multipleLimit\":0,\"collapseTags\":false,\"dsEnabled\":false,\"dsName\":\"\",\"dataSetName\":\"\",\"labelKey\":\"label\",\"valueKey\":\"value\",\"optionValueType\":\"\",\"optionItems\":[{\"value\":1,\"label\":\"微信\",\"displayOrder\":1},{\"value\":2,\"label\":\"电话\",\"displayOrder\":2},{\"value\":3,\"label\":\"面对面\",\"displayOrder\":3},{\"value\":4,\"label\":\"邮件\",\"displayOrder\":4}],\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"onCreated\":\"\",\"onMounted\":\"\",\"onRemoteQuery\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"optionItemsReadonly\":true,\"id\":\"select72488\"}],\"options\":{\"name\":\"gridCol50560\",\"hidden\":false,\"span\":24,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":24,\"sm\":24,\"xs\":24,\"customClass\":[]},\"id\":\"grid-col-50560\"}],\"options\":{\"name\":\"grid87557\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid87557\"},{\"key\":70498,\"type\":\"grid\",\"alias\":\"column-1-grid\",\"category\":\"container\",\"icon\":\"column-1-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"textarea\",\"icon\":\"textarea-field\",\"formItemFlag\":true,\"options\":{\"name\":\"content\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"跟进内容\",\"labelAlign\":\"\",\"rows\":3,\"autosize\":false,\"defaultValue\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"readonly\":false,\"disabled\":false,\"hidden\":false,\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":\"\",\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"minLength\":null,\"maxLength\":null,\"showWordLimit\":false,\"onCreated\":\"\",\"onMounted\":\"\",\"onInput\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"textarea69929\"}],\"options\":{\"name\":\"gridCol75210\",\"hidden\":false,\"span\":24,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":24,\"sm\":24,\"xs\":24,\"customClass\":\"\"},\"id\":\"grid-col-75210\"}],\"options\":{\"name\":\"grid102744\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid102744\"},{\"key\":70498,\"type\":\"grid\",\"alias\":\"column-1-grid\",\"category\":\"container\",\"icon\":\"column-1-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"picture-upload\",\"icon\":\"picture-upload-field\",\"formItemFlag\":true,\"options\":{\"name\":\"picture\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"图片\",\"labelAlign\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"columnWidth\":\"200px\",\"disabled\":false,\"hidden\":false,\"required\":false,\"requiredHint\":\"\",\"customRule\":\"\",\"customRuleHint\":\"\",\"uploadURL\":\"DSV[\'uploadServer\'] + \'/picture/upload\'\",\"uploadTip\":\"\",\"withCredentials\":true,\"multipleSelect\":false,\"showFileList\":true,\"limit\":3,\"fileMaxSize\":5,\"fileTypes\":[\"jpg\",\"jpeg\",\"png\"],\"customClass\":\"\",\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"onCreated\":\"\",\"onMounted\":\"\",\"onBeforeUpload\":\"\",\"onUploadSuccess\":\"\",\"onUploadError\":\"\",\"onFileRemove\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"pictureupload101125\"}],\"options\":{\"name\":\"gridCol96252\",\"hidden\":false,\"span\":24,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":24,\"sm\":24,\"xs\":24,\"customClass\":\"\"},\"id\":\"grid-col-96252\"}],\"options\":{\"name\":\"grid62378\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":\"\"},\"id\":\"grid62378\"},{\"key\":70498,\"type\":\"grid\",\"alias\":\"column-1-grid\",\"category\":\"container\",\"icon\":\"column-1-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"file-upload\",\"icon\":\"file-upload-field\",\"formItemFlag\":true,\"options\":{\"name\":\"attachment\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"附件上传\",\"labelAlign\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"columnWidth\":\"200px\",\"disabled\":false,\"hidden\":false,\"required\":false,\"requiredHint\":\"\",\"customRule\":\"\",\"customRuleHint\":\"\",\"uploadURL\":\"DSV[\'uploadServer\'] + \'/file/upload\'\",\"uploadTip\":\"\",\"withCredentials\":true,\"multipleSelect\":false,\"showFileList\":true,\"limit\":3,\"fileMaxSize\":5,\"fileTypes\":[\"doc\",\"docx\",\"xls\",\"xlsx\"],\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"onCreated\":\"\",\"onMounted\":\"\",\"onBeforeUpload\":\"\",\"onUploadSuccess\":\"\",\"onUploadError\":\"\",\"onFileRemove\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"fileupload85634\"}],\"options\":{\"name\":\"gridCol83930\",\"hidden\":false,\"span\":24,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":24,\"sm\":24,\"xs\":24,\"customClass\":\"\"},\"id\":\"grid-col-83930\"}],\"options\":{\"name\":\"grid86828\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid86828\"}],\"formConfig\":{\"modelName\":\"formData\",\"refName\":\"vForm\",\"rulesName\":\"rules\",\"labelWidth\":80,\"labelPosition\":\"left\",\"size\":\"\",\"labelAlign\":\"label-left-align\",\"cssCode\":\"\",\"customClass\":[],\"functions\":\"\",\"layoutType\":\"PC\",\"jsonVersion\":3,\"dataSources\":[],\"onFormCreated\":\"\",\"onFormMounted\":\"\",\"onFormDataChange\":\"\",\"onFormValidate\":\"\"}}');
REPLACE INTO `t_form_layout`(`formLayoutId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `layoutName`, `entityCode`, `layoutJson`) VALUES ('0000008-74c86b125cd146c3b6cfef80d3d2b193', '2023-11-01 11:23:12', '0000021-00000000000000000000000000000001', '2023-11-01 11:59:17', '0000021-00000000000000000000000000000001', '默认表单布局', 55, '{\"widgetList\":[{\"key\":66893,\"type\":\"grid\",\"alias\":\"column-2-grid\",\"category\":\"container\",\"icon\":\"column-2-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"date\",\"icon\":\"date-field\",\"formItemFlag\":true,\"options\":{\"name\":\"todoDate\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"待办时间\",\"labelAlign\":\"\",\"type\":\"date\",\"defaultValue\":null,\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"autoFullWidth\":true,\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"readonly\":false,\"disabled\":false,\"hidden\":false,\"clearable\":true,\"editable\":false,\"format\":\"YYYY-MM-DD\",\"valueFormat\":\"YYYY-MM-DD\",\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"onCreated\":\"\",\"onMounted\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"date50461\"}],\"options\":{\"name\":\"gridCol65324\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":[]},\"id\":\"grid-col-65324\"},{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"check-tag\",\"icon\":\"check-tag-field\",\"formItemFlag\":true,\"options\":{\"name\":\"remindType\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"提醒方式\",\"labelAlign\":\"\",\"defaultValue\":null,\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"disabled\":false,\"hidden\":false,\"dsEnabled\":false,\"dsName\":\"\",\"dataSetName\":\"\",\"labelKey\":\"label\",\"valueKey\":\"value\",\"optionValueType\":\"\",\"optionItems\":[{\"value\":1,\"label\":\"通知\",\"displayOrder\":1},{\"value\":2,\"label\":\"短信\",\"displayOrder\":2},{\"value\":3,\"label\":\"邮件\",\"displayOrder\":3}],\"required\":false,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"onCreated\":\"\",\"onMounted\":\"\",\"onChange\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"optionItemsReadonly\":true,\"id\":\"checktag111215\"}],\"options\":{\"name\":\"gridCol42047\",\"hidden\":false,\"span\":12,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":12,\"sm\":12,\"xs\":12,\"customClass\":[]},\"id\":\"grid-col-42047\"}],\"options\":{\"name\":\"grid46255\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":[]},\"id\":\"grid46255\"},{\"key\":16741,\"type\":\"grid\",\"alias\":\"column-1-grid\",\"category\":\"container\",\"icon\":\"column-1-grid\",\"cols\":[{\"type\":\"grid-col\",\"category\":\"container\",\"icon\":\"grid-col\",\"internal\":true,\"widgetList\":[{\"type\":\"textarea\",\"icon\":\"textarea-field\",\"formItemFlag\":true,\"options\":{\"name\":\"todoItem\",\"keyNameEnabled\":false,\"keyName\":\"\",\"label\":\"待办事项\",\"labelAlign\":\"\",\"rows\":3,\"autosize\":false,\"defaultValue\":\"\",\"placeholder\":\"\",\"columnWidth\":\"200px\",\"size\":\"\",\"labelWidth\":null,\"labelHidden\":false,\"labelWrap\":false,\"readonly\":false,\"disabled\":false,\"hidden\":false,\"required\":true,\"requiredHint\":\"\",\"validation\":\"\",\"validationHint\":\"\",\"customClass\":[],\"labelIconClass\":null,\"labelIconPosition\":\"rear\",\"labelTooltip\":null,\"minLength\":null,\"maxLength\":null,\"showWordLimit\":false,\"onCreated\":\"\",\"onMounted\":\"\",\"onInput\":\"\",\"onChange\":\"\",\"onFocus\":\"\",\"onBlur\":\"\",\"onValidate\":\"\"},\"nameReadonly\":true,\"id\":\"textarea83445\"}],\"options\":{\"name\":\"gridCol49822\",\"hidden\":false,\"span\":24,\"offset\":0,\"push\":0,\"pull\":0,\"responsive\":false,\"md\":24,\"sm\":24,\"xs\":24,\"customClass\":\"\"},\"id\":\"grid-col-49822\"}],\"options\":{\"name\":\"grid71358\",\"hidden\":false,\"gutter\":12,\"colHeight\":null,\"customClass\":\"\"},\"id\":\"grid71358\"}],\"formConfig\":{\"modelName\":\"formData\",\"refName\":\"vForm\",\"rulesName\":\"rules\",\"labelWidth\":80,\"labelPosition\":\"left\",\"size\":\"\",\"labelAlign\":\"label-left-align\",\"cssCode\":\"\",\"customClass\":[],\"functions\":\"\",\"layoutType\":\"PC\",\"jsonVersion\":3,\"dataSources\":[],\"onFormCreated\":\"\",\"onFormMounted\":\"\",\"onFormDataChange\":\"\",\"onFormValidate\":\"\"}}');


--version: 0.1.2
-- 跟进表
CREATE TABLE `t_follow_up`
(
    `autoId`     int(11) NOT NULL AUTO_INCREMENT,
    `followUpId` char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `createdOn`  datetime(0) NOT NULL,
    `createdBy`  char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `modifiedOn` datetime(0) NULL DEFAULT NULL,
    `modifiedBy` char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `isDeleted`  tinyint(4) NULL DEFAULT 0,
    `content`    text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
    `recordId`   char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `attachment` text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
    `wayType`    smallint(6) NULL DEFAULT NULL,
    `picture`    text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
    PRIMARY KEY (`autoId`) USING BTREE,
    INDEX        `isDeleted`(`isDeleted`) USING BTREE,
    UNIQUE INDEX `followUpId`(`followUpId`) USING BTREE,
    INDEX        `recordId`(`recordId`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 6 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- 待办任务表
CREATE TABLE `t_todo_task`
(
    `autoId`          int(11) NOT NULL AUTO_INCREMENT,
    `todoTaskId`      char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `createdOn`       datetime(0) NOT NULL,
    `createdBy`       char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `ownerUser`       char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `ownerDepartment` char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NOT NULL,
    `modifiedOn`      datetime(0) NULL DEFAULT NULL,
    `modifiedBy`      char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `isDeleted`       tinyint(4) NULL DEFAULT 0,
    `todoItem`        text CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL,
    `todoDate`        date NULL DEFAULT NULL,
    `remindType`      varchar(300) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    `recordId`        char(40) CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci NULL DEFAULT NULL,
    PRIMARY KEY (`autoId`) USING BTREE,
    INDEX             `todoDate`(`todoDate`) USING BTREE,
    INDEX             `isDeleted`(`isDeleted`) USING BTREE,
    UNIQUE INDEX `todoTaskId`(`todoTaskId`) USING BTREE,
    INDEX             `recordId`(`recordId`) USING BTREE
) ENGINE = InnoDB AUTO_INCREMENT = 1 CHARACTER SET = utf8mb4 COLLATE = utf8mb4_general_ci ROW_FORMAT = Dynamic;


-- t_meta_entity

INSERT INTO `t_meta_entity`(`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`) VALUES ('0000001-876020be28a547ad8605c23a51e7e62e', 'TodoTask', '待办', 't_todo_task', 55, 0, NULL, 1, 1, 1, 0, 0);
INSERT INTO `t_meta_entity`(`entityId`, `name`, `label`, `physicalName`, `entityCode`, `detailEntityFlag`, `mainEntity`, `layoutable`, `listable`, `authorizable`, `shareable`, `assignable`) VALUES ('0000001-aa2f0787e3e243d2a23179e85bb92110', 'FollowUp', '跟进', 't_follow_up', 54, 0, NULL, 1, 1, 0, 0, 0);

-- t_meta_field
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-0c3868eec7c743628a4a8c513e16d904', 54, 'attachment', '附件上传', 'attachment', 'File', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"maxFileCount\":10,\"fileMaxSize\":50,\"uploadFileTypes\":[],\"uploadHint\":\"\",\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-5a39a8f047b94f1bbe130022967288b4', 54, 'content', '跟进内容', 'content', 'TextArea', NULL, 0, 0, 1, 1, 0, 1, 0, 1, '', '[]', '{\"minLength\":0,\"maxLength\":1000,\"rows\":3,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-24c7189c547248afbe203f1e354a0a21', 54, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1d9366d0af184509884e6461be26435a', 54, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-ea47b954763a4524b78fb69bfaea85da', 54, 'followUpId', 'id主键', 'followUpId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-008615c81eb747978ef30b1c031b7eab', 54, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-5cd4a44b6e4e4d209820400a76347ba1', 54, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-3a5cc9517cfb4ef39a70417484a80fad', 54, 'picture', '图片', 'picture', 'Picture', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"maxFileCount\":9,\"fileMaxSize\":50,\"uploadFileTypes\":[\"jpeg\",\"png\",\"gif\"],\"uploadHint\":\"\",\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-a9f58eb61d444793a6daa10205bc7351', 54, 'recordId', '关联记录', 'recordId', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 0, 'DemoCompany,', '[{\"entityName\":\"DemoCompany\",\"fieldList\":[\"companyName\"]}]', '{\"searchDialogWidth\":520,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-37bf6dca7ac844aa86c9713935bf264c', 54, 'wayType', '跟进方式', 'wayType', 'Option', NULL, 0, 1, 1, 1, 0, 0, 0, 1, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-8bb6358788be4db780de943da523c7db', 55, 'createdBy', '创建用户', 'createdBy', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-0e12325b04bd4dc2af50af19f2e2b087', 55, 'createdOn', '创建时间', 'createdOn', 'DateTime', NULL, 0, 0, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-8f4a5be5b9394d61bc0be2f0ea7c067e', 55, 'modifiedBy', '修改用户', 'modifiedBy', 'Reference', NULL, 0, 1, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-4318801d32664d03ad17ca2895094b8a', 55, 'modifiedOn', '最近修改时间', 'modifiedOn', 'DateTime', NULL, 0, 1, 0, 0, 0, 0, 0, 0, '', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-483346e66d0e40d693a6828379dfb66a', 55, 'ownerDepartment', '所属部门', 'ownerDepartment', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'Department,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-b800b2f9e0794bdba325fad79a3e0f56', 55, 'ownerUser', '所属用户', 'ownerUser', 'Reference', NULL, 0, 0, 0, 0, 0, 0, 0, 0, 'User,', NULL, NULL);
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-2064d11137764537abb05f189a54b401', 55, 'recordId', '关联记录', 'recordId', 'AnyReference', NULL, 0, 0, 1, 1, 0, 0, 0, 1, 'DemoCompany,', '[{\"entityName\":\"DemoCompany\",\"fieldList\":[\"companyName\",\"shortName\"]}]', '{\"searchDialogWidth\":520,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-5b4c43da18694069bbc805a2d908cc47', 55, 'remindType', '提醒方式', 'remindType', 'Tag', NULL, 0, 1, 1, 1, 0, 0, 0, 0, '', NULL, '{\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-74d0011997bf49bbbc891329cfe708b1', 55, 'todoDate', '待办时间', 'todoDate', 'Date', NULL, 0, 0, 1, 1, 0, 0, 0, 1, '', NULL, '{\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-ebb0f83c8d7849fabed5ccbccbd836fa', 55, 'todoItem', '待办事项', 'todoItem', 'TextArea', NULL, 0, 0, 1, 1, 0, 0, 0, 0, '', NULL, '{\"minLength\":0,\"maxLength\":1000,\"rows\":3,\"validators\":[]}');
INSERT INTO `t_meta_field`(`fieldId`, `entityCode`, `name`, `label`, `physicalName`, `type`, `description`, `displayOrder`, `nullable`, `creatable`, `updatable`, `idFieldFlag`, `nameFieldFlag`, `mainDetailFieldFlag`, `defaultMemberOfListFlag`, `referTo`, `referenceSetting`, `fieldViewModel`) VALUES ('0000002-1f70b9b3686949c689cc70a0dcbd2afc', 55, 'todoTaskId', 'id主键', 'todoTaskId', 'PrimaryKey', NULL, 0, 0, 0, 0, 1, 0, 0, 0, '', NULL, NULL);

-- t_option_item
INSERT INTO `t_option_item`(`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-fbd8565a28e44a8d9b8f12eb1008e8e5', 'FollowUp', 'wayType', 1, '微信', 1, 0, '2023-11-01 11:33:58');
INSERT INTO `t_option_item`(`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-22d99b682a084ff9972ebfc4e032fd48', 'FollowUp', 'wayType', 2, '电话', 2, 0, '2023-11-01 11:33:58');
INSERT INTO `t_option_item`(`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-2c00b1850bd0435ca10bf0c4f7c67a95', 'FollowUp', 'wayType', 3, '面对面', 3, 0, '2023-11-01 11:33:58');
INSERT INTO `t_option_item`(`optionItemId`, `entityName`, `fieldName`, `value`, `label`, `displayOrder`, `systemFlag`, `timestamp`) VALUES ('0000003-9906d9b78fe8444eae1a283988ac24ec', 'FollowUp', 'wayType', 4, '邮件', 4, 0, '2023-11-01 11:33:58');

-- t_tag_item
INSERT INTO `t_tag_item`(`tagItemId`, `entityName`, `fieldName`, `value`, `displayOrder`, `timestamp`) VALUES ('0000004-4bc3957014f2479784fbb53c064307c1', 'TodoTask', 'remindType', '通知', 1, '2023-11-01 11:59:21');
INSERT INTO `t_tag_item`(`tagItemId`, `entityName`, `fieldName`, `value`, `displayOrder`, `timestamp`) VALUES ('0000004-d9d44c5ad77845fda140f2758ad73411', 'TodoTask', 'remindType', '短信', 2, '2023-11-01 11:59:21');
INSERT INTO `t_tag_item`(`tagItemId`, `entityName`, `fieldName`, `value`, `displayOrder`, `timestamp`) VALUES ('0000004-ba5dbce6e2a94f9398dc8db5cb5b2f9e', 'TodoTask', 'remindType', '邮件', 3, '2023-11-01 11:59:21');

-- t_system_setting
INSERT INTO `t_system_setting`(`systemSettingId`, `createdOn`, `createdBy`, `modifiedOn`, `modifiedBy`, `settingName`, `settingValue`, `defaultValue`) VALUES ('0000007-a008803fba7142fe862eb72bd36eae85', '2023-11-15 17:15:22', '0000021-00000000000000000000000000000001', '2023-11-15 17:15:22', '0000021-00000000000000000000000000000001', 'todoTaskCorn', '0 0 10 * * ?', '0 0 10 * * ?');

-- t_layout_config
INSERT INTO `t_layout_config`(`layoutConfigId`, `configName`, `entityCode`, `config`, `applyType`, `shareTo`, `createdOn`, `createdBy`, `ownerUser`, `ownerDepartment`, `modifiedOn`, `modifiedBy`, `isDeleted`) VALUES ('0000015-2492dd9cd34a48209d7c52e920991d79', NULL, 54, '[{\"isUpdatable\":true,\"fieldName\":\"wayType\",\"isNameField\":false,\"fieldLabel\":\"跟进方式\",\"isNullable\":true,\"isCreatable\":true,\"fieldType\":\"Option\",\"columnSort\":\"\"},{\"columnWidth\":480,\"columnSort\":\"\",\"columnAliasName\":\"\",\"isUpdatable\":true,\"fieldName\":\"content\",\"isNameField\":true,\"fieldLabel\":\"跟进内容\",\"isNullable\":false,\"isCreatable\":true,\"fieldType\":\"TextArea\",\"columnEditInx\":1},{\"columnWidth\":240,\"columnSort\":\"\",\"columnAliasName\":\"\",\"isUpdatable\":true,\"fieldName\":\"picture\",\"isNameField\":false,\"fieldLabel\":\"图片\",\"isNullable\":true,\"isCreatable\":true,\"fieldType\":\"Picture\",\"columnEditInx\":2},{\"isUpdatable\":false,\"fieldName\":\"createdOn\",\"isNameField\":false,\"fieldLabel\":\"创建时间\",\"isNullable\":false,\"isCreatable\":false,\"fieldType\":\"DateTime\",\"columnSort\":\"\"}]', 'LIST', 'ALL', '2023-11-16 17:22:19', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-16 17:25:30', '0000021-00000000000000000000000000000001', 0);
INSERT INTO `t_layout_config`(`layoutConfigId`, `configName`, `entityCode`, `config`, `applyType`, `shareTo`, `createdOn`, `createdBy`, `ownerUser`, `ownerDepartment`, `modifiedOn`, `modifiedBy`, `isDeleted`) VALUES ('0000015-c851159e202b421f8e0d676231f9ee4d', NULL, 55, '[{\"isUpdatable\":true,\"fieldName\":\"remindType\",\"isNameField\":false,\"fieldLabel\":\"提醒方式\",\"isNullable\":true,\"isCreatable\":true,\"fieldType\":\"Tag\",\"columnSort\":\"\"},{\"columnWidth\":500,\"columnSort\":\"\",\"columnAliasName\":\"\",\"isUpdatable\":true,\"fieldName\":\"todoItem\",\"isNameField\":false,\"fieldLabel\":\"待办事项\",\"isNullable\":false,\"isCreatable\":true,\"fieldType\":\"TextArea\",\"columnEditInx\":1},{\"columnWidth\":220,\"columnSort\":\"\",\"columnAliasName\":\"\",\"isUpdatable\":true,\"fieldName\":\"todoDate\",\"isNameField\":false,\"fieldLabel\":\"待办时间\",\"isNullable\":false,\"isCreatable\":true,\"fieldType\":\"Date\",\"columnEditInx\":2},{\"isUpdatable\":false,\"fieldName\":\"createdOn\",\"isNameField\":false,\"fieldLabel\":\"创建时间\",\"isNullable\":false,\"isCreatable\":false,\"fieldType\":\"DateTime\",\"columnSort\":\"\"}]', 'LIST', 'ALL', '2023-11-16 17:22:42', '0000021-00000000000000000000000000000001', '0000021-00000000000000000000000000000001', '0000022-00000000000000000000000000000001', '2023-11-16 17:26:30', '0000021-00000000000000000000000000000001', 0);
