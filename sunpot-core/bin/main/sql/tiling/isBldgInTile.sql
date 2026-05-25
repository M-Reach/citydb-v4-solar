SELECT NULL
FROM
  cityobject co
WHERE
  co.envelope && ? AND
  co.objectclass_id IN (25,26)
LIMIT 1;
