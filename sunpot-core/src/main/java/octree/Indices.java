package octree;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Indices {

    private List<Octree> indices;

    public Indices(List<OctreeConfig> indicesList) {

        indices = new ArrayList<>(indicesList.size());

        // Sort Indices by id
        Collections.sort(indicesList);
        for (OctreeConfig occ : indicesList) {
            indices.add(new Octree(0, occ.getMaxExtend(), occ.getMaxElements(), occ.getMaxlevels()));
        }
    }

    public List<Octree> getIndices() {
        return indices;
    }

    public void setIndices(List<Octree> indices) {
        this.indices = indices;
    }
}
