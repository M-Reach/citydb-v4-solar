package config;

import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import java.util.ArrayList;

public class ShadowingFeatureTypeListWrapper {

    private ArrayList<ShadowingFeatureType> list = new ArrayList<>();

    public void setList(ArrayList<ShadowingFeatureType> list) {
        this.list = list;
    }

    @XmlElementWrapper(name = "ShadowingFeatureTypes")
    @XmlElement(name = "ShadowingFeatureType")
    public ArrayList<ShadowingFeatureType> getList() {
        return list;
    }
}

