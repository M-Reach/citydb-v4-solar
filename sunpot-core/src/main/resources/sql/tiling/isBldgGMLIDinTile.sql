SELECT NULL
FROM
  cityobject co
WHERE
  co.envelope && ? AND
  co.objectclass_id IN (25,26) AND
  co.gmlid IN(SELECT UNNEST(?))
LIMIT 1;
