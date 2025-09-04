package cn.granitech.web.pojo;

import cn.granitech.util.person.entity.GenerateTemplate;

import java.util.List;

public class ExportMasterSlaveDto {
    private ListQueryRequestBody listQueryRequestBody;
    private List<GenerateTemplate> generateTemplates;

    public ListQueryRequestBody getListQueryRequestBody() {
        return listQueryRequestBody;
    }

    public void setListQueryRequestBody(ListQueryRequestBody listQueryRequestBody) {
        this.listQueryRequestBody = listQueryRequestBody;
    }

    public List<GenerateTemplate> getGenerateTemplates() {
        return generateTemplates;
    }

    public void setGenerateTemplates(List<GenerateTemplate> generateTemplates) {
        this.generateTemplates = generateTemplates;
    }
}
