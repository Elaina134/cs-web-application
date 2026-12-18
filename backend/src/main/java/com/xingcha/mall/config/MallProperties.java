package com.xingcha.mall.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * 项目自定义配置。
 */
@ConfigurationProperties(prefix = "mall")
public class MallProperties {

    /** 商品封面等上传文件的本地目录。 */
    private String uploadDir = "./uploads";

    /** 对外访问站点的基础地址，例如 http://服务器公网IP。 */
    private String publicBaseUrl = "";

    /** 测试收件邮箱。 */
    private String mailTestTo = "";

    /** 初始管理员账号；为空时跳过管理员初始化。 */
    private String adminUsername = "";

    /** 初始管理员密码；为空时跳过管理员初始化。 */
    private String adminPassword = "";

    public String getUploadDir() {
        return uploadDir;
    }

    public void setUploadDir(String uploadDir) {
        this.uploadDir = uploadDir;
    }

    public String getPublicBaseUrl() {
        return publicBaseUrl;
    }

    public void setPublicBaseUrl(String publicBaseUrl) {
        this.publicBaseUrl = publicBaseUrl;
    }

    public String getMailTestTo() {
        return mailTestTo;
    }

    public void setMailTestTo(String mailTestTo) {
        this.mailTestTo = mailTestTo;
    }

    public String getAdminUsername() {
        return adminUsername;
    }

    public void setAdminUsername(String adminUsername) {
        this.adminUsername = adminUsername;
    }

    public String getAdminPassword() {
        return adminPassword;
    }

    public void setAdminPassword(String adminPassword) {
        this.adminPassword = adminPassword;
    }
}
