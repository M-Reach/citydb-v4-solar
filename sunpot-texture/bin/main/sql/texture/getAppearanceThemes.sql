-------------------------------------------------------------------------------
-- IMPORTANT NOTICE: This software is neither free nor Open Source.
-- It has been privately developed and implemented by 
--  Bruno Willenborg, <a href=mailto:bruno.willenborg.de>bruno.willenborg.de</a>
--  Maximilian Sindram, <a href=mailto:master.de>master.de</a>
--  Thomas H. Kolbe, <a href=mailto:tk.org>tk.org</a>
--
-- The full copyright 2015-2018 of this software is with the authors. 
-- Usage and extension of the software is allowed to licensed users only.
--
-- The implementation is based on concepts and findings developed
-- at the Chair of Geoinformatics, Technical University of Munich (TUM),
-- all of which have been published in articles and technical reports.
-------------------------------------------------------------------------------

-- Returns all appearance themes

SELECT 
	DISTINCT theme
FROM
	$$$SCHEMA$$$.appearance;