USE ecoprint;
SELECT * FROM cliente;
SELECT * FROM tipo_orden;
SELECT o.codigo, t.nombre AS tipo, c.nombre AS cliente, o.descripcion, o.copias, o.estado,
       o.paginas, o.modalidad, o.tamano, o.acabado
FROM orden_impresion o
INNER JOIN tipo_orden t ON o.tipo_id = t.id
INNER JOIN cliente c ON o.cliente_codigo = c.codigo
ORDER BY o.codigo;
