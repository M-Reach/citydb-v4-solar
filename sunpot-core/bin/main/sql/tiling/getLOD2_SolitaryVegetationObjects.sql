WITH trees as (
select 
  st_setsrid(st_affine(implicit_geometry,
             cast (trans_matrix[1] as float),
             cast (trans_matrix[2] as float),
             cast (trans_matrix[3] as float),
             cast (trans_matrix[5] as float),
             cast (trans_matrix[6] as float),
             cast (trans_matrix[7] as float),
             cast (trans_matrix[9] as float),
             cast (trans_matrix[10] as float),
             cast (trans_matrix[11] as float),
             st_x(lod2_implicit_ref_point),
             st_y(lod2_implicit_ref_point),
             st_z(lod2_implicit_ref_point)),srid_refpoint) geom,
  sgid
from 
(
select 
  string_to_array(svo.lod2_implicit_transformation, ' ') as trans_matrix,
  st_srid(svo.lod2_implicit_ref_point) srid_refpoint,
  svo.lod2_implicit_rep_id,
  ig.id as igid,
  svo.id as svoid,
  sg.implicit_geometry,
  svo.lod2_implicit_ref_point,
  sg.id as sgid
  from 
    citydb.solitary_vegetat_object svo,
    citydb.implicit_geometry ig,
    citydb.surface_geometry sg
  
  where
  	svo.lod2_implicit_rep_id = ig.id AND
    sg.parent_id IS NOT NULL AND
    ig.relative_brep_id = sg.root_id AND
    svo.lod2_implicit_ref_point && ?
) as tree
) 
select
 t.geom, 
 t.sgid,
 Box2D(t.geom)
from
  trees t;