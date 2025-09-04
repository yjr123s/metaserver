package cn.granitech.web.pojo;


import org.springframework.stereotype.Component;

@Component
public class ContractQuery {
        private String startDate;       // 开始时间
        private String endDate;         // 结束时间
        private String manufacturer;    // 厂商名称
        private String product;         // 品种名称

        // Getters and Setters
        public String getStartDate() {
            return startDate;
        }

        public void setStartDate(String startDate) {
            this.startDate = startDate;
        }

        public String getEndDate() {
            return endDate;
        }

        public void setEndDate(String endDate) {
            this.endDate = endDate;
        }

        public String getManufacturer() {
            return manufacturer;
        }

        public void setManufacturer(String manufacturer) {
            this.manufacturer = manufacturer;
        }

        public String getProduct() {
            return product;
        }

        public void setProduct(String product) {
            this.product = product;
        }
    }


