-- Status com IDs fixos: o backend e o frontend dependem desses IDs.
-- ON DUPLICATE KEY UPDATE renomeia linhas que já existem sem trocar o ID,
-- então os pedidos antigos continuam válidos sem migração.
-- "Cancelado" continua existindo para os registros antigos, mas não aparece
-- nas opções: o cancelamento é feito pela exclusão lógica do pedido.
INSERT INTO entrega (id, estado)
VALUES (1, 'Aguardando'),
       (2, 'Em entrega'),
       (3, 'Entregue'),
       (4, 'Cancelado'),
       (5, 'Retirado')
ON DUPLICATE KEY UPDATE estado = VALUES(estado);

INSERT INTO pagamento (id, estado)
VALUES (1, 'A pagar'),
       (2, 'Pago'),
       (3, 'Cancelado'),
       (4, 'Adiantado')
ON DUPLICATE KEY UPDATE estado = VALUES(estado);

INSERT INTO producao (id, estado)
VALUES (1, 'A fazer'),
       (2, 'Fazendo'),
       (3, 'Feito')
ON DUPLICATE KEY UPDATE estado = VALUES(estado);

-- Pedidos criados antes do status de produção: entregues viram "Feito", o resto "A fazer".
UPDATE pedido
SET status_producao = CASE WHEN status_entrega IN (3, 5) THEN 3 ELSE 1 END
WHERE status_producao IS NULL;

INSERT INTO admin (usuario, senha, troca_senha_obrigatoria)
SELECT 'admin', '$2a$10$0/TKTGxdREbWaWjWYhwf6e9P1fPOAMMNqEnZgOG95jnSkHSfkkIrC', true
WHERE NOT EXISTS (
	SELECT 1 FROM admin
);

