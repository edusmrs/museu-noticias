-- =====================================================
-- Módulo de Notícias - Museu Treze de Maio
-- Script 2: carga inicial (usuários de teste, categorias e notícias)
-- Rode depois do 01_criacao.sql
-- =====================================================

SET NAMES utf8mb4;   -- garante que os acentos sejam gravados corretamente
USE museu_noticias;

-- -----------------------------------------------------
-- Usuários de teste
-- As senhas estão com hash (PBKDF2). Senhas originais:
--   admin@museu.com  -> admin123
--   editor@museu.com -> editor123
--   leitor@museu.com -> leitor123
-- -----------------------------------------------------
INSERT INTO usuario (nome, email, senha_hash, perfil, ativo) VALUES
('Administrador do Sistema', 'admin@museu.com',
 '65536:M2i5MrVbgyKgdkQ/TXPl6g==:mSfwdch+XdxKgaVMdHenqsEnN7LRBXUjcHJ0YyDuIDo=', 'ADMIN', TRUE),
('Equipe do Museu', 'editor@museu.com',
 '65536:v1bZnq75FOamSW4YbUxoHg==:XKHCOdcu3hqyt5cdZ+cNo5Iw+fAxxjsySz+tosxVbzU=', 'EDITOR', TRUE),
('Leitor de Teste', 'leitor@museu.com',
 '65536:Zn6FAtzfnMeglFQXs2lOMg==:21EkRzNj5Zs/uK33jNyhXAJcC8xPN/xiby8tpGGYB6k=', 'LEITOR', TRUE);

-- -----------------------------------------------------
-- Categorias
-- -----------------------------------------------------
INSERT INTO categoria (nome, ativo) VALUES
('Exposições', TRUE),   -- id 1
('Eventos', TRUE),      -- id 2
('Acervo', TRUE),       -- id 3
('Comunidade', TRUE),   -- id 4
('Oficinas', TRUE);     -- id 5

-- -----------------------------------------------------
-- Notícias de exemplo (autor = editor, id 2)
-- -----------------------------------------------------
INSERT INTO noticia (titulo, resumo, texto, imagem_capa, categoria_id, autor_id, situacao, destaque, data_publicacao) VALUES
('Nova exposição celebra a memória da comunidade negra de Santa Maria',
 'A mostra reúne fotografias, documentos e objetos do acervo do museu e fica aberta ao público durante todo o mês.',
 'O Museu Treze de Maio abre nesta semana uma nova exposição dedicada à memória da comunidade negra de Santa Maria.\n\nA mostra reúne fotografias, documentos e objetos que fazem parte do acervo do museu, organizados para contar histórias de famílias, trabalhadores e associações da cidade.\n\nA visitação é gratuita e acontece de terça a sábado. Grupos de escolas podem agendar visitas mediadas pelo contato do museu.',
 'imagens/exposicao.png', 1, 2, 'PUBLICADA', TRUE, '2026-12-01 10:00:00'),

('Programação especial da Semana da Consciência Negra',
 'Rodas de conversa, apresentações culturais e visitas guiadas marcaram a semana no museu.',
 'Durante a Semana da Consciência Negra, o museu recebeu uma programação especial com rodas de conversa, apresentações culturais e visitas guiadas.\n\nAs atividades foram abertas à comunidade e contaram com a participação de pesquisadores, estudantes e moradores da cidade.\n\nAgradecemos a todos que estiveram presentes e ajudaram a construir esses encontros.',
 'imagens/evento.png', 2, 2, 'PUBLICADA', FALSE, '2026-11-24 18:30:00'),

('Acervo recebe doação de fotografias históricas',
 'Uma família santa-mariense doou ao museu um conjunto de fotografias de festas e encontros realizados ao longo do século XX.',
 'O acervo do Museu Treze de Maio recebeu a doação de um conjunto de fotografias históricas, guardadas por uma família santa-mariense durante várias gerações.\n\nAs imagens registram festas, bailes e encontros da comunidade. O material passará por higienização e catalogação antes de ser disponibilizado para pesquisa.\n\nQuem tiver materiais que ajudem a contar essa história pode entrar em contato com a equipe do museu.',
 'imagens/acervo.png', 3, 2, 'PUBLICADA', FALSE, '2026-11-18 14:00:00'),

('Inscrições abertas para oficina de percussão',
 'A oficina é gratuita, aberta a todas as idades e acontece aos sábados à tarde no museu.',
 'Estão abertas as inscrições para a oficina de percussão do Museu Treze de Maio.\n\nAs aulas acontecem aos sábados à tarde e são abertas a pessoas de todas as idades, sem necessidade de experiência anterior. Os instrumentos são disponibilizados pelo museu.\n\nAs vagas são limitadas. Inscrições presencialmente no museu.',
 'imagens/oficina.png', 5, 2, 'PUBLICADA', TRUE, '2026-11-28 09:00:00'),

('Roda de conversa: memórias do bairro',
 'Moradores antigos foram convidados para compartilhar lembranças sobre a vida no bairro e as atividades da comunidade.',
 'O museu promove uma roda de conversa com moradores antigos, que vão compartilhar lembranças sobre a vida no bairro e as atividades da comunidade ao longo dos anos.\n\nO encontro faz parte do trabalho de registro da memória oral realizado pela equipe do museu. Os relatos, com autorização dos participantes, poderão ser incorporados ao acervo.',
 'imagens/comunidade.png', 4, 2, 'PUBLICADA', FALSE, '2026-11-10 16:00:00'),

('Oficina de turbantes reúne participantes de diferentes idades',
 'A atividade apresentou a história e os significados do turbante e ensinou diferentes formas de amarração.',
 'A oficina de turbantes realizada no museu reuniu participantes de diferentes idades.\n\nAlém de aprender diferentes formas de amarração, o grupo conversou sobre a história e os significados do turbante na cultura afro-brasileira.\n\nNovas turmas serão divulgadas em breve aqui no feed.',
 NULL, 5, 2, 'PUBLICADA', FALSE, '2026-10-30 15:00:00'),

-- Rascunho: NÃO aparece no feed
('Agenda de verão do museu (rascunho)',
 'Texto em preparação com a programação de janeiro e fevereiro.',
 'Programação ainda em definição pela equipe.',
 NULL, 2, 2, 'RASCUNHO', FALSE, NULL),

-- Arquivada: NÃO aparece no feed
('Horário especial de funcionamento no feriado',
 'Aviso antigo sobre o horário do museu em um feriado.',
 'No feriado o museu funcionou em horário reduzido. Este aviso foi arquivado.',
 NULL, 4, 2, 'ARQUIVADA', FALSE, '2026-09-05 08:00:00');
