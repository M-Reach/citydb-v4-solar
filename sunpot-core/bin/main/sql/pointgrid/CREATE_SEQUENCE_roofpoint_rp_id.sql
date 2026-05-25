-- Creates the sequence for the roof points -----------------------------------
-- DROP SEQUENCE if exists $$$SCHEMA$$$.roofpoint_rp_id_seq CASCADE;
  
CREATE SEQUENCE $$$SCHEMA$$$.roofpoint_rp_id_seq
  INCREMENT 1
  MINVALUE 1
  MAXVALUE 9223372036854775807
  START 1
  CACHE 1;