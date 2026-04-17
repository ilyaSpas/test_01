package sx.projects.pgumo.swagger.portal.targeting.bean;

import java.util.List;

public class Topic {

    private Integer id;
    private String code;
    private List<String> banners;

    public Topic(Integer id, String code, List<String> banners) {
        this.id = id;
        this.code = code;
        this.banners = banners;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public List<String> getBanners() {
        return banners;
    }

    public void setBanners(List<String> banners) {
        this.banners = banners;
    }
}
