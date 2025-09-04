package cn.granitech.integration.wxwork;

public class RedirectUri {

    private String pcRedirectUri;
    private String mobileRedirectUri;

    public RedirectUri(String pcRedirectUri, String mobileRedirectUri) {
        this.pcRedirectUri = pcRedirectUri;
        this.mobileRedirectUri = mobileRedirectUri;
    }

    public String getPcRedirectUri() {
        return pcRedirectUri;
    }

    public void setPcRedirectUri(String pcRedirectUri) {
        this.pcRedirectUri = pcRedirectUri;
    }

    public String getMobileRedirectUri() {
        return mobileRedirectUri;
    }

    public void setMobileRedirectUri(String mobileRedirectUri) {
        this.mobileRedirectUri = mobileRedirectUri;
    }
}
