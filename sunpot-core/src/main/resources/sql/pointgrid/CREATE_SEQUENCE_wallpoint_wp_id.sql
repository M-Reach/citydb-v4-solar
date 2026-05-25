-- Creates the sequence for the wall points -----------------------------------
-- DROP SEQUENCE if exists $$$SCHEMA$$$.wallpoint_wp_id_seq CASCADE;

CREATE SEQUENCE $$$SCHEMA$$$.wallpoint_wp_id_seq
  INCREMENT 1
  MINVALUE 1
  MAXVALUE 9223372036854775807
  START 1
  CACHE 1;