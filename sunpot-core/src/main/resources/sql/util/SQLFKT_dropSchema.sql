-- Drop (cascade!) a database schema using wildcards --------------------------
-- _schema          basename of schema
-- _separator       separator between basename _schema and postfix
-------------------------------------------------------------------------------
CREATE OR REPLACE FUNCTION $$$SCHEMA$$$.dropSchema(IN _schema TEXT, IN _separator TEXT)
RETURNS void
LANGUAGE plpgsql
AS
$$
DECLARE
    row     record;
BEGIN
    FOR row IN
        SELECT
            schema_name
        FROM
            information_schema.schemata
        WHERE
            schema_name LIKE _schema || _separator || '%'

    LOOP
        EXECUTE 'DROP SCHEMA IF EXISTS ' || quote_ident(row.schema_name) || ' CASCADE';
        RAISE INFO 'Dropped schema: %', quote_ident(row.schema_name);
    END LOOP;
END;
$$;