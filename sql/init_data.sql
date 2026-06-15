-- =============================================================
-- OdontoSys — Script de Inicialização
-- Execute APÓS a primeira inicialização do Spring Boot
-- (o JPA já cria as tabelas automaticamente)
-- =============================================================

-- Selecionar banco
USE odontodb;

-- =============================================================
-- ESPECIALIDADES
-- =============================================================
INSERT IGNORE INTO especialidades (nome) VALUES
  ('Ortodontia'),
  ('Endodontia'),
  ('Periodontia'),
  ('Implantodontia'),
  ('Odontopediatria'),
  ('Cirurgia Bucomaxilofacial');

-- =============================================================
-- USUÁRIOS
-- Senha de todos: "admin123" (hash BCrypt gerado)
-- Para gerar novo hash: use BCryptPasswordEncoder.encode("senha")
-- =============================================================
INSERT IGNORE INTO usuarios (nome, cpf, email, senha, data_criacao, perfil, ativo) VALUES
(
  'Administrador',
  '000.000.000-00',
  'admin@odontosys.com',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
  NOW(),
  'ADMIN',
  true
),
(
  'Dr. Carlos Mendes',
  '111.111.111-11',
  'carlos@odontosys.com',
  '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', -- admin123
  NOW(),
  'DENTISTA',
  true
);

-- =============================================================
-- DENTISTAS
-- =============================================================
INSERT IGNORE INTO dentistas (nome, cpf, email, cro, data_criacao, ativo) VALUES
(
  'Dr. Carlos Mendes',
  '222.222.222-22',
  'carlos.dentista@odontosys.com',
  'CRO-SP 12345',
  NOW(),
  true
),
(
  'Dra. Ana Paula Rocha',
  '333.333.333-33',
  'ana@odontosys.com',
  'CRO-RJ 67890',
  NOW(),
  true
);

-- =============================================================
-- DENTISTA x ESPECIALIDADE (ajuste os IDs conforme inserção)
-- =============================================================
-- Dr. Carlos: Ortodontia (1) + Endodontia (2)
INSERT IGNORE INTO dentista_especialidade (dentista_id, especialidade_id)
SELECT d.id, e.id FROM dentistas d, especialidades e
WHERE d.cpf = '222.222.222-22' AND e.nome IN ('Ortodontia', 'Endodontia');

-- Dra. Ana: Periodontia (3) + Implantodontia (4)
INSERT IGNORE INTO dentista_especialidade (dentista_id, especialidade_id)
SELECT d.id, e.id FROM dentistas d, especialidades e
WHERE d.cpf = '333.333.333-33' AND e.nome IN ('Periodontia', 'Implantodontia');

-- =============================================================
-- PACIENTES
-- =============================================================
INSERT IGNORE INTO pacientes (nome, cpf, email, telefone, data_criacao) VALUES
  ('João da Silva',    '444.444.444-44', 'joao@email.com',   '(11) 91111-1111', NOW()),
  ('Maria Oliveira',   '555.555.555-55', 'maria@email.com',  '(21) 92222-2222', NOW()),
  ('Pedro Alves',      '666.666.666-66', 'pedro@email.com',  '(31) 93333-3333', NOW()),
  ('Lucia Fernandes',  '777.777.777-77', 'lucia@email.com',  '(41) 94444-4444', NOW());

-- =============================================================
-- Verificações
-- =============================================================
SELECT 'Especialidades' AS tabela, COUNT(*) AS total FROM especialidades
UNION ALL
SELECT 'Usuarios',  COUNT(*) FROM usuarios
UNION ALL
SELECT 'Dentistas', COUNT(*) FROM dentistas
UNION ALL
SELECT 'Pacientes', COUNT(*) FROM pacientes;
