package octree;

import config.ShadowingFeatureTypeListWrapper;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.HashMap;
import java.util.Map;


@XmlRootElement(name = "indexMap")
@XmlAccessorType(XmlAccessType.FIELD)
public class IndexMapping {

    public Map<Integer, ShadowingFeatureTypeListWrapper> getIndexMap() {
        return indexMap;
    }

    public void setIndexMap(Map<Integer, ShadowingFeatureTypeListWrapper> indexMap) {
        this.indexMap = indexMap;
    }

    @XmlElementWrapper(name = "INDEX-Mappings", namespace = "https://github.com/tum-gis/citydb-v4-solar/")
    private Map<Integer, ShadowingFeatureTypeListWrapper> indexMap = new HashMap<>();
}

