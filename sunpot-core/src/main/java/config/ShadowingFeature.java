package config;

import javax.xml.bind.annotation.XmlAttribute;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlElementWrapper;
import javax.xml.bind.annotation.XmlRootElement;
import java.util.ArrayList;


@XmlRootElement
public class ShadowingFeature {

    // private members ----------------------------------------------------------
    private ShadowingFeatureType type;
    private ArrayList<String> gmlids;

    // constructor --------------------------------------------------------------
    public ShadowingFeature() {
    }

    public ShadowingFeature(ShadowingFeatureType type, ArrayList<String> gmlids) {
        super();
        this.type = type;
        this.gmlids = gmlids;
    }

    public ShadowingFeature(ShadowingFeatureType type) {
        super();
        this.type = type;
    }

    // class methods ------------------------------------------------------------
    // public methods -----------------------------------------------------------

    /*
     * (non-Javadoc)
     * @see java.lang.Object#toString()
     */
    @Override
    public String toString() {
        return String.format("ShadowingFeature [type=%s, gmlids=%s]", type,
          gmlids);
    }

    // private methods ----------------------------------------------------------
    // getter -------------------------------------------------------------------

    /**
     * @return the type
     */
    @XmlAttribute(name = "type")
    public ShadowingFeatureType getType() {
        return type;
    }

    /**
     * @return the gmlids
     */
    @XmlElementWrapper(name = "GMLIDs")
    @XmlElement(name = "GMLID")
    public ArrayList<String> getGmlids() {
        return gmlids;
    }

    public boolean addGMLID(String gmlid) {
        if (this.gmlids == null) {
            this.gmlids = new ArrayList<String>();
        }
        return this.gmlids.add(gmlid);
    }

    public boolean addAllGMLIDs(String[] gmlids) {
        if (this.gmlids == null) {
            this.gmlids = new ArrayList<String>();
        }
        boolean flag = true;
        for (int i = 0; i < gmlids.length; i++) {
            if (!this.gmlids.add(gmlids[i]))
                flag = false;
        }
        return flag;
    }

    public boolean removeGMLID(String gmlid) {
        if (this.gmlids == null) {
            return false;
        }
        return this.gmlids.remove(gmlid);
    }

    // setter -------------------------------------------------------------------

    /**
     * @param type the type to set
     */
    public void setType(ShadowingFeatureType type) {
        this.type = type;
    }

    /**
     * @param gmlids the gmlids to set
     */
    public void setGmlids(ArrayList<String> gmlids) {
        this.gmlids = gmlids;
    }
}
