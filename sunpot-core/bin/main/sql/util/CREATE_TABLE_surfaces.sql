DROP TABLE IF EXISTS $$$SCHEMA$$$.surfaces;
CREATE TABLE $$$SCHEMA$$$.surfaces(
	surface_id bigint not null,
	thematic_id bigint not null,
	building_id bigint not null,
	surfacetype varchar(32) not null,
	cntpoints int not null,
	worker_info varchar(64) not null
);
