DELETE FROM acceso WHERE cuenta IN (SELECT id FROM cuenta WHERE rol = 'estudiante'); 
