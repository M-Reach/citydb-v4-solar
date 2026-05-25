package octree;

import geometry.BBox;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.Objects;

@XmlRootElement(name = "indexConfig")
@XmlAccessorType(XmlAccessType.FIELD)
public class OctreeConfig implements Comparable<OctreeConfig> {

    private int id;
    private int maxlevels = 9;
    private int maxElements = 10;
    private BBox maxExtend;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getMaxlevels() {
        return maxlevels;
    }

    public void setMaxlevels(int maxlevels) {
        this.maxlevels = maxlevels;
    }

    public int getMaxElements() {
        return maxElements;
    }

    public void setMaxElements(int maxElements) {
        this.maxElements = maxElements;
    }

    public BBox getMaxExtend() {
        return maxExtend;
    }

    public void setMaxExtend(BBox maxExtend) {
        this.maxExtend = maxExtend;
    }

    @Override
    public int compareTo(OctreeConfig o) {
        if (this == o) return 0;
        if (o == null || getClass() != o.getClass()) return 0;
        OctreeConfig that = o;
        if (this.getId() > that.getId()) return 1;
        if (this.getId() == that.getId()) return 0;
        if (this.getId() < that.getId()) return -1;
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        OctreeConfig that = (OctreeConfig) o;
        return id == that.id &&
          maxlevels == that.maxlevels &&
          maxElements == that.maxElements;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
