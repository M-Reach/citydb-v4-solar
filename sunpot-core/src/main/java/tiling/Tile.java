
package tiling;

import geometry.BBox;

public class Tile {

    private BBox bbox;

    public Tile(BBox bbox) {
        this.bbox = bbox;
    }

    public BBox getBbox() {
        return bbox;
    }

    public void setBbox(BBox bbox) {
        this.bbox = bbox;
    }

}
