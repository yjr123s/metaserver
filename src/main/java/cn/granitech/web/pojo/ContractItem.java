package cn.granitech.web.pojo;

import org.springframework.stereotype.Component;

@Component
public class ContractItem {
    private String manufacturerName; // 厂家名称
    private String contractDate;     // 合同日期
    private String productName;      // 品种名称
    private Integer contractQuantity;// 合同数量
    private Integer deliveryQuantity;// 送货数量
    private Integer storageQuantity; // 入库数量

    // Getters and Setters
    public String getManufacturerName() {
        return manufacturerName;
    }

    public void setManufacturerName(String manufacturerName) {
        this.manufacturerName = manufacturerName;
    }

    public String getContractDate() {
        return contractDate;
    }

    public void setContractDate(String contractDate) {
        this.contractDate = contractDate;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getContractQuantity() {
        return contractQuantity;
    }

    public void setContractQuantity(Integer contractQuantity) {
        this.contractQuantity = contractQuantity;
    }

    public Integer getDeliveryQuantity() {
        return deliveryQuantity;
    }

    public void setDeliveryQuantity(Integer deliveryQuantity) {
        this.deliveryQuantity = deliveryQuantity;
    }

    public Integer getStorageQuantity() {
        return storageQuantity;
    }

    public void setStorageQuantity(Integer storageQuantity) {
        this.storageQuantity = storageQuantity;
    }


    public ContractItem[] search(String query) {
        return new ContractItem[7];
    }

}
