INSERT INTO chamados (id, titulo, solicitante, setor, prioridade, status) VALUES
(1, 'Impressora não imprime', 'Rafael Rocha', 'Financeiro', 'ALTA', 'ABERTO'),
(2, 'Erro no sistema de ponto', 'Micael Macedo', 'RH', 'MEDIA', 'RESOLVIDO'),
(3, 'Erro no processo de cadastro', 'Jaiana Santana', 'TI', 'BAIXA', 'ABERTO'),
(4, 'Não funciona no meu computador', 'Joselito Junior', 'Financeiro', 'ALTA', 'EM_ANDAMENTO'),
(5, 'IMPRESSORA não imprime', 'Rafael Rocha', 'RH', 'MEDIA', 'RESOLVIDO'),
(6, 'impressora não imprime', 'Micael Macedo', 'TI', 'BAIXA', 'ABERTO'),
(7, 'Senha bloqueada no sistema', 'Jaiana Santana', 'Financeiro', 'ALTA', 'RESOLVIDO'),
(8, 'Sem acesso à rede Wi-Fi', 'Joselito Junior', 'RH', 'MEDIA', 'EM_ANDAMENTO'),
(9, 'Criar conta de e-mail para novo funcionário', 'Rafael Rocha', 'TI', 'BAIXA', 'ABERTO'),
(10, 'Rede fora do ar no setor', 'Micael Macedo', 'Gerencia', 'ALTA', 'EM_ANDAMENTO');

-- Os inserts acima informam o ID explicitamente; ajusta a sequence para que o
-- próximo POST (via GenerationType.IDENTITY) receba o ID 11, não o ID 1.
SELECT setval(pg_get_serial_sequence('chamados', 'id'), (SELECT MAX(id) FROM chamados));
