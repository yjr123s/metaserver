package cn.granitech.business.plugins.report;

import cn.granitech.variantorm.metadata.ID;
import cn.granitech.variantorm.persistence.EntityRecord;
import org.dom4j.DocumentException;

import java.io.IOException;
import java.io.OutputStream;

public interface MetaReportService {

    String exportEntityData(ID reportConfigId, ID recordId, OutputStream outputStream) throws IOException;
    String exportEntityData(EntityRecord reportRecord, ID recordId, OutputStream outputStream) throws IOException;

    String exportPDF(EntityRecord reportRecord, ID recordId, OutputStream outputStream);

}
