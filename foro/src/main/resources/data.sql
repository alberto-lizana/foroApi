/* POBLAMIENTO DE ROLES */
MERGE INTO foro_roles r
USING (
    SELECT 'ROLE_ADMINISTRADOR' AS nombre FROM dual
    UNION ALL
    SELECT 'ROLE_MODERADOR' FROM dual
    UNION ALL
    SELECT 'ROLE_USUARIO' FROM dual
) datos
ON (r.nombre = datos.nombre)
WHEN NOT MATCHED THEN
    INSERT (nombre)
    VALUES (datos.nombre);