package octree;

import org.junit.Test;

import java.util.ArrayList;

public class IndicesTest {

    @Test
    public void IndicesOrderingTest() {

        // Index mappings
        OctreeConfig smallOct = new OctreeConfig();
        smallOct.setId(0);
        smallOct.setMaxlevels(9);
        smallOct.setMaxElements(100);

        OctreeConfig bigOct = new OctreeConfig();
        bigOct.setId(1);
        bigOct.setMaxlevels(6);
        bigOct.setMaxElements(200);

        ArrayList<OctreeConfig> list = new ArrayList<>();
        list.add(bigOct);
        list.add(smallOct);

        for (OctreeConfig occ : list) {
            System.out.println(occ.getId());
        }


        Indices idc = new Indices(list);


    }


}
